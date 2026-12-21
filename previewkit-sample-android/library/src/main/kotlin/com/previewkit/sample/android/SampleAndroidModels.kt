package com.previewkit.sample.android

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

enum class SampleStatus {
    ACTIVE,
    ARCHIVED,
}

data class SampleAndroidUiModel(
    val title: String,
    val tint: Color,
    val iconSize: Dp,
    val status: SampleStatus,
)

class SampleBadge(val level: Int)
