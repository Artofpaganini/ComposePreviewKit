package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenResultEmpty(variant: Int = 0): GoldenResult.Empty = GoldenResult.Empty

internal fun previewGoldenResultEmptyList(count: Int = 2, variant: Int = 0): List<GoldenResult.Empty> = List(count) { index -> previewGoldenResultEmpty(variant = variant + index) }

internal class GoldenResultEmptyPreviewProvider : PreviewParameterProvider<GoldenResult.Empty> {
  override val values: Sequence<GoldenResult.Empty> = sequenceOf(
        previewGoldenResultEmpty(0),
        previewGoldenResultEmpty(1),
        previewGoldenResultEmpty(2),
      )
}
