package com.previewkit.golden

import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

private const val GOLDEN_MANIFEST_SUFFIX = "previewkit/manifest/unsupported-parameters.txt"
private const val GOLDEN_SOURCE_DIR_MARKER = "/src/main/kotlin/"
private const val GOLDEN_MANIFEST_MIN_FIELD_COUNT = 3
private const val GOLDEN_MANIFEST_PATH_FIELD_INDEX = 1
private const val GOLDEN_DIFF_CONTEXT = 6

abstract class GoldenOutputTask : DefaultTask() {

    @get:Internal
    abstract val generatedRoot: DirectoryProperty

    @get:Internal
    abstract val goldenRoot: DirectoryProperty

    @get:Internal
    abstract val updateBaselines: Property<Boolean>

    @TaskAction
    internal fun run() {
        val generated = collectGeneratedFiles(generatedRoot.get().asFile)
        val goldenRoot = goldenRoot.get().asFile
        if (updateBaselines.get()) {
            writeBaselines(goldenRoot, generated)
            return
        }
        checkAgainstBaselines(goldenRoot, generated)
    }

    private fun collectGeneratedFiles(root: File): Map<String, String> {
        if (!root.isDirectory) {
            throw GradleException("Golden harness: generated KSP output is missing at ${root.invariantSeparatorsPath}")
        }
        return root.walkTopDown()
            .filter { file -> file.isFile }
            .mapNotNull { file -> relativePathOrNull(root, file)?.let { path -> path to file.readText() } }
            .toMap()
    }

    private fun relativePathOrNull(root: File, file: File): String? {
        val relative = file.relativeTo(root).invariantSeparatorsPath
        val isGoldenCandidate = relative.endsWith(".kt") || relative.endsWith(GOLDEN_MANIFEST_SUFFIX)
        return relative.takeIf { isGoldenCandidate }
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
            .associateBy { file -> file.relativeTo(goldenRoot).invariantSeparatorsPath }
        val problems = buildList {
            for ((relativePath, content) in generated) {
                val baseline = baselines[relativePath]
                if (baseline == null) {
                    add("missing golden baseline: $relativePath")
                } else {
                    val expected = goldenNormalize(relativePath, baseline.readText())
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

private fun goldenNormalize(relativePath: String, content: String): String {
    if (!relativePath.endsWith(GOLDEN_MANIFEST_SUFFIX)) return content
    return content.split('\n').joinToString(separator = "\n") { line -> goldenNormalizeLine(line) }
}

private fun goldenNormalizeLine(line: String): String {
    val fields = line.split('\t')
    if (fields.size < GOLDEN_MANIFEST_MIN_FIELD_COUNT) return line
    val sourcePath = fields[GOLDEN_MANIFEST_PATH_FIELD_INDEX]
    val markerIndex = sourcePath.indexOf(GOLDEN_SOURCE_DIR_MARKER)
    if (markerIndex < 0) return line
    return fields
        .mapIndexed { index, field ->
            if (index == GOLDEN_MANIFEST_PATH_FIELD_INDEX) sourcePath.substring(markerIndex) else field
        }
        .joinToString(separator = "\t")
}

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
