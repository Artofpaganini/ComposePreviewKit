package com.previewkit.goldenkmp

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenKmpCollectionsModel(variant: Int = 0): GoldenKmpCollectionsModel = GoldenKmpCollectionsModel(
  titles = listOf(
    arrayOf("apple", "brave", "cloud")[variant % 3],
    arrayOf("dream", "eagle", "flame")[variant % 3],
  ),
  tones = mapOf(
    GoldenKmpTone.entries[0] to arrayOf("dream", "eagle", "flame")[variant % 3],
    GoldenKmpTone.entries[1] to arrayOf("grace", "heart", "ivory")[variant % 3],
  ),
)

internal fun previewGoldenKmpCollectionsModelList(count: Int = 2, variant: Int = 0): List<GoldenKmpCollectionsModel> = List(count) { index -> previewGoldenKmpCollectionsModel(variant = variant + index) }

internal class GoldenKmpCollectionsModelPreviewProvider : PreviewParameterProvider<GoldenKmpCollectionsModel> {
  override val values: Sequence<GoldenKmpCollectionsModel> = sequenceOf(
        previewGoldenKmpCollectionsModel(0),
        previewGoldenKmpCollectionsModel(1),
        previewGoldenKmpCollectionsModel(2),
      )
}
