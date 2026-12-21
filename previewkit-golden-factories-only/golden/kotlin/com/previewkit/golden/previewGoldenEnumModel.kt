package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenEnumModel(variant: Int = 0): GoldenEnumModel = GoldenEnumModel(
  tone = previewGoldenTone(variant = variant),
)

internal fun previewGoldenEnumModelList(count: Int = 2, variant: Int = 0): List<GoldenEnumModel> = List(count) { index -> previewGoldenEnumModel(variant = variant + index) }

internal class GoldenEnumModelPreviewProvider : PreviewParameterProvider<GoldenEnumModel> {
  override val values: Sequence<GoldenEnumModel> = sequenceOf(
        previewGoldenEnumModel(0),
        previewGoldenEnumModel(1),
        previewGoldenEnumModel(2),
      )
}
