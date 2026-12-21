package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenCollectionsModel(variant: Int = 0): GoldenCollectionsModel = GoldenCollectionsModel(
  titles = listOf(
    arrayOf("apple", "brave", "cloud")[variant % 3],
    arrayOf("dream", "eagle", "flame")[variant % 3],
  ),
  tones = mapOf(
    previewGoldenTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
    previewGoldenTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
  ),
)

internal fun previewGoldenCollectionsModelList(count: Int = 2, variant: Int = 0): List<GoldenCollectionsModel> = List(count) { index -> previewGoldenCollectionsModel(variant = variant + index) }

internal class GoldenCollectionsModelPreviewProvider : PreviewParameterProvider<GoldenCollectionsModel> {
  override val values: Sequence<GoldenCollectionsModel> = sequenceOf(
        previewGoldenCollectionsModel(0),
        previewGoldenCollectionsModel(1),
        previewGoldenCollectionsModel(2),
      )
}
