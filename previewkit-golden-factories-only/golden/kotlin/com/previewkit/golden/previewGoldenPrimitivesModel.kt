package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenPrimitivesModel(variant: Int = 0): GoldenPrimitivesModel = GoldenPrimitivesModel(
  flag = variant % 2 == 0,
  count = variant + 2,
  amount = (variant + 3).toLong(),
  ratio = (variant + 4).toDouble(),
  scale = (variant + 5).toFloat(),
  title = arrayOf("pearl", "quiet", "river")[variant % 3],
)

internal fun previewGoldenPrimitivesModelList(count: Int = 2, variant: Int = 0): List<GoldenPrimitivesModel> = List(count) { index -> previewGoldenPrimitivesModel(variant = variant + index) }

internal class GoldenPrimitivesModelPreviewProvider : PreviewParameterProvider<GoldenPrimitivesModel> {
  override val values: Sequence<GoldenPrimitivesModel> = sequenceOf(
        previewGoldenPrimitivesModel(0),
        previewGoldenPrimitivesModel(1),
        previewGoldenPrimitivesModel(2),
      )
}
