package com.previewkit.goldenkmp

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenKmpTone(variant: Int = 0): GoldenKmpTone = GoldenKmpTone.entries[variant % 2]

internal fun previewGoldenKmpToneList(count: Int = 2, variant: Int = 0): List<GoldenKmpTone> = List(count) { index -> previewGoldenKmpTone(variant = variant + index) }

internal class GoldenKmpTonePreviewProvider : PreviewParameterProvider<GoldenKmpTone> {
  override val values: Sequence<GoldenKmpTone> = sequenceOf(
        previewGoldenKmpTone(0),
        previewGoldenKmpTone(1),
        previewGoldenKmpTone(2),
      )
}
