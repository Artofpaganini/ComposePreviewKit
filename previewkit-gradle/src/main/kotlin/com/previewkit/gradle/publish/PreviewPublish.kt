package com.previewkit.gradle.publish

import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.util.concurrent.TimeUnit

private const val STAGED_FILE_SUFFIX = ".previewkit"
private const val PUBLISHED_FILE_SUFFIX = ".kt"
private const val TEMP_FILE_SUFFIX = ".previewkit-tmp"
private const val TEMP_FILE_PREFIX = "previewkit-publish"
private const val STAGING_DIRECTORY = "staging"
private const val ROUNDS_DIRECTORY = "rounds"
private const val COMPLETE_MARKER_SUFFIX = ".complete"
private const val MANIFEST_DIRECTORY = "manifest"
private const val MANIFEST_FILE_NAME = "unsupported-parameters.txt"
private const val MANIFEST_HEADER = "previewkit-unsupported-v1"
private const val MANIFEST_FIELD_COUNT = 7
private const val MANIFEST_SOURCE_PATH_INDEX = 1
private const val MANIFEST_REASON_INDEX = 6
private const val FIELD_SEPARATOR = '\t'
private const val LINE_SEPARATOR = '\n'
private const val CARRIAGE_RETURN = '\r'
private const val REPLACEMENT_CHAR = ' '
private const val PERCENT_CHAR = '%'
private const val LOCK_TIMEOUT_MILLIS = 30_000L
private const val LOCK_POLL_INTERVAL_MILLIS = 50L
private const val MISSING_MARKER_REASON = "processor did not run / round incomplete"

internal fun publishStagedPreviews(
    stagingDir: Path,
    publishedDir: Path,
    round: PreviewPublishRound,
    reportFile: Path,
    lockFile: Path,
): PreviewPublishResult {
    val logLines = mutableListOf<String>()
    val lockPath = lockFile.toAbsolutePath()
    lockPath.parent?.let { parent -> Files.createDirectories(parent) }
    return FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
        val lock = acquirePublishLock(channel) ?: return PreviewPublishResult.Failure(
            reason = lockTimeoutReason(),
            logLines = logLines,
        )
        lock.use {
            publishUnderLock(
                stagingDir = stagingDir.toAbsolutePath(),
                publishedDir = publishedDir.toAbsolutePath(),
                round = round,
                reportFile = reportFile.toAbsolutePath(),
                logLines = logLines,
            )
        }
    }
}

private fun publishUnderLock(
    stagingDir: Path,
    publishedDir: Path,
    round: PreviewPublishRound,
    reportFile: Path,
    logLines: MutableList<String>,
): PreviewPublishResult {
    Files.deleteIfExists(reportFile)
    deleteOrphanTempFiles(publishedDir)
    if (!Files.exists(roundMarkerPath(stagingDir, round))) {
        return PreviewPublishResult.Failure(reason = MISSING_MARKER_REASON, logLines = logLines)
    }
    val skippedRows = skippedReportRows(stagingDir)
    Files.createDirectories(publishedDir)
    val rows = syncStagedFiles(stagingDir, publishedDir, logLines)
    copyManifest(stagingDir, publishedDir)
    writePublishReport(reportFile = reportFile, roundId = round.id, rows = rows + skippedRows)
    return PreviewPublishResult.Success(
        counts = PreviewPublishCounts(
            written = rows.count { row -> row.status == STATUS_WRITTEN },
            updated = rows.count { row -> row.status == STATUS_UPDATED },
            unchanged = rows.count { row -> row.status == STATUS_UNCHANGED },
            removed = rows.count { row -> row.status == STATUS_REMOVED },
            skipped = skippedRows.size,
        ),
        logLines = logLines,
    )
}

private fun syncStagedFiles(
    stagingDir: Path,
    publishedDir: Path,
    logLines: MutableList<String>,
): List<PublishReportRow> {
    val staged = stagedEntries(stagingDir)
    val rows = mutableListOf<PublishReportRow>()
    for (entry in staged) {
        val target = publishedDir.resolve(entry.relativePath)
        val status = when {
            !Files.exists(target) -> {
                atomicWrite(target, entry.relativePath, entry.content, logLines)
                STATUS_WRITTEN
            }
            Files.readAllBytes(target).contentEquals(entry.content) -> STATUS_UNCHANGED
            else -> {
                atomicWrite(target, entry.relativePath, entry.content, logLines)
                STATUS_UPDATED
            }
        }
        rows += PublishReportRow(status = status, path = entry.relativePath, reason = REASON_NONE)
    }
    val stagedPaths = staged.map { entry -> entry.relativePath }.toSet()
    for (path in publishedFilePaths(publishedDir)) {
        if (path in stagedPaths) continue
        Files.deleteIfExists(publishedDir.resolve(path))
        rows += PublishReportRow(status = STATUS_REMOVED, path = path, reason = REMOVED_REASON)
    }
    return rows
}

private fun acquirePublishLock(channel: FileChannel): FileLock? {
    val deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(LOCK_TIMEOUT_MILLIS)
    while (true) {
        val lock = tryAcquireFileLock(channel)
        if (lock != null) return lock
        if (System.nanoTime() >= deadlineNanos) return null
        Thread.sleep(LOCK_POLL_INTERVAL_MILLIS)
    }
}

private fun tryAcquireFileLock(channel: FileChannel): FileLock? {
    return try {
        channel.tryLock()
    } catch (overlap: OverlappingFileLockException) {
        null
    }
}

private fun lockTimeoutReason(): String {
    return "previewkit publish lock is busy for more than $LOCK_TIMEOUT_MILLIS ms, refusing to publish"
}

private fun deleteOrphanTempFiles(publishedDir: Path) {
    if (!Files.isDirectory(publishedDir)) return
    Files.walk(publishedDir).use { stream ->
        stream.filter { path -> Files.isRegularFile(path) }
            .filter { path -> path.fileName.toString().endsWith(TEMP_FILE_SUFFIX) }
            .forEach { path -> Files.deleteIfExists(path) }
    }
}

private fun stagedEntries(stagingDir: Path): List<StagedEntry> {
    if (!Files.isDirectory(stagingDir)) return emptyList()
    return Files.walk(stagingDir).use { stream ->
        stream.filter { path -> Files.isRegularFile(path) }
            .filter { path -> path.fileName.toString().endsWith(STAGED_FILE_SUFFIX) }
            .map { path -> stagedEntry(stagingDir, path) }
            .toList()
    }.sortedBy { entry -> entry.relativePath }
}

private fun stagedEntry(stagingDir: Path, path: Path): StagedEntry {
    return StagedEntry(
        relativePath = stagingDir.relativize(path).invariantRelativePath().removeSuffix(STAGED_FILE_SUFFIX),
        content = Files.readAllBytes(path),
    )
}

private data class StagedEntry(
    val relativePath: String,
    val content: ByteArray,
)

private fun publishedFilePaths(publishedDir: Path): List<String> {
    if (!Files.isDirectory(publishedDir)) return emptyList()
    return Files.walk(publishedDir).use { stream ->
        stream.filter { path -> Files.isRegularFile(path) }
            .filter { path -> path.fileName.toString().endsWith(PUBLISHED_FILE_SUFFIX) }
            .map { path -> publishedDir.relativize(path).invariantRelativePath() }
            .toList()
    }.sorted()
}

private fun atomicWrite(
    target: Path,
    relativePath: String,
    content: ByteArray,
    logLines: MutableList<String>,
) {
    Files.createDirectories(target.parent)
    val temp = Files.createTempFile(target.parent, TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX)
    Files.write(temp, content)
    try {
        Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    } catch (unsupportedMove: AtomicMoveNotSupportedException) {
        logLines += "atomic move unsupported for $relativePath, fell back to plain replace"
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING)
    }
}

private fun copyManifest(stagingDir: Path, publishedDir: Path) {
    val source = manifestPath(stagingDir)
    val target = publishedDir.resolve(MANIFEST_FILE_NAME)
    if (!Files.isRegularFile(source)) {
        Files.deleteIfExists(target)
        return
    }
    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING)
}

private fun skippedReportRows(stagingDir: Path): List<PublishReportRow> {
    val manifest = manifestPath(stagingDir)
    val lines = manifest.takeIf { path -> Files.isRegularFile(path) }
        ?.let { path -> Files.readAllLines(path) }
        .orEmpty()
    val recordLines = lines.takeIf { manifestLines -> manifestLines.firstOrNull() == MANIFEST_HEADER }
        ?.drop(1)
        .orEmpty()
    return recordLines.mapNotNull { line -> skippedReportRow(line) }
}

private fun skippedReportRow(line: String): PublishReportRow? {
    val fields = line.split(FIELD_SEPARATOR)
    if (fields.size != MANIFEST_FIELD_COUNT) return null
    return PublishReportRow(
        status = STATUS_SKIPPED,
        path = reportText(percentDecode(fields[MANIFEST_SOURCE_PATH_INDEX])),
        reason = reportText(percentDecode(fields[MANIFEST_REASON_INDEX])),
    )
}

private fun reportText(value: String): String {
    return value.replace(FIELD_SEPARATOR, REPLACEMENT_CHAR)
        .replace(LINE_SEPARATOR, REPLACEMENT_CHAR)
        .replace(CARRIAGE_RETURN, REPLACEMENT_CHAR)
}

private fun percentDecode(value: String): String {
    if (PERCENT_CHAR !in value) return value
    val builder = StringBuilder(value.length)
    var index = 0
    while (index < value.length) {
        val char = value[index]
        val hexEnd = index + 2
        if (char == PERCENT_CHAR && hexEnd < value.length && isHexDigit(value[index + 1]) && isHexDigit(value[hexEnd])) {
            builder.append(value.substring(index + 1, hexEnd + 1).toInt(radix = 16).toChar())
            index = hexEnd + 1
        } else {
            builder.append(char)
            index += 1
        }
    }
    return builder.toString()
}

private fun isHexDigit(char: Char): Boolean {
    return char in '0'..'9' || char in 'a'..'f' || char in 'A'..'F'
}

private fun roundMarkerPath(stagingDir: Path, round: PreviewPublishRound): Path {
    return stagingRootPath(stagingDir).resolve(ROUNDS_DIRECTORY).resolve(round.id + COMPLETE_MARKER_SUFFIX)
}

private fun manifestPath(stagingDir: Path): Path {
    return stagingRootPath(stagingDir).resolve(MANIFEST_DIRECTORY).resolve(MANIFEST_FILE_NAME)
}

private fun stagingRootPath(stagingDir: Path): Path {
    val stagingRoot = stagingDir.parent?.parent
    return requireNotNull(stagingRoot) {
        "staging dir must sit under <kspResources>/previewkit/$STAGING_DIRECTORY/<round>, got $stagingDir"
    }
}

private fun Path.invariantRelativePath(): String {
    return joinToString(separator = "/") { segment -> segment.toString() }
}
