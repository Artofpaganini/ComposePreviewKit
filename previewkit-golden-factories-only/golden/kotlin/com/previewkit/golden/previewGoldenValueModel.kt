package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenValueModel(variant: Int = 0): GoldenValueModel = GoldenValueModel(
  id = previewGoldenId(variant = variant),
)

internal fun previewGoldenValueModelList(count: Int = 2, variant: Int = 0): List<GoldenValueModel> = List(count) { index -> previewGoldenValueModel(variant = variant + index) }

internal class GoldenValueModelPreviewProvider : PreviewParameterProvider<GoldenValueModel> {
  override val values: Sequence<GoldenValueModel> = sequenceOf(
        previewGoldenValueModel(0),
        previewGoldenValueModel(1),
        previewGoldenValueModel(2),
      )
}
