package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenMapModel(variant: Int = 0): GoldenMapModel = GoldenMapModel(
  resultsByTone = mapOf(
    GoldenTone.entries[0] to previewGoldenResult(variant = variant),
    GoldenTone.entries[1] to previewGoldenResult(variant = (variant + 1)),
  ),
  countsByTitle = mapOf(
    arrayOf("dream", "eagle", "flame")[variant % 3] to variant + 3,
    arrayOf("jewel", "karma", "lemon")[variant % 3] to variant + 5,
  ),
)

internal fun previewGoldenMapModelList(count: Int = 2, variant: Int = 0): List<GoldenMapModel> = List(count) { index -> previewGoldenMapModel(variant = variant + index) }

internal class GoldenMapModelPreviewProvider : PreviewParameterProvider<GoldenMapModel> {
  override val values: Sequence<GoldenMapModel> = sequenceOf(
        previewGoldenMapModel(0),
        previewGoldenMapModel(1),
        previewGoldenMapModel(2),
      )
}
