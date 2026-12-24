package com.previewkit.golden

import androidx.compose.runtime.Composable
import com.previewkit.annotation.PreviewType
import com.previewkit.annotation.WithPreview

@WithPreview(type = [PreviewType.COMPACT_PORTRAIT])
@Composable
internal fun GoldenTypeScreen() = Unit

@WithPreview(type = [PreviewType.TABLET_LANDSCAPE, PreviewType.FOLD_LANDSCAPE])
@Composable
internal fun GoldenTwoTypesScreen() = Unit

@WithPreview(type = [PreviewType.COMPACT_LANDSCAPE])
@Composable
internal fun GoldenModelTypeScreen(
    enums: GoldenEnumModel,
) = Unit
