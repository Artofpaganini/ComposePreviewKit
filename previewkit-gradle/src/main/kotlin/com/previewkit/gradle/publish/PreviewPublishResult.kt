package com.previewkit.gradle.publish

internal data class PreviewPublishCounts(
    val written: Int,
    val updated: Int,
    val unchanged: Int,
    val removed: Int,
    val skipped: Int,
)

internal sealed interface PreviewPublishResult {

    data class Success(
        val counts: PreviewPublishCounts,
        val logLines: List<String>,
    ) : PreviewPublishResult

    data class Failure(
        val reason: String,
        val logLines: List<String>,
    ) : PreviewPublishResult
}
