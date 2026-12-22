package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenMockTone(variant: Int = 0): GoldenMockTone = GoldenMockTone.entries[variant % 2]

internal fun previewGoldenMockToneList(count: Int = 2, variant: Int = 0): List<GoldenMockTone> = List(count) { index -> previewGoldenMockTone(variant = variant + index) }

internal class GoldenMockTonePreviewProvider : PreviewParameterProvider<GoldenMockTone> {
  override val values: Sequence<GoldenMockTone> = sequenceOf(
        previewGoldenMockTone(0),
        previewGoldenMockTone(1),
        previewGoldenMockTone(2),
      )
}
