package com.previewkit.gradle.round

import com.previewkit.gradle.publish.PreviewPublishCounts
import com.previewkit.gradle.publish.PreviewPublishResult
import com.previewkit.gradle.publish.PreviewPublishRound
import com.previewkit.gradle.publish.publishStagedPreviews
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import javax.inject.Inject

private const val ROUND_FACTORIES_ID = "factories"
private const val ROUND_WRAPPERS_ID = "wrappers"
private const val LOCK_STATE_DIRECTORY = "state"
private const val LOCK_FILE_SUFFIX = ".lock"
private const val SUMMARY_SEPARATOR = ", "
private const val ROUNDS_DIRECTORY = "rounds"
private const val EMPTY_MARKER_SUFFIX = ".empty"
private const val DEGRADED_MARKER_SUFFIX = ".degraded"
private const val DEGRADED_SUMMARY_LINE = "degraded: registry not resolved"
private const val NOTHING_GENERATED_PREFIX = "nothing to generate: "
private const val NO_ANNOTATIONS_REASON = "no @WithPreview in module"
private const val GATE_OFF_REASON = "previews disabled by gate"
private const val UNKNOWN_ROUND_MESSAGE = "unknown PreviewKit round id"

internal class PreviewRoundSpec @Inject constructor(
    @get:Input
    val id: String,
)

@CacheableTask
internal abstract class PreviewPublishTask : DefaultTask() {

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val roundInputs: ConfigurableFileCollection

    @get:Internal
    abstract val stagingDir: DirectoryProperty

    @get:Nested
    abstract val round: Property<PreviewRoundSpec>

    @get:Input
    abstract val gateEnabled: Property<Boolean>

    @get:Input
    abstract val androidRoundWired: Property<Boolean>

    @get:OutputDirectory
    abstract val publishedDir: DirectoryProperty

    @get:OutputFile
    abstract val reportFile: RegularFileProperty

    @get:Internal
    abstract val roundState: Property<PreviewRoundStateService>

    @get:Internal
    abstract val modulePath: Property<String>

    @TaskAction
    internal fun publish() {
        checkAndroidRoundGate()
        val result = publishStagedPreviews(
            stagingDir = stagingDir.get().asFile.toPath(),
            publishedDir = publishedDir.get().asFile.toPath(),
            round = publishRound(),
            reportFile = reportFile.get().asFile.toPath(),
            lockFile = lockFilePath().toPath(),
        )
        when (result) {
            is PreviewPublishResult.Failure -> throw GradleException(failureMessage(result.reason))
            is PreviewPublishResult.Success -> logSummary(result.counts)
        }
    }

    internal fun androidRoundPending(): Boolean {
        val state = roundState.get()
        return state.androidRoundInGraph.get() && !state.androidRoundSucceeded.get()
    }

    private fun checkAndroidRoundGate() {
        if (round.get().id != ROUND_FACTORIES_ID) return
        if (!androidRoundPending()) return
        throw GradleException(
            modulePrefix() + "android round was in the task graph and did not complete; factories stay unpublished",
        )
    }

    private fun publishRound(): PreviewPublishRound {
        return when (val roundId = round.get().id) {
            ROUND_WRAPPERS_ID -> PreviewPublishRound.WRAPPERS
            ROUND_FACTORIES_ID -> PreviewPublishRound.FACTORIES
            else -> throw GradleException(modulePrefix() + UNKNOWN_ROUND_MESSAGE + " '" + roundId + "'")
        }
    }

    private fun lockFilePath(): File {
        val stateDirectory = File(publishedDir.get().asFile.parentFile, LOCK_STATE_DIRECTORY)
        stateDirectory.mkdirs()
        return File(stateDirectory, round.get().id + LOCK_FILE_SUFFIX)
    }

    private fun failureMessage(reason: String): String {
        return modulePrefix() + reason
    }

    private fun logSummary(counts: PreviewPublishCounts) {
        reportDegradedRound()
        val changes = counts.written + counts.updated + counts.removed
        if (changes == 0 && counts.unchanged == 0 && counts.skipped == 0) {
            logger.lifecycle(modulePrefix() + round.get().id + ": " + NOTHING_GENERATED_PREFIX + zeroReason())
            return
        }
        val parts = buildList {
            if (counts.written > 0) add(counts.written.toString() + " written")
            if (counts.updated > 0) add(counts.updated.toString() + " updated")
            if (counts.removed > 0) add(counts.removed.toString() + " removed")
            if (counts.unchanged > 0) add(counts.unchanged.toString() + " unchanged")
            if (counts.skipped > 0) add(counts.skipped.toString() + " skipped")
        }
        val prefix = when {
            counts.written + counts.updated > 0 -> "generated: "
            counts.removed > 0 -> "changed: "
            else -> "no changes: "
        }
        logger.lifecycle(modulePrefix() + round.get().id + ": " + prefix + parts.joinToString(separator = SUMMARY_SEPARATOR))
    }

    private fun reportDegradedRound() {
        if (!gateEnabled.get()) return
        if (!roundFlagExists(DEGRADED_MARKER_SUFFIX)) return
        logger.warn(modulePrefix() + round.get().id + ": " + DEGRADED_SUMMARY_LINE)
    }

    private fun zeroReason(): String {
        if (gateEnabled.get()) return NO_ANNOTATIONS_REASON
        return GATE_OFF_REASON
    }

    private fun roundFlagExists(suffix: String): Boolean {
        return roundFlagFile(suffix).isFile
    }

    private fun roundFlagFile(suffix: String): File {
        val stagingRoot = stagingDir.get().asFile.parentFile.parentFile
        return File(stagingRoot, ROUNDS_DIRECTORY + "/" + round.get().id + suffix)
    }

    private fun modulePrefix(): String {
        return "PreviewKit " + modulePath.get() + " "
    }
}
