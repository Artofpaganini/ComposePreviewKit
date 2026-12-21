package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenId(variant: Int = 0): GoldenId = GoldenId(variant + 1)

internal fun previewGoldenIdList(count: Int = 2, variant: Int = 0): List<GoldenId> = List(count) { index -> previewGoldenId(variant = variant + index) }

internal class GoldenIdPreviewProvider : PreviewParameterProvider<GoldenId> {
  override val values: Sequence<GoldenId> = sequenceOf(
        previewGoldenId(0),
        previewGoldenId(1),
        previewGoldenId(2),
      )
}
