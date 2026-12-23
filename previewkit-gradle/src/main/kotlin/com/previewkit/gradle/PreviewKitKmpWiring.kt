package com.previewkit.gradle

import com.google.devtools.ksp.gradle.KspAATask
import com.google.devtools.ksp.gradle.KspExtension
import com.google.devtools.ksp.gradle.KspGradleSubplugin
import com.previewkit.gradle.round.PreviewPublishTask
import com.previewkit.gradle.round.PreviewRoundSpec
import com.previewkit.gradle.round.PreviewRoundStateService
import com.previewkit.gradle.round.PreviewSummaryTask
import org.gradle.api.artifacts.Dependency
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskCollection
import org.gradle.api.tasks.TaskProvider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask
import java.util.Properties

private const val VERSION_RESOURCE_PATH = "/previewkit-plugin.properties"
private const val VERSION_PROPERTY = "previewkitVersion"
private const val ARTIFACT_GROUP = "io.github.artofpaganini"
private const val ANNOTATIONS_ARTIFACT = "previewkit-annotations"
private const val KSP_CORE_ARTIFACT = "previewkit-ksp"

private val bundledPreviewKitVersion: String by lazy {
    val stream = PreviewKitPlugin::class.java.getResourceAsStream(VERSION_RESOURCE_PATH)
        ?: error("PreviewKit plugin: bundled $VERSION_RESOURCE_PATH is missing")
    Properties().apply { stream.use { input -> load(input) } }
        .getProperty(VERSION_PROPERTY)
        ?: error("PreviewKit plugin: $VERSION_PROPERTY is missing in $VERSION_RESOURCE_PATH")
}
internal val annotationsCoordinates: String by lazy {
    "$ARTIFACT_GROUP:$ANNOTATIONS_ARTIFACT:$bundledPreviewKitVersion"
}
internal val kspCoreCoordinates: String by lazy {
    "$ARTIFACT_GROUP:$KSP_CORE_ARTIFACT:$bundledPreviewKitVersion"
}

private const val KSP_METADATA_CONFIG = "kspCommonMainMetadata"
private const val KSP_ANDROID_CONFIG = "kspAndroid"
private const val KSP_METADATA_TASK = "kspCommonMainKotlinMetadata"
private const val KSP_METADATA_TARGET = "metadata"
private const val KSP_METADATA_SOURCE_SET = "commonMain"
private const val KSP_ANDROID_TASK = "kspAndroidMain"
private const val KSP_ANDROID_TARGET = "android"
private const val KSP_ANDROID_SOURCE_SET = "androidMain"

private const val COMMON_MAIN_SOURCE_SET = "commonMain"
private const val ANDROID_MAIN_SOURCE_SET = "androidMain"
private const val KSP_STAGING_ROOT = "previewkit/staging"
private const val KSP_ROUNDS_ROOT = "previewkit/rounds"
private const val KSP_MANIFEST_ROOT = "previewkit/manifest"
private const val MANIFEST_FILE_NAME = "unsupported-parameters.txt"
private const val PUBLISHED_ROOT = "previewkit"
private const val FACTORIES_DIRECTORY = "factories"
private const val WRAPPERS_DIRECTORY = "wrappers"
private const val REPORTS_DIRECTORY = "reports/previewkit"
private const val FACTORIES_REPORT_FILE = "generation-factories.tsv"
private const val WRAPPERS_REPORT_FILE = "generation-wrappers.tsv"

private const val PUBLISH_FACTORIES_TASK = "publishPreviewKitFactories"
private const val PUBLISH_WRAPPERS_TASK = "publishPreviewKitWrappers"
private const val ANDROID_ROUND_TASK = "previewKitAndroidRound"
private const val GENERATE_PREVIEWS_TASK = "generatePreviews"
private const val PREVIEWS_TASK = "previews"
private const val PREVIEW_SUMMARY_TASK = "previewKitSummary"
private const val TASK_GROUP = "preview"
private const val GENERATE_PREVIEWS_DESCRIPTION =
    "Generate PreviewKit factories and wrappers from both KSP rounds"
private const val SUMMARY_TASK_DESCRIPTION =
    "Prints the aggregated PreviewKit no-change summary for the module"
internal const val PREVIEWS_DEPRECATION_MESSAGE =
    "PreviewKit: task 'previews' is deprecated, use 'generatePreviews' instead (removed in 0.2.0)"
private const val SERVICE_NAME_PREFIX = "previewkitRoundState"

private const val COMPLETE_MARKER_SUFFIX = ".complete"
private const val EMPTY_MARKER_SUFFIX = ".empty"
private const val DEGRADED_MARKER_SUFFIX = ".degraded"

private const val KSP_ARG_GATE_NAME_KEY = "previewkit.gateArgName"
private const val KSP_ARG_GENERATE = "previewkit.generate"
private const val KSP_ARG_REGISTRY = "previewkit.registry"
private const val KSP_ARG_DEFAULT_BOX = "previewkit.defaultBox"
private const val KSP_ARG_NAME_PREFIX = "previewkit.namePrefix"
private const val KSP_ARG_NAME_SUFFIXES = "previewkit.nameSuffixes"
private const val KSP_ARG_COLLECTION_SIZE = "previewkit.collectionSize"
private const val KSP_ARG_PROVIDER_VARIANTS = "previewkit.providerVariants"
private const val KSP_ARG_STRICT = "previewkit.strict"
private const val KSP_ARG_UNSUPPORTED_STUB = "previewkit.unsupportedStub"
private const val KSP_ARG_OUTPUT_ROUTING = "previewkit.outputRouting"
private const val KSP_ARG_ROUND = "previewkit.round"
private const val KSP_ARG_FACTORIES = "previewMock.factories"
private val RESERVED_KSP_ARG_KEYS = setOf(KSP_ARG_ROUND, KSP_ARG_OUTPUT_ROUTING, KSP_ARG_GENERATE)
private const val RESERVED_KSP_ARG_MESSAGE =
    "overrides a PreviewKit service argument; remove it from the previewToolkit extension"
private const val OUTPUT_ROUTING_STAGING = "staging"
private const val GENERATION_MODE_AUTO = "AUTO"
private const val ROUND_FACTORIES_ID = "factories"
private const val ROUND_WRAPPERS_ID = "wrappers"
private const val STRICT_PROPERTY_SUFFIX = ".strict"
private const val KSP_COMPATIBILITY_MESSAGE = "PreviewKit requires KSP 2.3.x gradle plugin"
private const val LEGACY_ANDROID_TARGET_MESSAGE =
    "PreviewKit: android target found but the '" + KSP_ANDROID_TASK + "' task is missing. " +
        "Apply 'com.android.kotlin.multiplatform.library' before PreviewKit; " +
        "the legacy androidTarget() DSL and AGP flavors are not supported."
private const val FACTORIES_CACHE_GUARD_REASON =
    "PreviewKit factories stay out of the build cache while the android round is pending"

private const val FACTORY_ENTRY_SEPARATOR = ","
private const val FACTORY_KV_SEPARATOR = ":"
private const val SUFFIXES_SEPARATOR = ","

internal fun wirePreviewKitKmp(target: Project, extension: PreviewToolkitExtension) {
    val serviceProvider: Provider<PreviewRoundStateService> = target.gradle.sharedServices
        .registerIfAbsent(SERVICE_NAME_PREFIX + target.path, PreviewRoundStateService::class.java) { }

    val stagingFactories = kspStagingDir(target, KSP_METADATA_TARGET, KSP_METADATA_SOURCE_SET, ROUND_FACTORIES_ID)
    val stagingWrappers = kspStagingDir(target, KSP_ANDROID_TARGET, KSP_ANDROID_SOURCE_SET, ROUND_WRAPPERS_ID)
    val publishedFactories = target.layout.buildDirectory.dir("$PUBLISHED_ROOT/$FACTORIES_DIRECTORY")
    val publishedWrappers = target.layout.buildDirectory.dir("$PUBLISHED_ROOT/$WRAPPERS_DIRECTORY")

    val metadataTasks: TaskCollection<Task> = target.tasks.matching { task -> task.name == KSP_METADATA_TASK }
    val androidTasks: TaskCollection<Task> = target.tasks.matching { task -> task.name == KSP_ANDROID_TASK }
    val androidRound: TaskProvider<Task> = target.tasks.register(ANDROID_ROUND_TASK) { task ->
        task.group = TASK_GROUP
        task.description = "Tracks the android KSP round state for the publication gate"
    }

    val publishFactories: TaskProvider<PreviewPublishTask> =
        target.tasks.register(PUBLISH_FACTORIES_TASK, PreviewPublishTask::class.java) { task ->
            task.group = TASK_GROUP
            task.description = "Publish PreviewKit factories from the metadata KSP staging"
            task.stagingDir.set(stagingFactories)
            task.roundInputs.from(target.fileTree(stagingFactories))
            task.roundInputs.from(
                kspRoundFile(target, KSP_METADATA_TARGET, KSP_METADATA_SOURCE_SET, ROUND_FACTORIES_ID, COMPLETE_MARKER_SUFFIX),
            )
            task.roundInputs.from(
                kspRoundFile(target, KSP_METADATA_TARGET, KSP_METADATA_SOURCE_SET, ROUND_FACTORIES_ID, EMPTY_MARKER_SUFFIX),
            )
            task.publishedDir.set(publishedFactories)
            task.reportFile.set(target.layout.buildDirectory.file("$REPORTS_DIRECTORY/$FACTORIES_REPORT_FILE"))
            task.round.set(PreviewRoundSpec(ROUND_FACTORIES_ID))
            task.gateEnabled.set(gateEnabledProvider(target, extension))
            task.androidRoundWired.convention(false)
            task.roundState.set(serviceProvider)
            task.modulePath.set(target.path)
            task.dependsOn(metadataTasks)
            task.mustRunAfter(androidTasks, androidRound)
            task.doLast { published -> serviceProvider.get().factoriesPublished.set(true) }
            task.outputs.upToDateWhen { evaluatedTask -> !task.androidRoundPending() }
            task.outputs.doNotCacheIf(FACTORIES_CACHE_GUARD_REASON) { graphTask -> task.androidRoundPending() }
        }

    val publishWrappers: TaskProvider<PreviewPublishTask> =
        target.tasks.register(PUBLISH_WRAPPERS_TASK, PreviewPublishTask::class.java) { task ->
            task.group = TASK_GROUP
            task.description = "Publish PreviewKit wrappers from the android KSP staging"
            task.stagingDir.set(stagingWrappers)
            task.roundInputs.from(target.fileTree(stagingWrappers))
            task.roundInputs.from(
                kspRoundFile(target, KSP_ANDROID_TARGET, KSP_ANDROID_SOURCE_SET, ROUND_WRAPPERS_ID, COMPLETE_MARKER_SUFFIX),
            )
            task.roundInputs.from(
                kspRoundFile(target, KSP_ANDROID_TARGET, KSP_ANDROID_SOURCE_SET, ROUND_WRAPPERS_ID, EMPTY_MARKER_SUFFIX),
            )
            task.roundInputs.from(
                kspRoundFile(target, KSP_ANDROID_TARGET, KSP_ANDROID_SOURCE_SET, ROUND_WRAPPERS_ID, DEGRADED_MARKER_SUFFIX),
            )
            task.roundInputs.from(
                kspManifestFile(target, KSP_ANDROID_TARGET, KSP_ANDROID_SOURCE_SET),
            )
            task.publishedDir.set(publishedWrappers)
            task.reportFile.set(target.layout.buildDirectory.file("$REPORTS_DIRECTORY/$WRAPPERS_REPORT_FILE"))
            task.round.set(PreviewRoundSpec(ROUND_WRAPPERS_ID))
            task.gateEnabled.set(gateEnabledProvider(target, extension))
            task.androidRoundWired.convention(false)
            task.roundState.set(serviceProvider)
            task.modulePath.set(target.path)
            task.dependsOn(publishFactories, androidTasks)
            task.doLast { published -> serviceProvider.get().wrappersPublished.set(true) }
            task.onlyIf { graphTask -> task.androidRoundWired.get() }
        }

    val summaryTask: TaskProvider<PreviewSummaryTask> =
        target.tasks.register(PREVIEW_SUMMARY_TASK, PreviewSummaryTask::class.java) { task ->
            task.group = TASK_GROUP
            task.description = SUMMARY_TASK_DESCRIPTION
            task.factoriesReport.set(target.layout.buildDirectory.file("$REPORTS_DIRECTORY/$FACTORIES_REPORT_FILE"))
            task.wrappersReport.set(target.layout.buildDirectory.file("$REPORTS_DIRECTORY/$WRAPPERS_REPORT_FILE"))
            task.roundState.set(serviceProvider)
            task.modulePath.set(target.path)
        }

    val generatePreviews: TaskProvider<Task> = target.tasks.register(GENERATE_PREVIEWS_TASK) { task ->
        task.group = TASK_GROUP
        task.description = GENERATE_PREVIEWS_DESCRIPTION
        task.dependsOn(publishFactories)
        task.finalizedBy(summaryTask)
    }

    target.tasks.register(PREVIEWS_TASK) { task ->
        task.group = TASK_GROUP
        task.description = "Deprecated alias of generatePreviews"
        task.dependsOn(generatePreviews)
        task.doLast { finished -> finished.logger.warn(PREVIEWS_DEPRECATION_MESSAGE) }
    }

    androidTasks.configureEach { kspTask ->
        kspTask.mustRunAfter(metadataTasks)
        kspTask.finalizedBy(androidRound)
        kspTask.doFirst { ksp -> serviceProvider.get().androidRoundInGraph.set(true) }
        kspTask.doLast { ksp -> serviceProvider.get().androidRoundSucceeded.set(true) }
    }

    val commonMain = kotlinMultiplatformSources(target).sourceSets.getByName(COMMON_MAIN_SOURCE_SET)

    commonMain.kotlin.srcDir(publishedFactories)
    commonMain.dependencies {
        implementation(annotationsCoordinates)
    }
    kotlinMultiplatformSources(target).sourceSets
        .matching { sourceSet -> sourceSet.name == ANDROID_MAIN_SOURCE_SET }
        .configureEach { sourceSet ->
            sourceSet.kotlin.srcDir(target.files(publishedWrappers).builtBy(publishWrappers))
        }

    addProcessorDependencies(target, KSP_METADATA_CONFIG)
    addProcessorDependencies(target, KSP_ANDROID_CONFIG)
    val ksp = target.extensions.getByType(KspExtension::class.java)
    ksp.excludedSources.from(
        target.files(publishedFactories).builtBy(publishFactories),
        target.files(publishedWrappers).builtBy(publishWrappers),
    )
    ksp.arg(KSP_ARG_OUTPUT_ROUTING, OUTPUT_ROUTING_STAGING)
    ksp.arg(KSP_ARG_GENERATE, GENERATION_MODE_AUTO)

    target.tasks.withType(KspAATask::class.java)
        .matching { task -> task.name == KSP_METADATA_TASK }
        .configureEach { task ->
            task.kspConfig.processorOptions.put(KSP_ARG_ROUND, ROUND_FACTORIES_ID)
            task.kspConfig.apOptions.put(KSP_ARG_ROUND, ROUND_FACTORIES_ID)
        }
    target.tasks.withType(KspAATask::class.java)
        .matching { task -> task.name == KSP_ANDROID_TASK }
        .configureEach { task ->
            task.kspConfig.processorOptions.put(KSP_ARG_ROUND, ROUND_WRAPPERS_ID)
            task.kspConfig.apOptions.put(KSP_ARG_ROUND, ROUND_WRAPPERS_ID)
        }

    target.tasks.withType(KotlinCompilationTask::class.java).configureEach { task ->
        task.dependsOn(publishFactories)
    }

    target.afterEvaluate { evaluated ->
        if (hasAndroidTarget(evaluated)) {
            requireAndroidKspRound(evaluated)
            publishWrappers.configure { wrapperTask -> wrapperTask.androidRoundWired.set(true) }
            generatePreviews.configure { lifecycleTask -> lifecycleTask.dependsOn(publishWrappers) }
        }
        wireMockProviders(
            evaluated,
            extension,
            configFilter = { configName -> configName == KSP_METADATA_CONFIG || configName == KSP_ANDROID_CONFIG },
        )
        configureProcessorArgs(evaluated, extension)
    }

    target.gradle.taskGraph.whenReady { graph ->
        for (task in graph.allTasks) {
            if (task.project != target) continue
            if (task.name != KSP_METADATA_TASK && task.name != KSP_ANDROID_TASK) continue
            disableKspIncremental(task)
            if (task.name == KSP_METADATA_TASK) {
                excludePublishedFactoriesFromMetadataSources(task, commonMain, publishedFactories)
            }
        }
    }
}

private fun excludePublishedFactoriesFromMetadataSources(
    task: Task,
    commonMain: KotlinSourceSet,
    publishedFactories: Provider<Directory>,
) {
    val kspTask = task as? KspAATask ?: throw GradleException(KSP_COMPATIBILITY_MESSAGE)
    val publishedFactoriesPath = publishedFactories.map { directory -> directory.asFile.absolutePath }
    kspTask.kspConfig.commonSourceRoots.setFrom(
        commonMain.kotlin.filter { sourceDir ->
            !sourceDir.absolutePath.startsWith(publishedFactoriesPath.get())
        },
    )
}

internal fun gateEnabledProvider(target: Project, extension: PreviewToolkitExtension): Provider<Boolean> {
    return extension.gateArgName.flatMap { gateName ->
        target.providers.gradleProperty(gateName)
            .map { value -> value.toBooleanStrictOrNull() ?: extension.enabled.get() }
            .orElse(extension.enabled)
    }
}

internal fun configureProcessorArgs(target: Project, extension: PreviewToolkitExtension) {
    val ksp = target.extensions.getByType(KspExtension::class.java)
    ksp.arg(KSP_ARG_GATE_NAME_KEY, extension.gateArgName)
    ksp.arg(extension.gateArgName.get(), gateEnabledProvider(target, extension).map { gate -> gate.toString() })
    ksp.arg(KSP_ARG_STRICT, strictEnabledProvider(target, extension).map { strict -> strict.toString() })
    ksp.arg(KSP_ARG_COLLECTION_SIZE, extension.collectionSize.map { size -> size.toString() })
    ksp.arg(KSP_ARG_PROVIDER_VARIANTS, extension.providerVariants.map { variants -> variants.toString() })
    ksp.arg(KSP_ARG_UNSUPPORTED_STUB, extension.unsupportedStub.map { stub -> stub.toString() })

    val registry = extension.registry.getOrElse("")
    if (registry.isNotBlank()) {
        ksp.arg(KSP_ARG_REGISTRY, registry)
    }
    val defaultBox = extension.defaultBox.getOrElse("")
    if (defaultBox.isNotEmpty()) {
        ksp.arg(KSP_ARG_DEFAULT_BOX, defaultBox)
    }
    val namePrefix = extension.namePrefix.getOrElse("")
    if (namePrefix.isNotEmpty()) {
        ksp.arg(KSP_ARG_NAME_PREFIX, namePrefix)
    }
    val nameSuffixes = extension.nameSuffixes.getOrElse(emptyList())
    if (nameSuffixes.isNotEmpty()) {
        ksp.arg(KSP_ARG_NAME_SUFFIXES, nameSuffixes.joinToString(separator = SUFFIXES_SEPARATOR))
    }
    val typeFactories = extension.typeFactories.getOrElse(emptyMap())
    if (typeFactories.isNotEmpty()) {
        val joined = typeFactories.entries.joinToString(separator = FACTORY_ENTRY_SEPARATOR) { entry ->
            "${entry.key}$FACTORY_KV_SEPARATOR${entry.value}"
        }
        ksp.arg(KSP_ARG_FACTORIES, joined)
    }
    extension.extraArgs.getOrElse(emptyMap()).forEach { (key, value) ->
        if (key in RESERVED_KSP_ARG_KEYS) {
            throw GradleException("PreviewKit: kspArg '$key' " + RESERVED_KSP_ARG_MESSAGE)
        }
        ksp.arg(key, value)
    }
}

private fun strictEnabledProvider(target: Project, extension: PreviewToolkitExtension): Provider<Boolean> {
    return extension.gateArgName.flatMap { gateName ->
        target.providers.gradleProperty(gateName + STRICT_PROPERTY_SUFFIX)
            .map { value -> value.toBooleanStrictOrNull() ?: extension.strict.get() }
            .orElse(extension.strict)
    }
}

private fun kotlinMultiplatformSources(target: Project): KotlinMultiplatformExtension {
    return target.extensions.getByType(KotlinMultiplatformExtension::class.java)
}

private fun hasAndroidTarget(target: Project): Boolean {
    return kotlinMultiplatformSources(target).targets.any { kotlinTarget ->
        kotlinTarget.platformType == KotlinPlatformType.androidJvm
    }
}

private fun requireAndroidKspRound(target: Project) {
    if (target.tasks.names.contains(KSP_ANDROID_TASK)) return
    throw GradleException(LEGACY_ANDROID_TARGET_MESSAGE)
}

private fun kspStagingDir(
    target: Project,
    kspTarget: String,
    sourceSet: String,
    roundId: String,
): Provider<Directory> {
    return KspGradleSubplugin.getKspResourceOutputDir(target, sourceSet, kspTarget)
        .map { directory -> directory.dir("$KSP_STAGING_ROOT/$roundId") }
}

private fun kspRoundFile(
    target: Project,
    kspTarget: String,
    sourceSet: String,
    roundId: String,
    markerSuffix: String,
): Provider<RegularFile> {
    return KspGradleSubplugin.getKspResourceOutputDir(target, sourceSet, kspTarget)
        .map { directory -> directory.file("$KSP_ROUNDS_ROOT/$roundId$markerSuffix") }
}

private fun kspManifestFile(
    target: Project,
    kspTarget: String,
    sourceSet: String,
): Provider<RegularFile> {
    return KspGradleSubplugin.getKspResourceOutputDir(target, sourceSet, kspTarget)
        .map { directory -> directory.file("$KSP_MANIFEST_ROOT/$MANIFEST_FILE_NAME") }
}

private fun addProcessorDependencies(target: Project, configName: String) {
    target.configurations
        .matching { config -> config.name == configName }
        .configureEach { config ->
            config.dependencies.add(processorDependency(target))
        }
}

private fun processorDependency(target: Project): Dependency {
    return target.dependencies.create(kspCoreCoordinates)
}

internal fun wireMockProviders(
    target: Project,
    extension: PreviewToolkitExtension,
    configFilter: (String) -> Boolean,
) {
    val notations = extension.mockProviders.getOrElse(emptyList())
    if (notations.isEmpty()) return
    target.configurations
        .matching { config -> configFilter(config.name) }
        .configureEach { config ->
            for (notation in notations) {
                config.dependencies.add(mockProviderDependency(target, notation))
            }
        }
    target.logger.lifecycle(
        "PreviewKit: mockProviders added to ksp configurations: " + notations.joinToString(separator = ", "),
    )
}

internal fun mockProviderDependency(target: Project, notation: String): Dependency =
    if (notation.startsWith(":")) {
        target.dependencies.project(mapOf("path" to notation))
    } else {
        target.dependencies.create(notation)
    }

private fun disableKspIncremental(task: Task) {
    val kspTask = task as? KspAATask ?: throw GradleException(KSP_COMPATIBILITY_MESSAGE)
    try {
        kspTask.kspConfig.incremental.set(false)
    } catch (linkage: LinkageError) {
        throw GradleException(
            KSP_COMPATIBILITY_MESSAGE + ": failed to disable KSP incremental mode " +
                "(" + linkage.javaClass.simpleName + ": " + linkage.message + ")",
        )
    }
}
