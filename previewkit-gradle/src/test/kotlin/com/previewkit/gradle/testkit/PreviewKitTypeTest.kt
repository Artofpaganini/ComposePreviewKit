package com.previewkit.gradle.testkit

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

private const val TEST_TIMEOUT_MINUTES = 20L
private const val FOLD_LANDSCAPE_TYPE = "PreviewType.FOLD_LANDSCAPE"
private const val TABLET_LANDSCAPE_TYPE = "PreviewType.TABLET_LANDSCAPE"
private const val COMPACT_PORTRAIT_TYPE = "PreviewType.COMPACT_PORTRAIT"
private const val UNKNOWN_TYPE_NAME = "COMPACT_PORTRAIT"
private const val NO_LEAF_ENTRY_HINT =
    "add a registry entry annotated @PreviewDevice(COMPACT_PORTRAIT) with a direct @Preview, " +
        "or list a built-in Preview<Device><Orientation>"
private const val NO_LEAF_ENTRY_MESSAGE = "type 'COMPACT_PORTRAIT' has no leaf entry in registry - " + NO_LEAF_ENTRY_HINT
private const val DEGRADED_TYPE_IGNORED_MESSAGE =
    "type ignored for 'AlphaCard' - registry degraded, generating a plain @Preview wrapper"
private const val MARKER_WITHOUT_PREVIEW_MESSAGE = "has @PreviewDevice marker but no direct @Preview"
private const val UNSUPPORTED_ARGUMENT_MESSAGE = "unsupported @WithPreview argument 'priority'"
private const val BUILTIN_REGISTRY_CONSOLE_LINE =
    "catalog=6 from registry 'com.previewkit.annotation.BuiltInPreviewAnnotations'"
private const val PROJECT_REGISTRY_CONSOLE_LINE = "catalog=2 from registry 'com.kit.sandbox.SandboxPreviewRegistry'"
private const val MIXED_REGISTRY_CONSOLE_LINE = "catalog=3 from registry 'com.kit.sandbox.SandboxPreviewRegistry'"
private const val DEFAULT_BOX_FQN = "com.kit.sandbox.SandboxBox"
private const val MANIFEST_ROW_UNSUPPORTED_PREVIEW_TYPE = "unsupported_preview_type"
private const val MANIFEST_FIELD_COUNT = 7
private const val MANIFEST_PACKAGE_INDEX = 2
private const val MANIFEST_FUNCTION_INDEX = 3
private const val MANIFEST_PARAM_NAME_INDEX = 4
private const val MANIFEST_TYPE_NAME_INDEX = 5
private const val MANIFEST_REASON_INDEX = 6
private const val COVERAGE_REPORT_FILE = "consumer/build/reports/previewkit-coverage.txt"
private const val COVERAGE_UNSUPPORTED_TYPES_LINE = "unsupported preview types (1)"
private const val COVERAGE_TARGET_LINE = "AlphaCard -> " + NO_LEAF_ENTRY_MESSAGE
private const val CARD_FILE_SUFFIX = ".kt"
private const val CARD_PACKAGE_DIR = "com/kit/sandbox"
private const val FUNCTION_PREFIX = "private fun "
private const val BUILTIN_LEAF_MIN_COUNT = 6
private const val EXPLICIT_NAME_PREFIX = "My"

private const val TYPED_CARD_SOURCE_RELATIVE_PATH = "consumer/src/commonMain/kotlin/com/kit/sandbox/AlphaCard.kt"
private const val SKEW_CARDS_RELATIVE_PATH = "consumer/src/main/kotlin/com/kit/sandbox/PreviewCards.kt"

@Timeout(value = TEST_TIMEOUT_MINUTES, unit = TimeUnit.MINUTES)
internal class PreviewKitTypeTest {

    @Test
    internal fun typeAbsentKeepsFullCatalogOutput(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            twoSurfaceSandboxSources(cards = listOf(plainModelCard("AlphaCard", "AlphaUiModel"))),
        )
        val run = runGradleBuild(sandboxRoot, "absent-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(wrapperText.contains("AlphaCardSandboxPhoneSurfacePreview")) { "surface leaf wrapper missing" }
        check(wrapperText.contains("AlphaCardSandboxTabletSurfacePreview")) { "second surface wrapper missing" }
        check(wrapperText.contains("AlphaCardCombinedPreview")) { "combined wrapper missing" }
        check(wrapperText.contains("AlphaCardAllVariantsPreview")) { "all variants wrapper missing" }
        assertNotContainsLine(wrapperText, "CompactPortrait")
    }

    @Test
    internal fun emptyTypeListEqualsNoType(@TempDir tempDir: Path) {
        val cards = listOf(
            plainModelCard("AlphaCard", "AlphaUiModel"),
            typedModelCard(
                functionName = "BetaCard",
                modelType = "BetaUiModel",
                typesLine = "type = []",
            ),
        )
        val sandboxRoot = createSandbox(tempDir.resolve("sandbox"), twoSurfaceSandboxSources(cards = cards))
        val run = runGradleBuild(sandboxRoot, "empty-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val betaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        check(betaText.contains("BetaCardSandboxPhoneSurfacePreview")) { "surface leaf wrapper missing for empty type list" }
        check(betaText.contains("BetaCardSandboxTabletSurfacePreview")) { "second surface wrapper missing for empty type list" }
        check(betaText.contains("BetaCardCombinedPreview")) { "combined wrapper missing for empty type list" }
        check(betaText.contains("BetaCardAllVariantsPreview")) { "all variants wrapper missing for empty type list" }
    }

    @Test
    internal fun projectRegistryReplacesBuiltinEntirely(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            twoSurfaceSandboxSources(cards = listOf(plainModelCard("AlphaCard", "AlphaUiModel"))),
        )
        val run = runGradleBuild(sandboxRoot, "project-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        assertContainsLine(run.output, PROJECT_REGISTRY_CONSOLE_LINE)
        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertNotContainsLine(wrapperText, "PreviewCompactPortrait")
        assertNotContainsLine(wrapperText, "PreviewFoldLandscape")
        assertContainsLine(wrapperText, "AlphaCardSandboxPhoneSurfacePreview")
    }

    @Test
    internal fun builtinRegistryUsedWhenRegistryNotSet(@TempDir tempDir: Path) {
        val sources = listOf(BOX_SOURCE, MODELS_SOURCE, plainModelCard("AlphaCard", "AlphaUiModel"))
        val sandboxRoot = createSandboxWithScript(
            tempDir.resolve("sandbox"),
            sources,
            builtinConsumerBuildScript(defaultBoxFqn = ""),
        )
        val run = runGradleBuild(sandboxRoot, "builtin-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        assertContainsLine(run.output, BUILTIN_REGISTRY_CONSOLE_LINE)
        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertContainsLine(wrapperText, "AlphaCardCompactPortraitPreview")
        assertContainsLine(wrapperText, "AlphaCardCompactLandscapePreview")
        assertContainsLine(wrapperText, "AlphaCardTabletPortraitPreview")
        assertContainsLine(wrapperText, "AlphaCardTabletLandscapePreview")
        assertContainsLine(wrapperText, "AlphaCardFoldPortraitPreview")
        assertContainsLine(wrapperText, "AlphaCardFoldLandscapePreview")
        assertContainsLine(wrapperText, "AlphaCardAllVariantsPreview")
        assertNotContainsLine(wrapperText, "CombinedPreview")
    }

    @Test
    internal fun builtinRegistryWithDefaultBoxWrapsLeaves(@TempDir tempDir: Path) {
        val sources = listOf(BOX_SOURCE, MODELS_SOURCE, plainModelCard("AlphaCard", "AlphaUiModel"))
        val sandboxRoot = createSandboxWithScript(
            tempDir.resolve("sandbox"),
            sources,
            builtinConsumerBuildScript(defaultBoxFqn = DEFAULT_BOX_FQN),
        )
        val run = runGradleBuild(sandboxRoot, "box-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        val wrappedBodyCount = wrapperText.lines().count { line -> line.contains("SandboxBox {") }
        check(wrappedBodyCount >= BUILTIN_LEAF_MIN_COUNT) {
            "defaultBox must wrap leaf bodies, found $wrappedBodyCount wrapped bodies"
        }
    }

    @Test
    internal fun builtinTypeSelection(@TempDir tempDir: Path) {
        val cards = listOf(
            typedParamLessCard(
                functionName = "AlphaCard",
                typesLine = "type = [$FOLD_LANDSCAPE_TYPE]",
            ),
        )
        val sandboxRoot = createSandboxWithScript(
            tempDir.resolve("sandbox"),
            listOf(MODELS_SOURCE) + cards,
            builtinConsumerBuildScript(defaultBoxFqn = ""),
        )
        val run = runGradleBuild(sandboxRoot, "btype-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(functionNames(wrapperText) == listOf("AlphaCardFoldLandscapePreview")) {
            "builtin type selection must emit exactly one leaf, actual=" + functionNames(wrapperText)
        }
    }

    @Test
    internal fun typeSelectionEmitsExactLeaves(@TempDir tempDir: Path) {
        val cards = listOf(
            typedParamLessCard(
                functionName = "AlphaCard",
                typesLine = "type = [$TABLET_LANDSCAPE_TYPE, $FOLD_LANDSCAPE_TYPE]",
            ),
        )
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf("SandboxLeafFold", "SandboxLeafTablet", "SandboxPhoneSurface"),
                cards = cards,
            ),
        )
        val run = runGradleBuild(sandboxRoot, "sel-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        val compileRun = runGradleBuild(
            sandboxRoot,
            "sel-2-compile",
            COMPILE_METADATA_TASK,
            COMPILE_ANDROID_TASK,
            CONSOLE_PLAIN_FLAG,
        )
        check(compileRun.isSuccessful) { outputTailForFailure(compileRun.output) }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(
            functionNames(wrapperText) == listOf("AlphaCardSandboxLeafFoldPreview", "AlphaCardSandboxLeafTabletPreview"),
        ) { "type selection must emit selected leaves in registry order, actual=" + functionNames(wrapperText) }
        assertNotContainsLine(wrapperText, "SandboxPhoneSurface")
        assertNotContainsLine(wrapperText, "CombinedPreview")
    }

    @Test
    internal fun compositeAndCombinedNotEmittedUnderType(@TempDir tempDir: Path) {
        val cards = listOf(
            typedParamLessCard(
                functionName = "AlphaCard",
                typesLine = "type = [$FOLD_LANDSCAPE_TYPE]",
            ),
            plainParamLessCard("BetaCard"),
        )
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf(
                    "SandboxLeafFold",
                    "SandboxComposite",
                    "SandboxPhoneSurface",
                    "SandboxTabletSurface",
                ),
                cards = cards,
            ),
        )
        val run = runGradleBuild(sandboxRoot, "composite-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val alphaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(functionNames(alphaText) == listOf("AlphaCardSandboxLeafFoldPreview")) {
            "typed card must emit only the selected leaf, actual=" + functionNames(alphaText)
        }
        assertNotContainsLine(alphaText, "SandboxComposite")
        assertNotContainsLine(alphaText, "CombinedPreview")
        val betaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        assertContainsLine(betaText, "BetaCardSandboxCompositePreview")
        assertContainsLine(betaText, "BetaCardCombinedPreview")
    }

    @Test
    internal fun allVariantsIndependentOfType(@TempDir tempDir: Path) {
        val cards = listOf(
            typedModelCard(
                functionName = "AlphaCard",
                modelType = "AlphaUiModel",
                typesLine = "type = [$FOLD_LANDSCAPE_TYPE]",
            ),
            plainModelCard("BetaCard", "BetaUiModel"),
        )
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf("SandboxLeafFold", "SandboxLeafTablet"),
                cards = cards,
            ),
        )
        val run = runGradleBuild(sandboxRoot, "variants-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val alphaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(
            functionNames(alphaText) == listOf("AlphaCardSandboxLeafFoldPreview", "AlphaCardAllVariantsPreview"),
        ) { "typed card with model must keep AllVariants, actual=" + functionNames(alphaText) }
        val betaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        assertContainsLine(betaText, "BetaCardAllVariantsPreview")
        assertContainsLine(betaText, "BetaCardSandboxLeafFoldPreview")
        assertContainsLine(betaText, "BetaCardSandboxLeafTabletPreview")
    }

    @Test
    internal fun unknownTypeFailsStrictAndKeepsPreviousOutput(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf("SandboxLeafFold"),
                cards = listOf(plainModelCard("AlphaCard", "AlphaUiModel")),
            ),
        )
        val firstRun = runGradleBuild(sandboxRoot, "unknown-1-initial", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(firstRun.isSuccessful) { outputTailForFailure(firstRun.output) }
        val wrappersSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_PUBLISHED_TREE)
        val factoriesSnapshot = treeSnapshot(sandboxRoot, FACTORIES_PUBLISHED_TREE)
        val wrappersReportSnapshot = treeSnapshot(sandboxRoot, WRAPPERS_REPORT_FILE)
        val factoriesReportSnapshot = treeSnapshot(sandboxRoot, FACTORIES_REPORT_FILE)

        replaceInSandboxFile(
            sandboxRoot,
            TYPED_CARD_SOURCE_RELATIVE_PATH,
            "@WithPreview",
            "@WithPreview(type = [$COMPACT_PORTRAIT_TYPE])",
        )

        val failingRun = runGradleBuild(sandboxRoot, "unknown-2-strict", GENERATE_TASK, CONSOLE_PLAIN_FLAG, CONTINUE_FLAG)
        check(!failingRun.isSuccessful) { "unknown type under strict mode must fail the build" }
        assertContainsLine(failingRun.output, NO_LEAF_ENTRY_MESSAGE)
        assertContainsLine(failingRun.output, ANDROID_KSP_TASK_FAILED)
        assertTreeUnchanged(sandboxRoot, WRAPPERS_PUBLISHED_TREE, wrappersSnapshot, "wrappers")
        assertTreeUnchanged(sandboxRoot, FACTORIES_PUBLISHED_TREE, factoriesSnapshot, "factories")
        assertTreeUnchanged(sandboxRoot, WRAPPERS_REPORT_FILE, wrappersReportSnapshot, "wrappers report")
        assertTreeUnchanged(sandboxRoot, FACTORIES_REPORT_FILE, factoriesReportSnapshot, "factories report")
    }

    @Test
    internal fun unknownTypeNonStrictRecordsManifestRow(@TempDir tempDir: Path) {
        val cards = listOf(
            typedModelCard(
                functionName = "AlphaCard",
                modelType = "AlphaUiModel",
                typesLine = "type = [$FOLD_LANDSCAPE_TYPE, $COMPACT_PORTRAIT_TYPE]",
            ),
        )
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf("SandboxLeafFold"),
                cards = cards,
            ),
        )
        replaceInSandboxFile(sandboxRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, STRICT_TRUE_LINE, STRICT_FALSE_LINE)

        val run = runGradleBuild(sandboxRoot, "unknown-3-nonstrict", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, NO_LEAF_ENTRY_MESSAGE)

        val manifestText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_MANIFEST_FILE)
        val typeRow = manifestText.lines().firstOrNull { line -> line.startsWith(MANIFEST_ROW_UNSUPPORTED_PREVIEW_TYPE) }
        check(typeRow != null) { "manifest must record unsupported_preview_type row, actual=" + manifestText }
        val fields = typeRow.split("\t")
        check(fields.size == MANIFEST_FIELD_COUNT) { "manifest row must hold 7 fields, actual=" + fields.size }
        check(fields[MANIFEST_PACKAGE_INDEX] == "com.kit.sandbox") { "manifest row package mismatch: " + fields[MANIFEST_PACKAGE_INDEX] }
        check(fields[MANIFEST_FUNCTION_INDEX] == "AlphaCard") { "manifest row function mismatch: " + fields[MANIFEST_FUNCTION_INDEX] }
        check(fields[MANIFEST_PARAM_NAME_INDEX].isEmpty()) { "paramName must stay empty for type rows, actual=" + fields[MANIFEST_PARAM_NAME_INDEX] }
        check(fields[MANIFEST_TYPE_NAME_INDEX] == UNKNOWN_TYPE_NAME) { "typeFqn must hold the unknown type name, actual=" + fields[MANIFEST_TYPE_NAME_INDEX] }
        check(fields[MANIFEST_REASON_INDEX] == NO_LEAF_ENTRY_MESSAGE) { "manifest row reason mismatch: " + fields[MANIFEST_REASON_INDEX] }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertContainsLine(wrapperText, "AlphaCardSandboxLeafFoldPreview")
        assertContainsLine(wrapperText, "AlphaCardAllVariantsPreview")

        val coverageRun = runGradleBuild(sandboxRoot, "unknown-4-coverage", ":consumer:previewCoverageReport")
        check(coverageRun.isSuccessful) { outputTailForFailure(coverageRun.output) }
        val coverageText = sandboxText(sandboxRoot, COVERAGE_REPORT_FILE)
        assertContainsLine(coverageText, COVERAGE_UNSUPPORTED_TYPES_LINE)
        assertContainsLine(coverageText, COVERAGE_TARGET_LINE)
    }

    @Test
    internal fun markerWithoutPreviewFailsStrict(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            leafRegistrySandboxSources(
                entries = listOf("SandboxLeafBroken"),
                cards = listOf(plainModelCard("AlphaCard", "AlphaUiModel")),
            ),
        )
        val run = runGradleBuild(sandboxRoot, "marker-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(!run.isSuccessful) { "marker without direct @Preview must fail strict build" }
        assertContainsLine(run.output, MARKER_WITHOUT_PREVIEW_MESSAGE)
    }

    @Test
    internal fun degradedRegistryWithTypeEmitsFallbackWrapper(@TempDir tempDir: Path) {
        val cards = listOf(
            typedModelCard(
                functionName = "AlphaCard",
                modelType = "AlphaUiModel",
                typesLine = "type = [$FOLD_LANDSCAPE_TYPE]",
            ),
            plainModelCard("BetaCard", "BetaUiModel"),
        )
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            twoSurfaceSandboxSources(cards = cards),
        )
        replaceInSandboxFile(sandboxRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, STRICT_TRUE_LINE, STRICT_FALSE_LINE)
        applyMissingRegistry(sandboxRoot)

        val run = runGradleBuild(sandboxRoot, "degraded-type-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, "wrappers: degraded: registry not resolved")
        assertContainsLine(run.output, DEGRADED_TYPE_IGNORED_MESSAGE)

        val alphaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(
            functionNames(alphaText) == listOf("AlphaCardPreview"),
        ) { "degraded registry must emit a plain fallback wrapper, actual=" + functionNames(alphaText) }
        assertNotContainsLine(alphaText, "FoldLandscape")

        val betaText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + BETA_WRAPPER_KOTLIN_PATH)
        check(
            functionNames(betaText) == listOf("BetaCardPreview"),
        ) { "untyped function must keep the plain fallback wrapper, actual=" + functionNames(betaText) }

        val manifestText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_MANIFEST_FILE)
        assertNotContainsLine(manifestText, MANIFEST_ROW_UNSUPPORTED_PREVIEW_TYPE)
    }

    @Test
    internal fun mixedRegistryLeavesPlusOwnSurface(@TempDir tempDir: Path) {
        val sandboxRoot = createSandbox(
            tempDir.resolve("sandbox"),
            mixedRegistrySandboxSources(cards = listOf(plainModelCard("AlphaCard", "AlphaUiModel"))),
        )
        val run = runGradleBuild(sandboxRoot, "mixed-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }
        assertContainsLine(run.output, MIXED_REGISTRY_CONSOLE_LINE)

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        check(
            functionNames(wrapperText) == listOf(
                "AlphaCardPreviewCompactPortraitPreview",
                "AlphaCardPreviewFoldLandscapePreview",
                "AlphaCardSandboxPhoneSurfacePreview",
                "AlphaCardAllVariantsPreview",
            ),
        ) { "mixed registry must emit builtin leaves plus own surface, actual=" + functionNames(wrapperText) }
        assertNotContainsLine(wrapperText, "CombinedPreview")
    }

    @Test
    internal fun builtinExplicitNamePrefixOverridesDefault(@TempDir tempDir: Path) {
        val sandboxRoot = createSandboxWithScript(
            tempDir.resolve("sandbox"),
            listOf(MODELS_SOURCE, plainModelCard("AlphaCard", "AlphaUiModel")),
            builtinConsumerBuildScript(defaultBoxFqn = "", namePrefixValue = EXPLICIT_NAME_PREFIX),
        )
        val run = runGradleBuild(sandboxRoot, "prefix-1-run", GENERATE_TASK, CONSOLE_PLAIN_FLAG)
        check(run.isSuccessful) { outputTailForFailure(run.output) }

        val wrapperText = sandboxText(sandboxRoot, WRAPPERS_PUBLISHED_TREE + "/" + ALPHA_WRAPPER_KOTLIN_PATH)
        assertContainsLine(wrapperText, "AlphaCardPreviewCompactPortraitPreview")
        assertNotContainsLine(wrapperText, "AlphaCardCompactPortraitPreview")
    }

    @Test
    internal fun unknownWrittenArgumentFailsAsSkew(@TempDir tempDir: Path) {
        val sandboxRoot = createSandboxWithSkewAnnotations(
            tempDir.resolve("sandbox"),
            sources = listOf(MODELS_SOURCE),
        )
        writeSkewCards(sandboxRoot, initialSkewCards())

        val absentTypeRun = runGradleBuild(sandboxRoot, "skew-1-absent-type", KSP_JVM_TASK, CONSOLE_PLAIN_FLAG)
        check(absentTypeRun.isSuccessful) { outputTailForFailure(absentTypeRun.output) }
        assertNotContainsLine(absentTypeRun.output, "unsupported @WithPreview argument")

        writeSkewCards(sandboxRoot, skewCardsWithWrittenArgument())

        val skewRun = runGradleBuild(sandboxRoot, "skew-2-written-arg", KSP_JVM_TASK, CONSOLE_PLAIN_FLAG)
        check(!skewRun.isSuccessful) { "written unknown argument must fail the build" }
        assertContainsLine(skewRun.output, UNSUPPORTED_ARGUMENT_MESSAGE)
        assertContainsLine(skewRun.output, "upgrade previewkit-ksp")
        assertContainsLine(skewRun.output, "PreviewCards.kt")
    }

    private fun writeSkewCards(sandboxRoot: Path, content: String) {
        val cardsPath = sandboxRoot.resolve(SKEW_CARDS_RELATIVE_PATH)
        Files.createDirectories(cardsPath.parent)
        Files.writeString(cardsPath, content)
    }

    private fun initialSkewCards(): String {
        return """
package com.kit.sandbox

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@Composable
internal fun AlphaCard(model: AlphaUiModel) = Unit
"""
    }

    private fun skewCardsWithWrittenArgument(): String {
        return """
package com.kit.sandbox

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@Composable
internal fun AlphaCard(model: AlphaUiModel) = Unit

@WithPreview(priority = 1)
@Composable
internal fun BetaCard(model: BetaUiModel) = Unit
"""
    }

    private fun cardContent(functionName: String, annotationLine: String, parameterLine: String): String {
        return """
package com.kit.sandbox

import androidx.compose.runtime.Composable
import com.previewkit.annotation.PreviewType
import com.previewkit.annotation.WithPreview

$annotationLine
@Composable
internal fun $functionName($parameterLine) = Unit
"""
    }

    private fun plainModelCard(functionName: String, modelType: String): SandboxSource {
        return SandboxSource(
            relativePath = "$CARD_PACKAGE_DIR/$functionName$CARD_FILE_SUFFIX",
            content = cardContent(
                functionName = functionName,
                annotationLine = "@WithPreview",
                parameterLine = "model: $modelType",
            ),
        )
    }

    private fun typedModelCard(functionName: String, modelType: String, typesLine: String): SandboxSource {
        return SandboxSource(
            relativePath = "$CARD_PACKAGE_DIR/$functionName$CARD_FILE_SUFFIX",
            content = cardContent(
                functionName = functionName,
                annotationLine = "@WithPreview($typesLine)",
                parameterLine = "model: $modelType",
            ),
        )
    }

    private fun typedParamLessCard(functionName: String, typesLine: String): SandboxSource {
        return SandboxSource(
            relativePath = "$CARD_PACKAGE_DIR/$functionName$CARD_FILE_SUFFIX",
            content = cardContent(
                functionName = functionName,
                annotationLine = "@WithPreview($typesLine)",
                parameterLine = "",
            ),
        )
    }

    private fun plainParamLessCard(functionName: String): SandboxSource {
        return SandboxSource(
            relativePath = "$CARD_PACKAGE_DIR/$functionName$CARD_FILE_SUFFIX",
            content = cardContent(
                functionName = functionName,
                annotationLine = "@WithPreview",
                parameterLine = "",
            ),
        )
    }

    private fun functionNames(wrapperText: String): List<String> {
        return wrapperText.lines()
            .filter { line -> line.contains(FUNCTION_PREFIX) }
            .map { line -> line.substringAfter(FUNCTION_PREFIX).substringBefore("(") }
    }

    private fun outputTailForFailure(output: String): String {
        return "gradle run failed. tail:" + System.lineSeparator() + output.takeLast(4000)
    }
}
