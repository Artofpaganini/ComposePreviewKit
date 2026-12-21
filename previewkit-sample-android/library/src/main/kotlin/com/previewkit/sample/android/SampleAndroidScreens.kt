package com.previewkit.sample.android

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import com.previewkit.annotation.WithPreview

@WithPreview
@SampleAndroidPhoneSurface
@Composable
internal fun SampleAndroidScreen(
    model: SampleAndroidUiModel,
    badge: SampleBadge,
    painter: Painter,
    icon: ImageVector,
    @DrawableRes iconId: Int,
    @StringRes titleId: Int,
    @ColorRes tintId: Int,
) = Unit
