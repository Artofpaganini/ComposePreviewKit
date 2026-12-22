package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenExtensionMapModel(variant: Int = 0): GoldenExtensionMapModel = GoldenExtensionMapModel(
  mockTones = mapOf(
    GoldenMockTone.entries.last() to arrayOf("dream", "eagle", "flame")[variant % 3],
    GoldenMockTone.entries.last() to arrayOf("jewel", "karma", "lemon")[variant % 3],
  ),
  providedTones = mapOf(
    previewGoldenProvidedTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
    previewGoldenProvidedTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
  ),
  factoryTones = mapOf(
    goldenFactoryTone() to arrayOf("jewel", "karma", "lemon")[variant % 3],
    goldenFactoryTone() to arrayOf("pearl", "quiet", "river")[variant % 3],
  ),
)

internal fun previewGoldenExtensionMapModelList(count: Int = 2, variant: Int = 0): List<GoldenExtensionMapModel> = List(count) { index -> previewGoldenExtensionMapModel(variant = variant + index) }

internal class GoldenExtensionMapModelPreviewProvider : PreviewParameterProvider<GoldenExtensionMapModel> {
  override val values: Sequence<GoldenExtensionMapModel> = sequenceOf(
        previewGoldenExtensionMapModel(0),
        previewGoldenExtensionMapModel(1),
        previewGoldenExtensionMapModel(2),
      )
}
