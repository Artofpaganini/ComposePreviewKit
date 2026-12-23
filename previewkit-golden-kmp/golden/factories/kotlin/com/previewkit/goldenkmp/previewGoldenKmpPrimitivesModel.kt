package com.previewkit.goldenkmp

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenKmpPrimitivesModel(variant: Int = 0): GoldenKmpPrimitivesModel = GoldenKmpPrimitivesModel(
  flag = variant % 2 == 0,
  count = variant + 2,
  amount = (variant + 3).toLong(),
  ratio = (variant + 4).toDouble(),
  scale = (variant + 5).toFloat(),
  title = arrayOf("pearl", "quiet", "river")[variant % 3],
)

internal fun previewGoldenKmpPrimitivesModelList(count: Int = 2, variant: Int = 0): List<GoldenKmpPrimitivesModel> = List(count) { index -> previewGoldenKmpPrimitivesModel(variant = variant + index) }

internal class GoldenKmpPrimitivesModelPreviewProvider : PreviewParameterProvider<GoldenKmpPrimitivesModel> {
  override val values: Sequence<GoldenKmpPrimitivesModel> = sequenceOf(
        previewGoldenKmpPrimitivesModel(0),
        previewGoldenKmpPrimitivesModel(1),
        previewGoldenKmpPrimitivesModel(2),
      )
}
