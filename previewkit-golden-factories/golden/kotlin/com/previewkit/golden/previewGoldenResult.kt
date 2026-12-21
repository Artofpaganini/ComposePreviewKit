package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenResult(variant: Int = 0): GoldenResult = when (variant % 2) {
  0 -> previewGoldenResultEmpty(variant = variant)
  else -> previewGoldenResultOk(variant = variant)
}

internal fun previewGoldenResultList(count: Int = 2, variant: Int = 0): List<GoldenResult> = List(count) { index -> previewGoldenResult(variant = variant + index) }

internal class GoldenResultPreviewProvider : PreviewParameterProvider<GoldenResult> {
  override val values: Sequence<GoldenResult> = sequenceOf(
        previewGoldenResult(0),
        previewGoldenResult(1),
        previewGoldenResult(2),
      )
}
