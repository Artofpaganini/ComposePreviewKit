package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenResModel(variant: Int = 0): GoldenResModel = GoldenResModel(
  iconId = variant + 1,
  labelId = variant + 2,
  tintId = variant + 3,
  paddingId = variant + 4,
)

internal fun previewGoldenResModelList(count: Int = 2, variant: Int = 0): List<GoldenResModel> = List(count) { index -> previewGoldenResModel(variant = variant + index) }

internal class GoldenResModelPreviewProvider : PreviewParameterProvider<GoldenResModel> {
  override val values: Sequence<GoldenResModel> = sequenceOf(
        previewGoldenResModel(0),
        previewGoldenResModel(1),
        previewGoldenResModel(2),
      )
}
