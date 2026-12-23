package com.previewkit.goldenkmp

import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import com.previewkit.annotation.WithPreview

@WithPreview
@GoldenKmpPhoneSurface
@Composable
internal fun GoldenKmpResScreen(
    @DrawableRes iconId: Int,
    @DimenRes paddingId: Int,
) = Unit

@WithPreview
@GoldenKmpPhoneSurface
@Composable
internal fun GoldenKmpResModelScreen(resIds: GoldenKmpResModel) = Unit
