package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenInnerTone(variant: Int = 0): GoldenInnerTone = GoldenInnerTone.entries[variant % 8]

internal fun previewGoldenInnerToneList(count: Int = 2, variant: Int = 0): List<GoldenInnerTone> = List(count) { index -> previewGoldenInnerTone(variant = variant + index) }

internal class GoldenInnerTonePreviewProvider : PreviewParameterProvider<GoldenInnerTone> {
  override val values: Sequence<GoldenInnerTone> = sequenceOf(
        previewGoldenInnerTone(0),
        previewGoldenInnerTone(1),
        previewGoldenInnerTone(2),
      )
}
