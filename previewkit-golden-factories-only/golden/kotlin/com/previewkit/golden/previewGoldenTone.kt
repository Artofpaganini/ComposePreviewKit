package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenTone(variant: Int = 0): GoldenTone = GoldenTone.entries[variant % 2]

internal fun previewGoldenToneList(count: Int = 2, variant: Int = 0): List<GoldenTone> = List(count) { index -> previewGoldenTone(variant = variant + index) }

internal class GoldenTonePreviewProvider : PreviewParameterProvider<GoldenTone> {
  override val values: Sequence<GoldenTone> = sequenceOf(
        previewGoldenTone(0),
        previewGoldenTone(1),
        previewGoldenTone(2),
      )
}
