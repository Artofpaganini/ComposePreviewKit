package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenExternalModel(variant: Int = 0): GoldenExternalModel = GoldenExternalModel(
  link = GoldenUriLike("golden://mock"),
  `external` = GoldenExternal.mock(),
)

internal fun previewGoldenExternalModelList(count: Int = 2, variant: Int = 0): List<GoldenExternalModel> = List(count) { index -> previewGoldenExternalModel(variant = variant + index) }

internal class GoldenExternalModelPreviewProvider : PreviewParameterProvider<GoldenExternalModel> {
  override val values: Sequence<GoldenExternalModel> = sequenceOf(
        previewGoldenExternalModel(0),
        previewGoldenExternalModel(1),
        previewGoldenExternalModel(2),
      )
}
