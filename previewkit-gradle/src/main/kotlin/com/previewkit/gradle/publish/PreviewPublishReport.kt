package com.previewkit.gradle.publish

import java.nio.file.Files
import java.nio.file.Path

internal const val STATUS_WRITTEN = "written"
internal const val STATUS_UPDATED = "updated"
internal const val STATUS_UNCHANGED = "unchanged"
internal const val STATUS_REMOVED = "removed"
internal const val STATUS_SKIPPED = "skipped"
internal const val REASON_NONE = "-"
internal const val REMOVED_REASON = "no longer generated"

private const val REPORT_HEADER = "previewkit-generation-v1"
private const val REPORT_COLUMNS_LINE = "# round\tstatus\tpath\treason"
private const val REPORT_FIELD_SEPARATOR = '\t'
private const val REPORT_LINE_SEPARATOR = '\n'

internal data class PublishReportRow(
    val status: String,
    val path: String,
    val reason: String,
)

internal fun writePublishReport(
    reportFile: Path,
    roundId: String,
    rows: List<PublishReportRow>,
) {
    val lines = buildList {
        add(REPORT_HEADER)
        add(REPORT_COLUMNS_LINE)
        for (row in rows.sortedBy { entry -> entry.path }) {
            add(roundId + REPORT_FIELD_SEPARATOR + row.status + REPORT_FIELD_SEPARATOR + row.path + REPORT_FIELD_SEPARATOR + row.reason)
        }
    }
    reportFile.parent?.let { parent -> Files.createDirectories(parent) }
    Files.write(reportFile, lines.joinToString(separator = REPORT_LINE_SEPARATOR.toString()).toByteArray())
}
