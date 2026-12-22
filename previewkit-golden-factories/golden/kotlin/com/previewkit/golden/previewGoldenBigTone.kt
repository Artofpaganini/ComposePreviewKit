package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenBigTone(variant: Int = 0): GoldenBigTone = GoldenBigTone.entries[variant % 48]

internal fun previewGoldenBigToneList(count: Int = 2, variant: Int = 0): List<GoldenBigTone> = List(count) { index -> previewGoldenBigTone(variant = variant + index) }

internal class GoldenBigTonePreviewProvider : PreviewParameterProvider<GoldenBigTone> {
  override val values: Sequence<GoldenBigTone> = sequenceOf(
        previewGoldenBigTone(0),
        previewGoldenBigTone(1),
        previewGoldenBigTone(2),
      )
}
