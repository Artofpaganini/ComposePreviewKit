package com.previewkit.goldenkmp

import com.previewkit.annotation.PreviewMock

enum class GoldenKmpTone {
    PRIMARY,
    SECONDARY,
}

@PreviewMock
data class GoldenKmpPrimitivesModel(
    val flag: Boolean,
    val count: Int,
    val amount: Long,
    val ratio: Double,
    val scale: Float,
    val title: String,
)

@PreviewMock
data class GoldenKmpCollectionsModel(
    val titles: List<String>,
    val tones: Map<GoldenKmpTone, String>,
)
