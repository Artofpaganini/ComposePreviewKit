package com.previewkit.gradle.round

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.nio.file.Files

private const val SUMMARY_PREFIX = "PreviewKit "
private const val NO_CHANGES_LINE = "no changes ("
private const val UNCHANGED_LABEL = " unchanged, "
private const val SKIPPED_LABEL = " skipped)"
private const val REPORT_HEADER = "previewkit-generation-v1"
private const val STATUS_WRITTEN = "written"
private const val STATUS_UPDATED = "updated"
private const val STATUS_UNCHANGED = "unchanged"
private const val STATUS_REMOVED = "removed"
private const val STATUS_SKIPPED = "skipped"

internal class PreviewReportCounts(
    val written: Int,
    val updated: Int,
    val unchanged: Int,
    val removed: Int,
    val skipped: Int,
) {

    operator fun plus(other: PreviewReportCounts): PreviewReportCounts {
        return PreviewReportCounts(
            written = written + other.written,
            updated = updated + other.updated,
            unchanged = unchanged + other.unchanged,
            removed = removed + other.removed,
            skipped = skipped + other.skipped,
        )
    }
}

@DisableCachingByDefault(because = "no-op summary must always run fresh")
internal abstract class PreviewSummaryTask : DefaultTask() {

    @get:Internal
    abstract val factoriesReport: RegularFileProperty

    @get:Internal
    abstract val wrappersReport: RegularFileProperty

    @get:Internal
    abstract val roundState: Property<PreviewRoundStateService>

    @get:Internal
    abstract val modulePath: Property<String>

    @TaskAction
    internal fun summarize() {
        val state = roundState.get()
        val counts = reportCounts(factoriesReport.orNull, state.factoriesPublished.get()) +
            reportCounts(wrappersReport.orNull, state.wrappersPublished.get())
        val changes = counts.written + counts.updated + counts.removed
        if (changes > 0) return
        if (counts.unchanged + counts.skipped == 0) return
        logger.lifecycle(
            SUMMARY_PREFIX + modulePath.get() + " " + NO_CHANGES_LINE +
                counts.unchanged + UNCHANGED_LABEL + counts.skipped + SKIPPED_LABEL,
        )
    }

    private fun reportCounts(report: RegularFile?, publishExecutedThisBuild: Boolean): PreviewReportCounts {
        if (report == null || !Files.isRegularFile(report.asFile.toPath())) {
            return PreviewReportCounts(written = 0, updated = 0, unchanged = 0, removed = 0, skipped = 0)
        }
        val lines = Files.readAllLines(report.asFile.toPath())
        val rows = lines.dropWhile { line -> line == REPORT_HEADER }
            .filter { line -> line.isNotBlank() && !line.startsWith("#") }
        var written = 0
        var updated = 0
        var unchanged = 0
        var removed = 0
        var skipped = 0
        for (row in rows) {
            when (row.split('\t').getOrNull(1)) {
                STATUS_WRITTEN -> if (publishExecutedThisBuild) written += 1 else unchanged += 1
                STATUS_UPDATED -> if (publishExecutedThisBuild) updated += 1 else unchanged += 1
                STATUS_UNCHANGED -> unchanged += 1
                STATUS_REMOVED -> removed += 1
                STATUS_SKIPPED -> skipped += 1
            }
        }
        return PreviewReportCounts(
            written = written,
            updated = updated,
            unchanged = unchanged,
            removed = removed,
            skipped = skipped,
        )
    }
}
