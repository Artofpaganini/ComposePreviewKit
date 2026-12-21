package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenResultOk(variant: Int = 0): GoldenResult.Ok = GoldenResult.Ok(
  title = arrayOf("apple", "brave", "cloud")[variant % 3],
)

internal fun previewGoldenResultOkList(count: Int = 2, variant: Int = 0): List<GoldenResult.Ok> = List(count) { index -> previewGoldenResultOk(variant = variant + index) }

internal class GoldenResultOkPreviewProvider : PreviewParameterProvider<GoldenResult.Ok> {
  override val values: Sequence<GoldenResult.Ok> = sequenceOf(
        previewGoldenResultOk(0),
        previewGoldenResultOk(1),
        previewGoldenResultOk(2),
      )
}
