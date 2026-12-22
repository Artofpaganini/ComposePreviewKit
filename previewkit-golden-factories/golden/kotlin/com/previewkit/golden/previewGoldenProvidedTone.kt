package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenProvidedTone(variant: Int = 0): GoldenProvidedTone = GoldenProvidedTone.entries[variant % 2]

internal fun previewGoldenProvidedToneList(count: Int = 2, variant: Int = 0): List<GoldenProvidedTone> = List(count) { index -> previewGoldenProvidedTone(variant = variant + index) }

internal class GoldenProvidedTonePreviewProvider : PreviewParameterProvider<GoldenProvidedTone> {
  override val values: Sequence<GoldenProvidedTone> = sequenceOf(
        previewGoldenProvidedTone(0),
        previewGoldenProvidedTone(1),
        previewGoldenProvidedTone(2),
      )
}
