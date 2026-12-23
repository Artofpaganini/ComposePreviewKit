package com.previewkit.golden

import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

private const val GOLDEN_MANIFEST_SUFFIX = "/unsupported-parameters.txt"
private const val GOLDEN_REPORT_SUFFIX = ".tsv"
private const val GOLDEN_KOTLIN_SUFFIX = ".kt"
private const val GOLDEN_ABSOLUTE_SOURCE_MARKER = "/src/"
private const val GOLDEN_RELATIVE_SOURCE_PREFIX = "src/"
private const val GOLDEN_WINDOWS_SEPARATOR = '\\'
private const val GOLDEN_UNIX_SEPARATOR = '/'
private const val GOLDEN_MANIFEST_MIN_FIELD_COUNT = 3
private const val GOLDEN_MANIFEST_PATH_FIELD_INDEX = 1
private const val GOLDEN_REPORT_MIN_FIELD_COUNT = 4
private const val GOLDEN_REPORT_STATUS_FIELD_INDEX = 1
private const val GOLDEN_REPORT_STATUS_WRITTEN = "written"
private const val GOLDEN_REPORT_STATUS_UPDATED = "updated"
private const val GOLDEN_REPORT_STATUS_UNCHANGED = "unchanged"
private const val GOLDEN_REPORT_STATUS_REMOVED = "removed"
private const val GOLDEN_DIFF_CONTEXT = 6

abstract class GoldenOutputTask : DefaultTask() {

    @get:Internal
    abstract val generatedRoot: DirectoryProperty

    @get:Internal
    abstract val reportRoot: DirectoryProperty

    @get:Internal
    abstract val goldenRoot: DirectoryProperty

    @get:Internal
    abstract val updateBaselines: Property<Boolean>

    @TaskAction
    internal fun run() {
        val generated = collectGeneratedFiles(generatedRoot.get().asFile) + collectReportFiles()
        val goldenRoot = goldenRoot.get().asFile
        if (updateBaselines.get()) {
            writeBaselines(goldenRoot, generated)
            return
        }
        checkAgainstBaselines(goldenRoot, generated)
    }

    private fun collectGeneratedFiles(root: File): Map<String, String> {
        if (!root.isDirectory) {
            throw GradleException("Golden harness: generated PreviewKit output is missing at ${root.invariantSeparatorsPath}")
        }
        return collectFiles(root) { relativePath -> relativePath.endsWith(GOLDEN_KOTLIN_SUFFIX) || relativePath.endsWith(GOLDEN_MANIFEST_SUFFIX) }
    }

    private fun collectReportFiles(): Map<String, String> {
        val root = reportRoot.orNull?.asFile ?: return emptyMap()
        if (!root.isDirectory) return emptyMap()
        return collectFiles(root) { relativePath -> relativePath.endsWith(GOLDEN_REPORT_SUFFIX) }
    }

    private fun collectFiles(root: File, candidate: (String) -> Boolean): Map<String, String> {
        return root.walkTopDown()
            .filter { file -> file.isFile }
            .mapNotNull { file -> relativePathOrNull(root, file, candidate)?.let { path -> path to file.readText() } }
            .toMap()
    }

    private fun relativePathOrNull(root: File, file: File, candidate: (String) -> Boolean): String? {
        val relative = file.relativeTo(root).invariantSeparatorsPath
        return relative.takeIf { path -> candidate(path) }
    }

    private fun writeBaselines(goldenRoot: File, generated: Map<String, String>) {
        if (goldenRoot.exists()) goldenRoot.deleteRecursively()
        for ((relativePath, content) in generated) {
            val target = goldenRoot.resolve(relativePath)
            target.parentFile.mkdirs()
            target.writeText(goldenNormalize(relativePath, content))
        }
        logger.lifecycle("Golden baselines updated: ${generated.size} file(s) at ${goldenRoot.invariantSeparatorsPath}")
    }

    private fun checkAgainstBaselines(goldenRoot: File, generated: Map<String, String>) {
        val baselines = goldenRoot.walkTopDown()
            .filter { file -> file.isFile }
            .mapNotNull { file ->
                val relative = file.relativeTo(goldenRoot).invariantSeparatorsPath
                relative.takeIf { path -> isGoldenCandidate(path) }?.let { path -> path to file.readText() }
            }
            .toMap()
        val problems = buildList {
            for ((relativePath, content) in generated) {
                val baseline = baselines[relativePath]
                if (baseline == null) {
                    add("missing golden baseline: $relativePath")
                } else {
                    val expected = goldenNormalize(relativePath, baseline)
                    val actual = goldenNormalize(relativePath, content)
                    if (expected != actual) add(goldenDiffReport(relativePath, expected, actual))
                }
            }
            for (baselinePath in baselines.keys) {
                if (baselinePath !in generated) add("stale golden baseline without generated output: $baselinePath")
            }
        }
        if (problems.isEmpty()) {
            logger.lifecycle("Golden check passed: ${generated.size} file(s) match baselines")
            return
        }
        throw GradleException(
            "Golden output mismatch (${problems.size} problem(s)):\n\n" + problems.joinToString(separator = "\n\n"),
        )
    }
}

private fun isGoldenCandidate(relativePath: String): Boolean {
    return relativePath.endsWith(GOLDEN_KOTLIN_SUFFIX) ||
        relativePath.endsWith(GOLDEN_MANIFEST_SUFFIX) ||
        relativePath.endsWith(GOLDEN_REPORT_SUFFIX)
}

private fun goldenNormalize(relativePath: String, content: String): String {
    return when {
        relativePath.endsWith(GOLDEN_MANIFEST_SUFFIX) -> goldenNormalizeManifest(content)
        relativePath.endsWith(GOLDEN_REPORT_SUFFIX) -> goldenNormalizeReport(content)
        else -> content
    }
}

private fun goldenNormalizeManifest(content: String): String {
    return content.split('\n').joinToString(separator = "\n") { line -> goldenNormalizeManifestLine(line) }
}

private fun goldenNormalizeManifestLine(line: String): String {
    val fields = line.split('\t')
    if (fields.size < GOLDEN_MANIFEST_MIN_FIELD_COUNT) return line
    val sourcePath = fields[GOLDEN_MANIFEST_PATH_FIELD_INDEX]
    val normalizedPath = goldenNormalizeSourcePath(sourcePath)
    if (normalizedPath == sourcePath) return line
    return fields
        .mapIndexed { index, field ->
            if (index == GOLDEN_MANIFEST_PATH_FIELD_INDEX) normalizedPath else field
        }
        .joinToString(separator = "\t")
}

private fun goldenNormalizeSourcePath(rawPath: String): String {
    val unixPath = rawPath.replace(GOLDEN_WINDOWS_SEPARATOR, GOLDEN_UNIX_SEPARATOR)
    if (unixPath.startsWith(GOLDEN_RELATIVE_SOURCE_PREFIX)) return unixPath
    val markerIndex = unixPath.lastIndexOf(GOLDEN_ABSOLUTE_SOURCE_MARKER)
    if (markerIndex < 0) return unixPath
    return unixPath.substring(markerIndex).removePrefix(GOLDEN_UNIX_SEPARATOR.toString())
}

private fun goldenNormalizeReport(content: String): String {
    return content.split('\n')
        .mapNotNull { line -> goldenNormalizeReportLine(line) }
        .joinToString(separator = "\n")
}

private fun goldenNormalizeReportLine(line: String): String? {
    val fields = line.split('\t')
    if (fields.size < GOLDEN_REPORT_MIN_FIELD_COUNT) return line
    val status = fields[GOLDEN_REPORT_STATUS_FIELD_INDEX]
    if (status == GOLDEN_REPORT_STATUS_REMOVED) return null
    if (status !in GOLDEN_VOLATILE_REPORT_STATUSES) return line
    return fields
        .mapIndexed { index, field ->
            if (index == GOLDEN_REPORT_STATUS_FIELD_INDEX) GOLDEN_REPORT_STATUS_UNCHANGED else field
        }
        .joinToString(separator = "\t")
}

private val GOLDEN_VOLATILE_REPORT_STATUSES: Set<String> = setOf(
    GOLDEN_REPORT_STATUS_WRITTEN,
    GOLDEN_REPORT_STATUS_UPDATED,
    GOLDEN_REPORT_STATUS_UNCHANGED,
)

private fun goldenDiffReport(relativePath: String, expected: String, actual: String): String {
    val expectedLines = expected.lines()
    val actualLines = actual.lines()
    var firstDiff = 0
    while (
        firstDiff < expectedLines.size &&
        firstDiff < actualLines.size &&
        expectedLines[firstDiff] == actualLines[firstDiff]
    ) {
        firstDiff++
    }
    val windowStart = (firstDiff - GOLDEN_DIFF_CONTEXT).coerceAtLeast(0)
    val builder = StringBuilder()
    builder.appendLine("golden mismatch: $relativePath (first diff at line ${firstDiff + 1})")
    builder.appendLine("expected:")
    expectedLines
        .subList(windowStart, minOf(firstDiff + GOLDEN_DIFF_CONTEXT, expectedLines.size))
        .forEach { line -> builder.appendLine("  - $line") }
    builder.appendLine("actual:")
    actualLines
        .subList(windowStart, minOf(firstDiff + GOLDEN_DIFF_CONTEXT, actualLines.size))
        .forEach { line -> builder.appendLine("  + $line") }
    return builder.toString().trimEnd()
}
