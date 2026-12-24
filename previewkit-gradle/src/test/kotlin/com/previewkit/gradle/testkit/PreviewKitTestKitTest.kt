package com.previewkit.gradle.testkit

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

private const val TEST_TIMEOUT_MINUTES = 20L
private const val MODULE_LOG_PREFIX = "PreviewKit :consumer "
private const val GENERATED_CONSOLE_WORD = "generated"
private const val DUPLICATE_CLASS_CONSOLE_WORD = "Duplicate"
private const val REDECLARATION_CONSOLE_WORD = "Redeclaration"
private const val GATE_INCOMPLETE_MESSAGE = "did not complete"
private const val MISSING_MARKER_MESSAGE = "processor did not run / round incomplete"
internal const val ANDROID_KSP_TASK_FAILED = "kspAndroidMain FAILED"
private const val CYCLE_ITERATION_COUNT = 5
private const val CYCLE_ALTERNATION_MODULUS = 2
private val CYCLE_PARAM_RENAMES: List<Pair<String, String>> = listOf(
    DELTA_PARAM_OLD to DELTA_PARAM_NEW,
    "card: AlphaUiModel" to "value: AlphaUiModel",
    "value: AlphaUiModel" to "entry: AlphaUiModel",
)
private val CYCLE_MODEL_RENAMES: List<Pair<String, String>> = listOf(
    "title: String" to "name: String",
    "name: String" to "heading: String",
)

@Timeout(value = TEST_TIMEOUT_MINUTES, unit = TimeUnit.MINUTES)
internal class PreviewKitTestKitTest {

    @Test
    internal fun deltaEditUpdatesOnlyTouchedWrapperFile(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "delta-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersBefore = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesBefore = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        applyDeltaParamRename(sandboxRoot)

        val secondRun = runGradleBuild(sandboxRoot, "delta-2-rename", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "wrappers: generated: 1 updated, 1 unchanged")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_UPDATED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_UNCHANGED, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesBefore, "factories")
        val wrappersAfter = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        check(
            wrappersAfter.mtimes.getValue(BETA_WRAPPER_KOTLIN_PATH) == wrappersBefore.mtimes.getValue(BETA_WRAPPER_KOTLIN_PATH),
        ) { "unchanged wrapper mtime must be preserved" }
        check(
            wrappersAfter.mtimes.getValue(ALPHA_WRAPPER_KOTLIN_PATH) != wrappersBefore.mtimes.getValue(ALPHA_WRAPPER_KOTLIN_PATH),
        ) { "updated wrapper mtime must change" }

        val compileRun = runGradleBuild(
            sandboxRoot,
            "delta-3-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(compileRun.isSuccessful) { outputTailForFailure(compileRun.output) }
        assertNotContainsLine(compileRun.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(compileRun.output, REDECLARATION_CONSOLE_WORD)
    }

    @Test
    internal fun noOpRerunKeepsDiskUntouched(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "noop-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val factoriesReportSnapshot = treeSnapshot(sandboxRoot, FACTORIES_REPORT_FILE)
        val wrappersReportSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_REPORT_FILE)

        val secondRun = runGradleBuild(sandboxRoot, "noop-2-repeat", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertTreeUnchanged(sandboxRoot, FACTORIES_REPORT_FILE, factoriesReportSnapshot, "factories report")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_REPORT_FILE, wrappersReportSnapshot, "wrappers report")

        val wrappersPreviewSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE, PREVIEW_SOURCE_SUFFIXES)
        val factoriesPreviewSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE, PREVIEW_SOURCE_SUFFIXES)
        val rerunRun = runGradleBuild(sandboxRoot, "noop-3-rerun-tasks", GENERATE_TASK, CONSOLE_PLAIN_FLAG, "--rerun-tasks")
        check(rerunRun.isSuccessful) { outputTailForFailure(rerunRun.output) }
        assertContainsLine(rerunRun.output, MODULE_LOG_PREFIX + "wrappers: no changes: 2 unchanged")
        assertContainsLine(rerunRun.output, MODULE_LOG_PREFIX + "factories: no changes: 2 unchanged")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersPreviewSnapshot, "wrappers after rerun", PREVIEW_SOURCE_SUFFIXES)
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesPreviewSnapshot, "factories after rerun", PREVIEW_SOURCE_SUFFIXES)
        assertGenerationReport(
            sandboxRoot,
            FACTORIES_REPORT_FILE,
            ROUND_FACTORIES,
            listOf(
                ReportRow(STATUS_UNCHANGED, ALPHA_FACTORY_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_UNCHANGED, BETA_FACTORY_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_UNCHANGED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_UNCHANGED, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
            ),
        )

        val compileRun = runGradleBuild(
            sandboxRoot,
            "noop-4-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(compileRun.isSuccessful) { outputTailForFailure(compileRun.output) }
        assertNotContainsLine(compileRun.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(compileRun.output, REDECLARATION_CONSOLE_WORD)
    }

    @Test
    internal fun removingFunctionRemovesWrapperAndOrphanFactories(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "remove-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val alphaWrapperBytes = fileBytes(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        val alphaWrapperMtime = fileMtime(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        val alphaFactoryBytes = fileBytes(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)
        val alphaFactoryMtime = fileMtime(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)

        removeBetaCardFunction(sandboxRoot)

        val secondRun = runGradleBuild(sandboxRoot, "remove-2-delete", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "wrappers: changed: 1 removed")
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "factories: changed: 1 removed")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_UNCHANGED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_REMOVED, BETA_WRAPPER_KOTLIN_PATH, REASON_REMOVED),
            ),
        )
        assertGenerationReport(
            sandboxRoot,
            FACTORIES_REPORT_FILE,
            ROUND_FACTORIES,
            listOf(
                ReportRow(STATUS_UNCHANGED, ALPHA_FACTORY_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_REMOVED, BETA_FACTORY_KOTLIN_PATH, REASON_REMOVED),
            ),
        )
        assertFileMissing(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        assertFileMissing(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + BETA_FACTORY_KOTLIN_PATH)
        assertFileUnchanged(
            sandboxRoot,
            WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH,
            alphaWrapperBytes,
            alphaWrapperMtime,
            "kept wrapper",
        )
        assertFileUnchanged(
            sandboxRoot,
            FACTORIES_PUBLISHED_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH,
            alphaFactoryBytes,
            alphaFactoryMtime,
            "kept factory",
        )
    }

    @Test
    internal fun gateFlipOffRemovesOutputAndOnRestoresIt(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val onRun = runGradleBuild(sandboxRoot, "gate-1-on", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(onRun.isSuccessful) { outputTailForFailure(onRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        val offRun = runGradleBuild(sandboxRoot, "gate-2-off", GENERATE_TASK, CONSOLE_PLAIN_FLAG, GATE_OFF_PROPERTY)
        check(offRun.isSuccessful) { outputTailForFailure(offRun.output) }
        assertContainsLine(offRun.output, MODULE_LOG_PREFIX + "wrappers: changed: 2 removed")
        assertContainsLine(offRun.output, MODULE_LOG_PREFIX + "factories: changed: 2 removed")
        assertNotContainsLine(offRun.output, GENERATED_CONSOLE_WORD)
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_REMOVED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_REMOVED),
                ReportRow(STATUS_REMOVED, BETA_WRAPPER_KOTLIN_PATH, REASON_REMOVED),
            ),
        )
        assertGenerationReport(
            sandboxRoot,
            FACTORIES_REPORT_FILE,
            ROUND_FACTORIES,
            listOf(
                ReportRow(STATUS_REMOVED, ALPHA_FACTORY_KOTLIN_PATH, REASON_REMOVED),
                ReportRow(STATUS_REMOVED, BETA_FACTORY_KOTLIN_PATH, REASON_REMOVED),
            ),
        )
        assertFileMissing(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertFileMissing(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/unsupported-parameters.txt")
        assertFileMissing(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)

        val backOnRun = runGradleBuild(sandboxRoot, "gate-3-back-on", GENERATE_TASK, CONSOLE_PLAIN_FLAG, GATE_ON_PROPERTY)
        check(backOnRun.isSuccessful) { outputTailForFailure(backOnRun.output) }
        assertContainsLine(backOnRun.output, MODULE_LOG_PREFIX + "wrappers: generated: 2 written")
        assertContainsLine(backOnRun.output, MODULE_LOG_PREFIX + "factories: generated: 2 written")
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_WRITTEN, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_WRITTEN, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertGenerationReport(
            sandboxRoot,
            FACTORIES_REPORT_FILE,
            ROUND_FACTORIES,
            listOf(
                ReportRow(STATUS_WRITTEN, ALPHA_FACTORY_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_WRITTEN, BETA_FACTORY_KOTLIN_PATH, REASON_NONE),
            ),
        )
    }

    @Test
    internal fun migrationFromLegacyKspOutputAvoidsDuplicateClasses(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "migration-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        copyPublishedFileToLegacyPath(sandboxRoot, WRAPPERS_PUBLISHED_TREE, ALPHA_WRAPPER_KOTLIN_PATH, WRAPPERS_LEGACY_KOTLIN_TREE)
        copyPublishedFileToLegacyPath(sandboxRoot, FACTORIES_PUBLISHED_TREE, ALPHA_FACTORY_KOTLIN_PATH, FACTORIES_LEGACY_KOTLIN_TREE)
        assertFilePresent(sandboxRoot, WRAPPERS_LEGACY_KOTLIN_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, FACTORIES_LEGACY_KOTLIN_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)

        val compileRun = runGradleBuild(
            sandboxRoot,
            "migration-2-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(compileRun.isSuccessful) { outputTailForFailure(compileRun.output) }
        assertFileMissing(sandboxRoot, WRAPPERS_LEGACY_KOTLIN_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertFileMissing(sandboxRoot, FACTORIES_LEGACY_KOTLIN_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)
        assertNotContainsLine(compileRun.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(compileRun.output, REDECLARATION_CONSOLE_WORD)
    }

    @Test
    internal fun strictBrokenRegistryFailsGateAndKeepsPreviousOutput(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "strict-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val factoriesReportSnapshot = treeSnapshot(sandboxRoot, FACTORIES_REPORT_FILE)
        val wrappersReportSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_REPORT_FILE)

        applyMissingRegistry(sandboxRoot)

        val failingRun = runGradleBuild(sandboxRoot, "strict-2-broken-registry", GENERATE_TASK, CONSOLE_PLAIN_FLAG, CONTINUE_FLAG)
        check(!failingRun.isSuccessful) { "build with broken registry and strict mode must fail" }
        assertContainsLine(failingRun.output, ANDROID_KSP_TASK_FAILED)
        assertContainsLine(failingRun.output, GATE_INCOMPLETE_MESSAGE)
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertTreeUnchanged(sandboxRoot, FACTORIES_REPORT_FILE, factoriesReportSnapshot, "factories report")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_REPORT_FILE, wrappersReportSnapshot, "wrappers report")
    }

    @Test
    internal fun missingStagingFailsPublishWithoutWrites(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "staging-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val wrappersReportSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_REPORT_FILE)

        deleteRecursively(sandboxRoot, FACTORIES_STAGING_TREE)

        val failingRun = runGradleBuild(
            sandboxRoot,
            "staging-2-missing",
            PUBLISH_FACTORIES_TASK,
            EXCLUDE_TASK_FLAG,
            EXCLUDED_METADATA_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(!failingRun.isSuccessful) { "publish without staging marker must fail" }
        assertContainsLine(failingRun.output, MISSING_MARKER_MESSAGE)
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_REPORT_FILE, wrappersReportSnapshot, "wrappers report")
        assertFileMissing(sandboxRoot, FACTORIES_REPORT_FILE)
    }

    @Test
    internal fun buildCacheRestoresPublishesAfterClean(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "cache-1-populate", GENERATE_TASK, CONSOLE_PLAIN_FLAG, BUILD_CACHE_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val factoriesReportSnapshot = treeSnapshot(sandboxRoot, FACTORIES_REPORT_FILE)
        val wrappersReportSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_REPORT_FILE)

        deleteRecursively(sandboxRoot, CONSUMER_BUILD_DIR)

        val cachedRun = runGradleBuild(sandboxRoot, "cache-2-restore", GENERATE_TASK, CONSOLE_PLAIN_FLAG, BUILD_CACHE_FLAG)
        check(cachedRun.isSuccessful) { outputTailForFailure(cachedRun.output) }
        assertContainsLine(cachedRun.output, "publishPreviewKitFactories FROM-CACHE")
        assertContainsLine(cachedRun.output, "publishPreviewKitWrappers FROM-CACHE")
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_REPORT_FILE, factoriesReportSnapshot, "factories report")
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_REPORT_FILE, wrappersReportSnapshot, "wrappers report")
        assertFilePresent(sandboxRoot, FACTORIES_STAGING_TREE + "/staging/" + ROUND_FACTORIES + "/" + ALPHA_FACTORY_KOTLIN_PATH + ".previewkit")
        assertFilePresent(sandboxRoot, FACTORIES_STAGING_TREE + "/rounds/" + ROUND_FACTORIES + ".complete")
    }

    @Test
    internal fun moduleWithoutPreviewsReportsNothingToGenerate(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), annotationFreeSandboxSources())

        val run = runGradleBuild(sandboxRoot, "empty-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "factories: nothing to generate: no @WithPreview in module")
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "wrappers: nothing to generate: no @WithPreview in module")
        assertGenerationReport(sandboxRoot, FACTORIES_REPORT_FILE, ROUND_FACTORIES, expectedRows = emptyList())
        assertGenerationReport(sandboxRoot, WRAPPERS_REPORT_FILE, ROUND_WRAPPERS, expectedRows = emptyList())
        check(
            treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE, PREVIEW_SOURCE_SUFFIXES).relativePaths.isEmpty(),
        ) { "no factory outputs expected" }
        check(
            treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE, PREVIEW_SOURCE_SUFFIXES).relativePaths.isEmpty(),
        ) { "no wrapper outputs expected" }
    }

    @Test
    internal fun configurationCacheReusesEntriesAcrossRuns(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(
            sandboxRoot,
            "cc-1-store",
            GENERATE_TASK,
            CONSOLE_PLAIN_FLAG,
            CONFIGURATION_CACHE_FLAG,
        )
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        assertContainsLine(firstRun.output, "Configuration cache entry stored")
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        val secondRun = runGradleBuild(
            sandboxRoot,
            "cc-2-reuse",
            GENERATE_TASK,
            CONSOLE_PLAIN_FLAG,
            CONFIGURATION_CACHE_FLAG,
        )
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, "Reusing configuration cache")
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertTreeHasNoFiles(sandboxRoot, KSP_CACHES_TREE, "ksp caches")
    }

    @Test
    internal fun configurationCachePublishesWrappersAfterSourceDelta(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(
            sandboxRoot,
            "ccd-1-store",
            GENERATE_TASK,
            CONSOLE_PLAIN_FLAG,
            CONFIGURATION_CACHE_FLAG,
        )
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        assertContainsLine(firstRun.output, "Configuration cache entry stored")

        applyDeltaParamRename(sandboxRoot)

        val secondRun = runGradleBuild(
            sandboxRoot,
            "ccd-2-reuse",
            GENERATE_TASK,
            CONSOLE_PLAIN_FLAG,
            CONFIGURATION_CACHE_FLAG,
        )
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, "Reusing configuration cache")
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "wrappers: generated: 1 updated, 1 unchanged")
        assertNotContainsLine(secondRun.output, "publishPreviewKitWrappers SKIPPED")
        assertFilePresent(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        assertTreeHasNoFiles(sandboxRoot, KSP_CACHES_TREE, "ksp caches")
    }

    @Test
    internal fun metadataRoundStaysUpToDateAcrossNoOpRuns(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "meta-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }

        val secondRun = runGradleBuild(sandboxRoot, "meta-2-noop", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, "kspCommonMainKotlinMetadata UP-TO-DATE")
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "no changes (4 unchanged, 0 skipped)")

        applyDeltaParamRename(sandboxRoot)

        val thirdRun = runGradleBuild(sandboxRoot, "meta-3-delta", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(thirdRun.isSuccessful) { outputTailForFailure(thirdRun.output) }
        assertContainsLine(thirdRun.output, "> Task :consumer:kspCommonMainKotlinMetadata")
        assertNotContainsLine(thirdRun.output, "kspCommonMainKotlinMetadata UP-TO-DATE")
    }

    @Test
    internal fun manifestChangeRerunsWrappersPublish(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("src/sandbox"), fullSandboxSourcesWithPrivateCard())
        val firstRun = runGradleBuild(sandboxRoot, "mch-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        assertContainsLine(firstRun.output, MODULE_LOG_PREFIX + "wrappers: generated: 2 written, 1 skipped")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_WRITTEN, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_WRITTEN, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_SKIPPED, PRIVATE_CARD_REPORT_PATH, REASON_PRIVATE),
            ),
        )

        replaceInSandboxFile(sandboxRoot, PRIVATE_CARDS_SOURCE_RELATIVE_PATH, "PrivateCardPreview", "RenamedCardPreview")

        val secondRun = runGradleBuild(sandboxRoot, "mch-2-rename", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(secondRun.isSuccessful) { outputTailForFailure(secondRun.output) }
        assertContainsLine(secondRun.output, MODULE_LOG_PREFIX + "wrappers: no changes: 2 unchanged, 1 skipped")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_UNCHANGED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_UNCHANGED, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_SKIPPED, PRIVATE_CARD_REPORT_PATH, REASON_PRIVATE),
            ),
        )
        assertContainsLine(
            sandboxText(sandboxRoot, WRAPPERS_STAGING_MANIFEST_FILE),
            "RenamedCardPreview",
        )
        assertContainsLine(
            sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_MANIFEST_FILE),
            "RenamedCardPreview",
        )
    }

    @Test
    internal fun degradedRegistryPublishesFallbackAndReportsLine(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        replaceInSandboxFile(sandboxRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, STRICT_TRUE_LINE, STRICT_FALSE_LINE)
        val firstRun = runGradleBuild(sandboxRoot, "deg-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }

        applyMissingRegistry(sandboxRoot)

        val degradedRun = runGradleBuild(sandboxRoot, "deg-2-broken-registry", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(degradedRun.isSuccessful) { outputTailForFailure(degradedRun.output) }
        assertContainsLine(degradedRun.output, MODULE_LOG_PREFIX + "wrappers: degraded: registry not resolved")
        assertContainsLine(degradedRun.output, GENERATED_CONSOLE_WORD)
    }

    @Test
    internal fun missingStagingFailsLoudlyWithBuildCache(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val firstRun = runGradleBuild(sandboxRoot, "l6-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG, BUILD_CACHE_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }

        deleteRecursively(sandboxRoot, FACTORIES_PREVIEWKIT_TREE)

        val failingRun = runGradleBuild(
            sandboxRoot,
            "l6-2-missing",
            GENERATE_TASK,
            CONSOLE_PLAIN_FLAG,
            BUILD_CACHE_FLAG,
            EXCLUDE_TASK_FLAG,
            EXCLUDED_METADATA_TASK,
        )
        check(!failingRun.isSuccessful) { "publish without staging marker must fail even with build cache" }
        assertContainsLine(failingRun.output, MISSING_MARKER_MESSAGE)
        assertNotContainsLine(failingRun.output, "publishPreviewKitFactories FROM-CACHE")
    }

    @Test
    internal fun gateTypoPropertyFallsBackToDsl(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())

        val run = runGradleBuild(sandboxRoot, "typo-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG, GATE_TYPO_PROPERTY)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "wrappers: generated: 2 written")
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "factories: generated: 2 written")
    }

    @Test
    internal fun reservedKspArgFailsConfiguration(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        replaceInSandboxFile(
            sandboxRoot,
            CONSUMER_BUILD_SCRIPT_RELATIVE_PATH,
            STRICT_TRUE_LINE,
            STRICT_TRUE_LINE + "\n    kspArg(\"previewkit.outputRouting\", \"plain\")",
        )

        val run = runGradleBuild(sandboxRoot, "l14-1-reserved", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(!run.isSuccessful) { "reserved kspArg must fail configuration" }
        assertContainsLine(run.output, RESERVED_KSP_ARG_MESSAGE)
    }

    @Test
    internal fun zeroBuildGeneratesFullOutputAndCompiles(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())

        val run = runGradleBuild(
            sandboxRoot,
            "zero-1-generate-and-compile",
            GENERATE_TASK,
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "factories: generated: 2 written")
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "wrappers: generated: 2 written")
        assertFilePresent(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + ALPHA_FACTORY_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, FACTORIES_PUBLISHED_TREE + "/" + BETA_FACTORY_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        assertFilePresent(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/unsupported-parameters.txt")
        assertGenerationReport(
            sandboxRoot,
            FACTORIES_REPORT_FILE,
            ROUND_FACTORIES,
            listOf(
                ReportRow(STATUS_WRITTEN, ALPHA_FACTORY_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_WRITTEN, BETA_FACTORY_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_WRITTEN, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_WRITTEN, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertTreeHasNoFiles(sandboxRoot, FACTORIES_LEGACY_KOTLIN_TREE, "factories legacy tree")
        assertTreeHasNoFiles(sandboxRoot, WRAPPERS_LEGACY_KOTLIN_TREE, "wrappers legacy tree")
        assertNotContainsLine(run.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(run.output, REDECLARATION_CONSOLE_WORD)
    }

    @Test
    internal fun cleanRestoresOutputsAndCompiles(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val populateRun = runGradleBuild(sandboxRoot, "cleanrestore-1-populate", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(populateRun.isSuccessful) { outputTailForFailure(populateRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        val cleanRun = runGradleBuild(sandboxRoot, "cleanrestore-2-clean", CLEAN_TASK, CONSOLE_PLAIN_FLAG)
        check(cleanRun.isSuccessful) { outputTailForFailure(cleanRun.output) }
        check(
            treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE).relativePaths.isEmpty(),
        ) { "clean must remove wrapper outputs" }
        check(
            treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE).relativePaths.isEmpty(),
        ) { "clean must remove factory outputs" }

        val restoreRun = runGradleBuild(sandboxRoot, "cleanrestore-3-generate", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(restoreRun.isSuccessful) { outputTailForFailure(restoreRun.output) }
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")

        val compileRun = runGradleBuild(
            sandboxRoot,
            "cleanrestore-4-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(compileRun.isSuccessful) { outputTailForFailure(compileRun.output) }
        assertNotContainsLine(compileRun.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(compileRun.output, REDECLARATION_CONSOLE_WORD)
    }

    @Test
    internal fun cleanAndReconfigureRepublishesThenNoops(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val populateRun = runGradleBuild(sandboxRoot, "reconfig-1-populate", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(populateRun.isSuccessful) { outputTailForFailure(populateRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        val cleanRun = runGradleBuild(sandboxRoot, "reconfig-2-clean", CLEAN_TASK, CONSOLE_PLAIN_FLAG)
        check(cleanRun.isSuccessful) { outputTailForFailure(cleanRun.output) }

        val reconfiguredRun = runGradleBuild(sandboxRoot, "reconfig-3-generate", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(reconfiguredRun.isSuccessful) { outputTailForFailure(reconfiguredRun.output) }
        assertPublishedBytesRestored(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertPublishedBytesRestored(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        val wrappersAfterRestore = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesAfterRestore = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)

        val noopRun = runGradleBuild(sandboxRoot, "reconfig-4-repeat", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(noopRun.isSuccessful) { outputTailForFailure(noopRun.output) }
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersAfterRestore, "wrappers after repeat")
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesAfterRestore, "factories after repeat")
    }

    @Test
    internal fun cycleEditsKeepGenerationValidAndCompiles(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), fullSandboxSources())
        val initialRun = runGradleBuild(sandboxRoot, "cycle-0-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(initialRun.isSuccessful) { outputTailForFailure(initialRun.output) }

        var paramRenameIndex = 0
        var modelRenameIndex = 0
        for (iteration in 1..CYCLE_ITERATION_COUNT) {
            val isWrapperStep = iteration % CYCLE_ALTERNATION_MODULUS == 1
            val iterationLabel = "cycle-" + iteration
            if (isWrapperStep) {
                val rename = CYCLE_PARAM_RENAMES[paramRenameIndex]
                paramRenameIndex += 1
                runWrapperDeltaStep(sandboxRoot, iterationLabel, rename)
            } else {
                val rename = CYCLE_MODEL_RENAMES[modelRenameIndex]
                modelRenameIndex += 1
                runFactoryDeltaStep(sandboxRoot, iterationLabel, rename)
            }
        }

        val finalCompileRun = runGradleBuild(
            sandboxRoot,
            "cycle-final-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(finalCompileRun.isSuccessful) { outputTailForFailure(finalCompileRun.output) }
        assertNotContainsLine(finalCompileRun.output, DUPLICATE_CLASS_CONSOLE_WORD)
        assertNotContainsLine(finalCompileRun.output, REDECLARATION_CONSOLE_WORD)
    }

    private fun runWrapperDeltaStep(sandboxRoot: Path, label: String, rename: Pair<String, String>) {
        replaceInSandboxFile(sandboxRoot, CARDS_SOURCE_RELATIVE_PATH, rename.first, rename.second)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val run = runGradleBuild(sandboxRoot, label + "-param", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "wrappers: generated: 1 updated, 1 unchanged")
        assertGenerationReport(
            sandboxRoot,
            WRAPPERS_REPORT_FILE,
            ROUND_WRAPPERS,
            listOf(
                ReportRow(STATUS_UPDATED, ALPHA_WRAPPER_KOTLIN_PATH, REASON_NONE),
                ReportRow(STATUS_UNCHANGED, BETA_WRAPPER_KOTLIN_PATH, REASON_NONE),
            ),
        )
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, label + " factories")
    }

    private fun runFactoryDeltaStep(sandboxRoot: Path, label: String, rename: Pair<String, String>) {
        replaceInSandboxFile(sandboxRoot, MODELS_SOURCE_RELATIVE_PATH, rename.first, rename.second)
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val run = runGradleBuild(sandboxRoot, label + "-model", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MODULE_LOG_PREFIX + "factories: generated: 2 updated")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, label + " wrappers")
    }

    private fun outputTailForFailure(output: String): String {
        return "gradle run failed. tail:" + System.lineSeparator() + output.takeLast(4000)
    }
}
