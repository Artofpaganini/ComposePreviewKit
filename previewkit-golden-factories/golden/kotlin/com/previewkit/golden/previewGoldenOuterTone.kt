package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenOuterTone(variant: Int = 0): GoldenOuterTone = GoldenOuterTone.entries[variant % 8]

internal fun previewGoldenOuterToneList(count: Int = 2, variant: Int = 0): List<GoldenOuterTone> = List(count) { index -> previewGoldenOuterTone(variant = variant + index) }

internal class GoldenOuterTonePreviewProvider : PreviewParameterProvider<GoldenOuterTone> {
  override val values: Sequence<GoldenOuterTone> = sequenceOf(
        previewGoldenOuterTone(0),
        previewGoldenOuterTone(1),
        previewGoldenOuterTone(2),
      )
}
