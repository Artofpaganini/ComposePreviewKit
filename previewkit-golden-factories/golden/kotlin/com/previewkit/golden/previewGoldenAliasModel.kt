package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenAliasModel(variant: Int = 0): GoldenAliasModel = GoldenAliasModel(
  title = arrayOf("apple", "brave", "cloud")[variant % 3],
  tones = mapOf(
    previewGoldenTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
    previewGoldenTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
  ),
)

internal fun previewGoldenAliasModelList(count: Int = 2, variant: Int = 0): List<GoldenAliasModel> = List(count) { index -> previewGoldenAliasModel(variant = variant + index) }

internal class GoldenAliasModelPreviewProvider : PreviewParameterProvider<GoldenAliasModel> {
  override val values: Sequence<GoldenAliasModel> = sequenceOf(
        previewGoldenAliasModel(0),
        previewGoldenAliasModel(1),
        previewGoldenAliasModel(2),
      )
}
