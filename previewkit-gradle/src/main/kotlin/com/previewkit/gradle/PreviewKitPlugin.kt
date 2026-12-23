package com.previewkit.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project

private const val KSP_PLUGIN_ID = "com.google.devtools.ksp"
private const val KMP_PLUGIN_ID = "org.jetbrains.kotlin.multiplatform"
private const val ANDROID_LIBRARY_PLUGIN_ID = "com.android.library"
private const val ANDROID_APPLICATION_PLUGIN_ID = "com.android.application"

private const val DEFAULT_COLLECTION_SIZE = 2
private const val DEFAULT_PROVIDER_VARIANTS = 3

private const val KSP_MAIN_CONFIG = "ksp"
private const val KSP_COMMON_METADATA_CONFIG = "kspCommonMainMetadata"
private const val KSP_DEBUG_CONFIG = "kspDebug"
private const val KSP_DEBUG_TASK = "kspDebugKotlin"
private const val KSP_CONFIG_PREFIX = "ksp"
private const val PROCESSOR_CLASSPATH_SUFFIX = "ProcessorClasspath"
private const val DEBUG_VARIANT_SEGMENT = "Debug"
private const val RELEASE_VARIANT_SEGMENT = "Release"
private const val COMPILE_ONLY_CONFIG = "compileOnly"

private const val PREVIEWS_TASK = "previews"
private const val PREVIEWS_TASK_GROUP = "preview"
private const val PREVIEWS_PLAIN_DESCRIPTION =
    "Regenerate @WithPreview Compose previews (KSP only, no full build)"

private const val COVERAGE_REPORT_TASK = "previewCoverageReport"
private const val COVERAGE_REPORT_GROUP = "previewkit"
private const val COVERAGE_REPORT_DESCRIPTION =
    "Aggregated @WithPreview coverage: generated wrappers plus unsupported/private manifest records across the repository"

private const val DEFAULT_GATE_ARG_NAME = "previewkit.enabled"

/**
 * Единая точка подключения PreviewKit к модулю-потребителю.
 *
 * apply делает:
 * - применяет ksp-плагин;
 * - KMP: подключает двухраундную генерацию (metadata KSP - фабрики, android KSP - обёртки) со staging,
 *   задачами publishPreviewKitFactories/publishPreviewKitWrappers и канонической generatePreviews
 *   (previews - устаревший алиас); компиляции читают build/previewkit/{factories,wrappers};
 * - Android (library/application) без KMP: вешает процессор только в debug-процессорные конфигурации
 *   (kspDebug и ksp<Variant>DebugKotlinProcessorClasspath), release остаётся без процессора, аннотации -
 *   compileOnly; сгенерированные обёртки требуют androidx compose tooling-preview в debug-классpath;
 * - пробрасывает конфиг DSL в ksp-аргументы (гейт: свойство <gateArgName> побеждает DSL);
 * - регистрирует previewCoverageReport.
 */
class PreviewKitPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        val extension = target.extensions.create("previewToolkit", PreviewToolkitExtension::class.java)
        applyDefaults(extension)

        registerCoverageReportTask(target)

        target.pluginManager.apply(KSP_PLUGIN_ID)

        target.pluginManager.withPlugin(KMP_PLUGIN_ID) {
            wirePreviewKitKmp(target, extension)
        }

        target.pluginManager.withPlugin(ANDROID_LIBRARY_PLUGIN_ID) {
            deferPlainAndroidWiring(target, extension)
        }

        target.pluginManager.withPlugin(ANDROID_APPLICATION_PLUGIN_ID) {
            deferPlainAndroidWiring(target, extension)
        }
    }

    private fun applyDefaults(extension: PreviewToolkitExtension) {
        extension.enabled.convention(true)
        extension.gateArgName.convention(DEFAULT_GATE_ARG_NAME)
        extension.strict.convention(false)
        extension.registry.convention("")
        extension.defaultBox.convention("")
        extension.namePrefix.convention("")
        extension.nameSuffixes.convention(emptyList())
        extension.collectionSize.convention(DEFAULT_COLLECTION_SIZE)
        extension.providerVariants.convention(DEFAULT_PROVIDER_VARIANTS)
        extension.unsupportedStub.convention(true)
    }

    private fun registerCoverageReportTask(target: Project) {
        target.tasks.register(COVERAGE_REPORT_TASK, PreviewCoverageReportTask::class.java) { task ->
            task.group = COVERAGE_REPORT_GROUP
            task.description = COVERAGE_REPORT_DESCRIPTION
            task.projectRoot.set(target.layout.projectDirectory)
        }
    }

    private fun deferPlainAndroidWiring(target: Project, extension: PreviewToolkitExtension) {
        target.afterEvaluate { evaluated ->
            if (evaluated.pluginManager.hasPlugin(KMP_PLUGIN_ID)) return@afterEvaluate
            if (PREVIEWS_TASK in evaluated.tasks.names) return@afterEvaluate
            wirePlainAndroid(evaluated, extension)
        }
    }

    private fun wirePlainAndroid(target: Project, extension: PreviewToolkitExtension) {
        target.dependencies.add(COMPILE_ONLY_CONFIG, annotationsCoordinates)
        registerPlainPreviewsTask(target)

        target.afterEvaluate { evaluated ->
            evaluated.configurations
                .matching { config -> isProcessorConfiguration(config.name) }
                .configureEach { config ->
                    config.dependencies.add(evaluated.dependencies.create(kspCoreCoordinates))
                }
            wireMockProviders(evaluated, extension, configFilter = { configName -> isProcessorConfiguration(configName) })
            configureProcessorArgs(evaluated, extension)
        }
    }

    private fun registerPlainPreviewsTask(target: Project) {
        target.tasks.register(PREVIEWS_TASK) { task ->
            task.group = PREVIEWS_TASK_GROUP
            task.description = PREVIEWS_PLAIN_DESCRIPTION
            task.dependsOn(KSP_DEBUG_TASK)
            task.doLast { finished -> finished.logger.warn(PREVIEWS_DEPRECATION_MESSAGE) }
        }
    }

    private fun isProcessorConfiguration(configName: String): Boolean =
        configName == KSP_MAIN_CONFIG ||
            configName == KSP_COMMON_METADATA_CONFIG ||
            configName == KSP_DEBUG_CONFIG ||
            configName.startsWith(KSP_CONFIG_PREFIX) &&
            configName.endsWith(PROCESSOR_CLASSPATH_SUFFIX) &&
            configName.contains(DEBUG_VARIANT_SEGMENT) &&
            !configName.contains(RELEASE_VARIANT_SEGMENT)
}
