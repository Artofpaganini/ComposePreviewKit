package com.previewkit.gradle.testkit

import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.UnexpectedBuildFailure
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import java.util.Comparator

internal const val GENERATE_TASK = "generatePreviews"
internal const val CLEAN_TASK = "clean"
internal const val COMPILE_METADATA_TASK = "compileCommonMainKotlinMetadata"
internal const val COMPILE_ANDROID_TASK = "compileAndroidMain"
internal const val PUBLISH_FACTORIES_TASK = ":consumer:publishPreviewKitFactories"
internal const val CONSOLE_PLAIN_FLAG = "--console=plain"
internal const val CONTINUE_FLAG = "--continue"
internal const val BUILD_CACHE_FLAG = "--build-cache"
internal const val CONFIGURATION_CACHE_FLAG = "--configuration-cache"
internal const val EXCLUDE_TASK_FLAG = "-x"
internal const val EXCLUDED_METADATA_TASK = "kspCommonMainKotlinMetadata"
internal const val GATE_OFF_PROPERTY = "-Ppreviewkit.enabled=false"
internal const val GATE_ON_PROPERTY = "-Ppreviewkit.enabled=true"
internal const val GATE_TYPO_PROPERTY = "-Ppreviewkit.enabled=typo"
internal const val STRICT_TRUE_LINE = "strict.set(true)"
internal const val STRICT_FALSE_LINE = "strict.set(false)"
internal const val RESERVED_KSP_ARG_MESSAGE = "overrides a PreviewKit service argument"

internal const val CARDS_SOURCE_RELATIVE_PATH = "consumer/src/commonMain/kotlin/com/kit/sandbox/PreviewCards.kt"
internal const val MODELS_SOURCE_RELATIVE_PATH = "consumer/src/commonMain/kotlin/com/kit/sandbox/Models.kt"
internal const val PRIVATE_CARDS_SOURCE_RELATIVE_PATH =
    "consumer/src/commonMain/kotlin/com/kit/sandbox/PrivateCards.kt"
internal const val CONSUMER_BUILD_SCRIPT_RELATIVE_PATH = "consumer/build.gradle.kts"
internal const val CONSUMER_BUILD_DIR = "consumer/build"
internal const val FACTORIES_PREVIEWKIT_TREE =
    "consumer/build/generated/ksp/metadata/commonMain/resources/previewkit"

internal const val FACTORIES_PUBLISHED_TREE = "consumer/build/previewkit/factories"
internal const val WRAPPERS_PUBLISHED_TREE = "consumer/build/previewkit/wrappers"
internal const val FACTORIES_REPORT_FILE = "consumer/build/reports/previewkit/generation-factories.tsv"
internal const val WRAPPERS_REPORT_FILE = "consumer/build/reports/previewkit/generation-wrappers.tsv"
internal const val FACTORIES_STAGING_TREE = "consumer/build/generated/ksp/metadata/commonMain/resources/previewkit"
internal const val FACTORIES_LEGACY_KOTLIN_TREE = "consumer/build/generated/ksp/metadata/commonMain/kotlin"
internal const val WRAPPERS_LEGACY_KOTLIN_TREE = "consumer/build/generated/ksp/android/androidMain/kotlin"
internal const val KSP_CACHES_TREE = "consumer/build/kspCaches"
internal const val WRAPPERS_STAGING_MANIFEST_FILE =
    "consumer/build/generated/ksp/android/androidMain/resources/previewkit/manifest/unsupported-parameters.txt"
internal const val WRAPPERS_PUBLISHED_MANIFEST_FILE = WRAPPERS_PUBLISHED_TREE + "/unsupported-parameters.txt"

internal const val ALPHA_WRAPPER_KOTLIN_PATH = "kotlin/com/kit/sandbox/AlphaCardPreview.kt"
internal const val BETA_WRAPPER_KOTLIN_PATH = "kotlin/com/kit/sandbox/BetaCardPreview.kt"
internal const val ALPHA_FACTORY_KOTLIN_PATH = "kotlin/com/kit/sandbox/previewAlphaUiModel.kt"
internal const val BETA_FACTORY_KOTLIN_PATH = "kotlin/com/kit/sandbox/previewBetaUiModel.kt"
internal const val PRIVATE_CARD_REPORT_PATH = "src/commonMain/kotlin/com/kit/sandbox/PrivateCards.kt"

internal const val STATUS_WRITTEN = "written"
internal const val STATUS_UPDATED = "updated"
internal const val STATUS_UNCHANGED = "unchanged"
internal const val STATUS_REMOVED = "removed"
internal const val STATUS_SKIPPED = "skipped"
internal const val REASON_NONE = "-"
internal const val REASON_REMOVED = "no longer generated"
internal const val REASON_PRIVATE = "private function"

internal const val ROUND_FACTORIES = "factories"
internal const val ROUND_WRAPPERS = "wrappers"

private const val CONSUMER_PACKAGE = "com.kit.sandbox"
private const val CONSUMER_MODULE_DIR = "consumer"
private const val COMMON_MAIN_KOTLIN_PREFIX = "consumer/src/commonMain/kotlin/"
private const val KOTLIN_VERSION = "2.4.21"
private const val AGP_KMP_LIBRARY_VERSION = "9.5.3"
private const val KSP_VERSION = "2.3.14"
private const val COMPOSE_VERSION = "1.12.2"
private const val COMPILE_SDK_VERSION = 36
private const val MIN_SDK_VERSION = 30
private const val TOOLCHAIN_JDK_VERSION = 21
private const val LOG_DIRECTORY = "logs"
private const val OUTPUT_TAIL_LINES = 40
private val SNAPSHOT_SUFFIXES: Set<String> = setOf(".kt", ".tsv", ".txt", ".previewkit")
internal val PREVIEW_SOURCE_SUFFIXES: Set<String> = setOf(".kt")
private const val SDK_DIR_LINE_PREFIX = "sdk.dir="
private const val ENGINE_ROOT_PROPERTY = "previewkit.engineRoot"
private const val REGISTRY_FQN = "$CONSUMER_PACKAGE.SandboxPreviewRegistry"
private const val MISSING_REGISTRY_FQN = "$CONSUMER_PACKAGE.MissingRegistry"
internal const val DELTA_PARAM_OLD = "model: AlphaUiModel"
internal const val DELTA_PARAM_NEW = "card: AlphaUiModel"

internal data class SandboxSource(val relativePath: String, val content: String)

internal data class ReportRow(val status: String, val path: String, val reason: String)

internal data class GradleRun(val isSuccessful: Boolean, val output: String)

internal data class TreeSnapshot(
    val relativePaths: Set<String>,
    val bytes: Map<String, ByteArray>,
    val mtimes: Map<String, FileTime>,
)

private const val SANDBOX_GRADLE_PROPERTIES = """
org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g
kotlin.code.style=official
"""

private const val JVM_MAIN_KOTLIN_PREFIX = "consumer/src/main/kotlin/"
private const val SKEW_PROJECT_DIR = "skew-annotations"
private const val SKEW_GROUP = "com.previewkit.skew"
private const val SKEW_ANNOTATIONS_COORDINATES = "$SKEW_GROUP:skew-annotations:0.2.0"
private const val SKEW_KSP_PROCESSOR_COORDINATES = "io.github.artofpaganini:previewkit-ksp:0.1.8"

internal const val KSP_JVM_TASK = "kspKotlin"

private val REGISTRY_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Registry.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewKitAnnotations
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "$CONSUMER_PACKAGE.SandboxBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxPhoneSurface

@PreviewKitAnnotations(SandboxPhoneSurface::class)
internal object SandboxPreviewRegistry
""",
)

internal val BOX_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Box.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.runtime.Composable

@Composable
internal fun SandboxBox(content: @Composable () -> Unit) {
    content()
}
""",
)

internal val MODELS_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Models.kt",
    content = """
package $CONSUMER_PACKAGE

data class AlphaUiModel(
    val title: String,
)

data class BetaUiModel(
    val title: String,
)
""",
)

private val PREVIEW_CARDS_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/PreviewCards.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@SandboxPhoneSurface
@Composable
internal fun AlphaCard(model: AlphaUiModel) = Unit

@WithPreview
@SandboxPhoneSurface
@Composable
internal fun BetaCard(model: BetaUiModel) = Unit
""",
)

private val ALPHA_ONLY_CARDS_CONTENT = """
package $CONSUMER_PACKAGE

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@SandboxPhoneSurface
@Composable
internal fun AlphaCard(model: AlphaUiModel) = Unit
"""

internal val PRIVATE_CARDS_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/PrivateCards.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@SandboxPhoneSurface
@Composable
private fun PrivateCardPreview(model: AlphaUiModel) = Unit
""",
)

internal fun fullSandboxSources(): List<SandboxSource> = listOf(
    REGISTRY_SOURCE,
    BOX_SOURCE,
    MODELS_SOURCE,
    PREVIEW_CARDS_SOURCE,
)

internal fun fullSandboxSourcesWithPrivateCard(): List<SandboxSource> =
    fullSandboxSources() + PRIVATE_CARDS_SOURCE

internal fun annotationFreeSandboxSources(): List<SandboxSource> = listOf(
    REGISTRY_SOURCE,
    BOX_SOURCE,
    MODELS_SOURCE,
)

internal fun createSandbox(projectRoot: Path, sources: List<SandboxSource>): Path =
    createSandboxWithScript(projectRoot, sources, consumerBuildScript())

internal fun runGradleBuild(projectRoot: Path, label: String, vararg arguments: String): GradleRun {
    val captured = StringWriter()
    val runner = GradleRunner.create()
        .withProjectDir(projectRoot.toFile())
        .withArguments(arguments.toList())
        .forwardStdOutput(captured)
        .forwardStdError(captured)
    val run = try {
        val result = runner.build()
        GradleRun(isSuccessful = true, output = captured.toString())
    } catch (failure: UnexpectedBuildFailure) {
        GradleRun(isSuccessful = false, output = captured.toString() + failure.message)
    }
    writeRunLog(projectRoot, label, run.output)
    return run
}

internal fun replaceInSandboxFile(projectRoot: Path, relativePath: String, target: String, replacement: String) {
    val path = projectRoot.resolve(relativePath)
    val updated = Files.readString(path).replace(target, replacement)
    Files.writeString(path, updated)
}

internal fun sandboxText(projectRoot: Path, relativePath: String): String {
    return Files.readString(projectRoot.resolve(relativePath))
}

internal fun overwriteSandboxFile(projectRoot: Path, relativePath: String, content: String) {
    writeSandboxText(projectRoot, relativePath, content)
}

internal fun removeBetaCardFunction(projectRoot: Path) {
    overwriteSandboxFile(projectRoot, CARDS_SOURCE_RELATIVE_PATH, ALPHA_ONLY_CARDS_CONTENT)
}

internal fun applyMissingRegistry(projectRoot: Path) {
    replaceInSandboxFile(projectRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, REGISTRY_FQN, MISSING_REGISTRY_FQN)
}

internal fun applyDeltaParamRename(projectRoot: Path) {
    replaceInSandboxFile(projectRoot, CARDS_SOURCE_RELATIVE_PATH, DELTA_PARAM_OLD, DELTA_PARAM_NEW)
}

internal fun treeSnapshot(projectRoot: Path, baseRelativePath: String, suffixes: Set<String> = SNAPSHOT_SUFFIXES): TreeSnapshot {
    val base = projectRoot.resolve(baseRelativePath)
    if (Files.isRegularFile(base)) return singleFileSnapshot(base, suffixes)
    if (!Files.isDirectory(base)) return TreeSnapshot(relativePaths = emptySet(), bytes = emptyMap(), mtimes = emptyMap())
    val paths = Files.walk(base).use { stream ->
        stream.filter { candidate -> Files.isRegularFile(candidate) }
            .filter { file -> suffixes.any { suffix -> file.fileName.toString().endsWith(suffix) } }
            .toList()
    }
    val bytes = paths.associate { file -> invariantRelativePath(base, file) to Files.readAllBytes(file) }
    val mtimes = paths.associate { file -> invariantRelativePath(base, file) to Files.getLastModifiedTime(file) }
    return TreeSnapshot(
        relativePaths = bytes.keys,
        bytes = bytes,
        mtimes = mtimes,
    )
}

private fun singleFileSnapshot(file: Path, suffixes: Set<String>): TreeSnapshot {
    if (suffixes.none { suffix -> file.fileName.toString().endsWith(suffix) }) {
        return TreeSnapshot(relativePaths = emptySet(), bytes = emptyMap(), mtimes = emptyMap())
    }
    val relativePath = file.fileName.toString()
    return TreeSnapshot(
        relativePaths = setOf(relativePath),
        bytes = mapOf(relativePath to Files.readAllBytes(file)),
        mtimes = mapOf(relativePath to Files.getLastModifiedTime(file)),
    )
}

internal fun assertTreeUnchanged(
    projectRoot: Path,
    baseRelativePath: String,
    snapshot: TreeSnapshot,
    label: String,
    suffixes: Set<String> = SNAPSHOT_SUFFIXES,
) {
    val current = treeSnapshot(projectRoot, baseRelativePath, suffixes)
    if (current.relativePaths != snapshot.relativePaths) {
        throw AssertionError(
            label + " file set changed. expected=" + snapshot.relativePaths.sorted() +
                " actual=" + current.relativePaths.sorted(),
        )
    }
    for (relativePath in snapshot.relativePaths) {
        val expectedBytes = snapshot.bytes.getValue(relativePath)
        val actualBytes = current.bytes.getValue(relativePath)
        if (!expectedBytes.contentEquals(actualBytes)) {
            throw AssertionError(label + " content changed for " + relativePath)
        }
        val expectedMtime = snapshot.mtimes.getValue(relativePath)
        val actualMtime = current.mtimes.getValue(relativePath)
        if (expectedMtime != actualMtime) {
            throw AssertionError(label + " mtime changed for " + relativePath + ": " + expectedMtime + " -> " + actualMtime)
        }
    }
}

internal fun assertPublishedBytesRestored(projectRoot: Path, baseRelativePath: String, snapshot: TreeSnapshot, label: String) {
    val current = treeSnapshot(projectRoot, baseRelativePath)
    if (current.relativePaths != snapshot.relativePaths) {
        throw AssertionError(
            label + " file set changed after restore. expected=" + snapshot.relativePaths.sorted() +
                " actual=" + current.relativePaths.sorted(),
        )
    }
    for (relativePath in snapshot.relativePaths) {
        val expectedBytes = snapshot.bytes.getValue(relativePath)
        val actualBytes = current.bytes.getValue(relativePath)
        if (!expectedBytes.contentEquals(actualBytes)) {
            throw AssertionError(label + " content changed after restore for " + relativePath)
        }
    }
}

internal fun assertGenerationReport(projectRoot: Path, relativePath: String, round: String, expectedRows: List<ReportRow>) {
    val path = projectRoot.resolve(relativePath)
    if (!Files.isRegularFile(path)) {
        throw AssertionError("generation report is missing: " + relativePath)
    }
    val lines = Files.readAllLines(path, StandardCharsets.UTF_8)
    if (lines.firstOrNull() != "previewkit-generation-v1") {
        throw AssertionError("generation report header mismatch in " + relativePath + ": " + lines.firstOrNull())
    }
    if (lines.getOrNull(1)?.startsWith("# round") != true) {
        throw AssertionError("generation report columns line mismatch in " + relativePath)
    }
    val rows = lines.drop(2).filter { line -> line.isNotBlank() }
    val parsed = rows.map { line -> parseReportRow(line, relativePath) }
    val expectedSorted = expectedRows.sortedBy { row -> row.path }
    if (parsed != expectedSorted) {
        throw AssertionError(
            "generation report rows mismatch in " + relativePath +
                " expected=" + expectedSorted + " actual=" + parsed,
        )
    }
    val rowPaths = parsed.map { row -> row.path }
    if (rowPaths != rowPaths.sorted()) {
        throw AssertionError("generation report rows are not sorted by path in " + relativePath)
    }
}

internal fun assertContainsLine(output: String, expected: String) {
    if (!output.contains(expected)) {
        throw AssertionError("console output does not contain \"" + expected + "\". tail:" + System.lineSeparator() + outputTail(output))
    }
}

internal fun assertNotContainsLine(output: String, forbidden: String) {
    if (output.contains(forbidden)) {
        throw AssertionError("console output unexpectedly contains \"" + forbidden + "\". tail:" + System.lineSeparator() + outputTail(output))
    }
}

internal fun assertFileMissing(projectRoot: Path, relativePath: String) {
    if (Files.exists(projectRoot.resolve(relativePath))) {
        throw AssertionError("file must be absent but exists: " + relativePath)
    }
}

internal fun assertTreeHasNoFiles(projectRoot: Path, baseRelativePath: String, label: String) {
    val base = projectRoot.resolve(baseRelativePath)
    if (!Files.isDirectory(base)) return
    val files = Files.walk(base).use { stream ->
        stream.filter { candidate -> Files.isRegularFile(candidate) }.toList()
    }
    if (files.isNotEmpty()) {
        throw AssertionError(label + " must not hold cached files, found " + files.size + ": " + files.joinToString(separator = ", "))
    }
}

internal fun fileBytes(projectRoot: Path, relativePath: String): ByteArray {
    return Files.readAllBytes(projectRoot.resolve(relativePath))
}

internal fun fileMtime(projectRoot: Path, relativePath: String): FileTime {
    return Files.getLastModifiedTime(projectRoot.resolve(relativePath))
}

internal fun assertFileUnchanged(
    projectRoot: Path,
    relativePath: String,
    expectedBytes: ByteArray,
    expectedMtime: FileTime,
    label: String,
) {
    val currentBytes = fileBytes(projectRoot, relativePath)
    if (!expectedBytes.contentEquals(currentBytes)) {
        throw AssertionError(label + " content changed for " + relativePath)
    }
    val currentMtime = fileMtime(projectRoot, relativePath)
    if (expectedMtime != currentMtime) {
        throw AssertionError(label + " mtime changed for " + relativePath + ": " + expectedMtime + " -> " + currentMtime)
    }
}

internal fun assertFilePresent(projectRoot: Path, relativePath: String) {
    if (!Files.isRegularFile(projectRoot.resolve(relativePath))) {
        throw AssertionError("file must be present but is missing: " + relativePath)
    }
}

internal fun deleteRecursively(projectRoot: Path, relativePath: String) {
    val path = projectRoot.resolve(relativePath)
    if (!Files.exists(path)) return
    Files.walk(path).use { stream ->
        stream.sorted(Comparator.reverseOrder()).forEach { candidate -> Files.deleteIfExists(candidate) }
    }
}

internal fun copyPublishedFileToLegacyPath(
    projectRoot: Path,
    publishedTreeRelativePath: String,
    fileKotlinRelativePath: String,
    legacyTreeRelativePath: String,
) {
    val source = projectRoot.resolve(publishedTreeRelativePath).resolve(fileKotlinRelativePath)
    val target = projectRoot.resolve(legacyTreeRelativePath).resolve(fileKotlinRelativePath)
    Files.createDirectories(target.parent)
    Files.copy(source, target)
}

private fun parseReportRow(line: String, relativePath: String): ReportRow {
    val fields = line.split("\t")
    if (fields.size != 4) {
        throw AssertionError("generation report row has unexpected fields in " + relativePath + ": " + line)
    }
    if (fields[0] != ROUND_FACTORIES && fields[0] != ROUND_WRAPPERS) {
        throw AssertionError("generation report row has unexpected round in " + relativePath + ": " + line)
    }
    return ReportRow(status = fields[1], path = fields[2], reason = fields[3])
}

private fun outputTail(output: String): String {
    val lines = output.lines()
    return if (lines.size <= OUTPUT_TAIL_LINES) output else lines.takeLast(OUTPUT_TAIL_LINES).joinToString(separator = System.lineSeparator())
}

private fun invariantRelativePath(base: Path, file: Path): String {
    return base.relativize(file).joinToString(separator = "/") { segment -> segment.toString() }
}

private fun writeRunLog(projectRoot: Path, label: String, output: String) {
    val logDirectory = projectRoot.resolve(LOG_DIRECTORY)
    Files.createDirectories(logDirectory)
    Files.writeString(logDirectory.resolve(label + ".log"), output)
}

private fun writeSandboxText(projectRoot: Path, relativePath: String, content: String) {
    val path = projectRoot.resolve(relativePath)
    path.parent?.let { parent -> Files.createDirectories(parent) }
    Files.writeString(path, content, StandardCharsets.UTF_8)
}

private fun engineRoot(): Path {
    val engineRootValue = System.getProperty(ENGINE_ROOT_PROPERTY)
        ?: throw AssertionError("system property " + ENGINE_ROOT_PROPERTY + " is not set")
    return Path.of(engineRootValue)
}

private fun sdkDirectory(engineRoot: Path): String {
    val localProperties = engineRoot.resolve("local.properties")
    if (Files.isRegularFile(localProperties)) {
        val sdkLine = Files.readAllLines(localProperties).firstOrNull { line -> line.startsWith(SDK_DIR_LINE_PREFIX) }
        if (sdkLine != null) return sdkLine.removePrefix(SDK_DIR_LINE_PREFIX)
    }
    return System.getenv("ANDROID_HOME") ?: throw AssertionError("Android SDK not found: local.properties sdk.dir or ANDROID_HOME required")
}

private fun settingsContent(engineRoot: Path): String {
    return """
pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

buildCache {
    local {
        isEnabled = true
    }
}

includeBuild("$engineRoot")
rootProject.name = "previewkit-sandbox"
include("$CONSUMER_MODULE_DIR")
"""
}

private fun consumerBuildScript(): String {
    return """
plugins {
    id("org.jetbrains.kotlin.multiplatform") version "$KOTLIN_VERSION"
    id("com.android.kotlin.multiplatform.library") version "$AGP_KMP_LIBRARY_VERSION"
    id("org.jetbrains.kotlin.plugin.compose") version "$KOTLIN_VERSION"
    id("org.jetbrains.compose") version "$COMPOSE_VERSION"
    id("com.google.devtools.ksp") version "$KSP_VERSION"
    id("io.github.artofpaganini.previewkit")
}

kotlin {
    jvmToolchain($TOOLCHAIN_JDK_VERSION)

    android {
        namespace = "$CONSUMER_PACKAGE"
        compileSdk = $COMPILE_SDK_VERSION
        minSdk = $MIN_SDK_VERSION
    }

    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:$COMPOSE_VERSION")
            implementation("org.jetbrains.compose.ui:ui-tooling-preview:$COMPOSE_VERSION")
        }
    }
}

previewToolkit {
    registry.set("$REGISTRY_FQN")
    strict.set(true)
}
"""
}

private val TWO_SURFACE_REGISTRY_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Registry.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewKitAnnotations
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "$CONSUMER_PACKAGE.SandboxBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxPhoneSurface

@PreviewSurface(id = "tablet", boxFqn = "$CONSUMER_PACKAGE.SandboxTabletBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxTabletSurface

@PreviewKitAnnotations(SandboxPhoneSurface::class, SandboxTabletSurface::class)
internal object SandboxPreviewRegistry
""",
)

private val TWO_BOX_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Box.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.runtime.Composable

@Composable
internal fun SandboxBox(content: @Composable () -> Unit) {
    content()
}

@Composable
internal fun SandboxTabletBox(content: @Composable () -> Unit) {
    content()
}
""",
)

private val LEAF_ANNOTATIONS_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Leaves.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewDevice
import com.previewkit.annotation.PreviewType

@PreviewDevice(PreviewType.FOLD_LANDSCAPE)
@Preview(name = "Fold landscape", device = "spec:width=673dp,height=841dp", showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxLeafFold

@PreviewDevice(PreviewType.TABLET_LANDSCAPE)
@Preview(name = "Tablet landscape", device = "spec:width=800dp,height=1280dp", showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxLeafTablet

@Preview(name = "Composite", showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxComposite

@PreviewDevice(PreviewType.FOLD_PORTRAIT)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxLeafBroken
""",
)

private val SURFACES_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Surfaces.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "$CONSUMER_PACKAGE.SandboxBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxPhoneSurface

@PreviewSurface(id = "tablet", boxFqn = "$CONSUMER_PACKAGE.SandboxTabletBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxTabletSurface
""",
)

private fun registryHolderSource(entries: List<String>): SandboxSource {
    val entryList = entries.joinToString(separator = ", ") { entry -> "$entry::class" }
    return SandboxSource(
        relativePath = "com/kit/sandbox/Registry.kt",
        content = """
package $CONSUMER_PACKAGE

import com.previewkit.annotation.PreviewKitAnnotations

@PreviewKitAnnotations($entryList)
internal object SandboxPreviewRegistry
""",
    )
}

internal fun twoSurfaceSandboxSources(cards: List<SandboxSource>): List<SandboxSource> =
    listOf(TWO_SURFACE_REGISTRY_SOURCE, TWO_BOX_SOURCE, MODELS_SOURCE) + cards

internal fun leafRegistrySandboxSources(entries: List<String>, cards: List<SandboxSource>): List<SandboxSource> =
    listOf(LEAF_ANNOTATIONS_SOURCE, SURFACES_SOURCE, registryHolderSource(entries), TWO_BOX_SOURCE, MODELS_SOURCE) + cards

private val MIXED_REGISTRY_SOURCE = SandboxSource(
    relativePath = "com/kit/sandbox/Registry.kt",
    content = """
package $CONSUMER_PACKAGE

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewCompactPortrait
import com.previewkit.annotation.PreviewFoldLandscape
import com.previewkit.annotation.PreviewKitAnnotations
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "$CONSUMER_PACKAGE.SandboxBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SandboxPhoneSurface

@PreviewKitAnnotations(
    PreviewCompactPortrait::class,
    PreviewFoldLandscape::class,
    SandboxPhoneSurface::class,
)
internal object SandboxPreviewRegistry
""",
)

internal fun mixedRegistrySandboxSources(cards: List<SandboxSource>): List<SandboxSource> =
    listOf(MIXED_REGISTRY_SOURCE, BOX_SOURCE, MODELS_SOURCE) + cards

private const val SKEW_PREVIEW_TYPE_SOURCE = """
package com.previewkit.annotation

public enum class PreviewType {
    COMPACT_PORTRAIT,
    COMPACT_LANDSCAPE,
    TABLET_PORTRAIT,
    TABLET_LANDSCAPE,
    FOLD_PORTRAIT,
    FOLD_LANDSCAPE,
}
"""

private const val SKEW_WITH_PREVIEW_SOURCE = """
package com.previewkit.annotation

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
public annotation class WithPreview(
    val variant: Int = 0,
    val priority: Int = 0,
    vararg val type: PreviewType,
)
"""

private const val SKEW_BUILD_SCRIPT = """
plugins {
    id("org.jetbrains.kotlin.jvm") version "$KOTLIN_VERSION"
}

group = "$SKEW_GROUP"
version = "0.2.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain($TOOLCHAIN_JDK_VERSION)
}
"""

internal fun createSandboxWithSkewAnnotations(projectRoot: Path, sources: List<SandboxSource>): Path {
    val engineRoot = engineRoot()
    Files.createDirectories(projectRoot.resolve(CONSUMER_MODULE_DIR))
    writeSandboxText(projectRoot, "settings.gradle.kts", skewSettingsContent(engineRoot))
    writeSandboxText(projectRoot, "gradle.properties", SANDBOX_GRADLE_PROPERTIES)
    writeSandboxText(projectRoot, "local.properties", SDK_DIR_LINE_PREFIX + sdkDirectory(engineRoot) + "\n")
    writeSandboxText(projectRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, skewConsumerBuildScript())
    writeSandboxText(projectRoot, "$SKEW_PROJECT_DIR/build.gradle.kts", SKEW_BUILD_SCRIPT)
    writeSandboxText(projectRoot, "$SKEW_PROJECT_DIR/src/main/kotlin/com/previewkit/annotation/PreviewType.kt", SKEW_PREVIEW_TYPE_SOURCE)
    writeSandboxText(projectRoot, "$SKEW_PROJECT_DIR/src/main/kotlin/com/previewkit/annotation/WithPreview.kt", SKEW_WITH_PREVIEW_SOURCE)
    for (source in sources) {
        writeSandboxText(projectRoot, JVM_MAIN_KOTLIN_PREFIX + source.relativePath, source.content)
    }
    return projectRoot
}

private fun skewSettingsContent(engineRoot: Path): String {
    return """
pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

includeBuild("$engineRoot")
includeBuild("$SKEW_PROJECT_DIR")
rootProject.name = "previewkit-sandbox-skew"
include("$CONSUMER_MODULE_DIR")
"""
}

private fun skewConsumerBuildScript(): String {
    return """
plugins {
    id("org.jetbrains.kotlin.jvm") version "$KOTLIN_VERSION"
    id("org.jetbrains.kotlin.plugin.compose") version "$KOTLIN_VERSION"
    id("org.jetbrains.compose") version "$COMPOSE_VERSION"
    id("com.google.devtools.ksp") version "$KSP_VERSION"
}

dependencies {
    implementation("org.jetbrains.compose.runtime:runtime:$COMPOSE_VERSION")
    implementation("org.jetbrains.compose.ui:ui-tooling-preview:$COMPOSE_VERSION")
    implementation("$SKEW_ANNOTATIONS_COORDINATES")
    ksp("$SKEW_KSP_PROCESSOR_COORDINATES")
}

ksp {
    arg("previewkit.enabled", "true")
}

kotlin {
    jvmToolchain($TOOLCHAIN_JDK_VERSION)
}
"""
}

internal fun builtinConsumerBuildScript(
    defaultBoxFqn: String,
    namePrefixValue: String? = null,
): String {
    val defaultBoxLine = if (defaultBoxFqn.isEmpty()) "" else "    defaultBox.set(\"$defaultBoxFqn\")\n"
    val namePrefixLine = if (namePrefixValue == null) "" else "    namePrefix.set(\"$namePrefixValue\")\n"
    return """
plugins {
    id("org.jetbrains.kotlin.multiplatform") version "$KOTLIN_VERSION"
    id("com.android.kotlin.multiplatform.library") version "$AGP_KMP_LIBRARY_VERSION"
    id("org.jetbrains.kotlin.plugin.compose") version "$KOTLIN_VERSION"
    id("org.jetbrains.compose") version "$COMPOSE_VERSION"
    id("com.google.devtools.ksp") version "$KSP_VERSION"
    id("io.github.artofpaganini.previewkit")
}

kotlin {
    jvmToolchain($TOOLCHAIN_JDK_VERSION)

    android {
        namespace = "$CONSUMER_PACKAGE"
        compileSdk = $COMPILE_SDK_VERSION
        minSdk = $MIN_SDK_VERSION
    }

    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:$COMPOSE_VERSION")
            implementation("org.jetbrains.compose.ui:ui-tooling-preview:$COMPOSE_VERSION")
        }
    }
}

previewToolkit {
    strict.set(true)
$defaultBoxLine$namePrefixLine}
"""
}

internal fun createSandboxWithScript(projectRoot: Path, sources: List<SandboxSource>, buildScript: String): Path {
    val engineRoot = engineRoot()
    Files.createDirectories(projectRoot.resolve(CONSUMER_MODULE_DIR))
    writeSandboxText(projectRoot, "settings.gradle.kts", settingsContent(engineRoot))
    writeSandboxText(projectRoot, "gradle.properties", SANDBOX_GRADLE_PROPERTIES)
    writeSandboxText(projectRoot, "local.properties", SDK_DIR_LINE_PREFIX + sdkDirectory(engineRoot) + "\n")
    writeSandboxText(projectRoot, CONSUMER_BUILD_SCRIPT_RELATIVE_PATH, buildScript)
    for (source in sources) {
        writeSandboxText(projectRoot, COMMON_MAIN_KOTLIN_PREFIX + source.relativePath, source.content)
    }
    return projectRoot
}
