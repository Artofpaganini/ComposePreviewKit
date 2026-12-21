package com.previewkit.golden

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenStateModel(variant: Int = 0): GoldenStateModel = GoldenStateModel(
  title = mutableStateOf(arrayOf("apple", "brave", "cloud")[variant % 3]),
  tones = mutableStateListOf(
    previewGoldenTone(variant = variant),
    previewGoldenTone(variant = (variant + 1)),
  ),
)

internal fun previewGoldenStateModelList(count: Int = 2, variant: Int = 0): List<GoldenStateModel> = List(count) { index -> previewGoldenStateModel(variant = variant + index) }

internal class GoldenStateModelPreviewProvider : PreviewParameterProvider<GoldenStateModel> {
  override val values: Sequence<GoldenStateModel> = sequenceOf(
        previewGoldenStateModel(0),
        previewGoldenStateModel(1),
        previewGoldenStateModel(2),
      )
}
