package com.previewkit.golden

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenFactoryTone(variant: Int = 0): GoldenFactoryTone = GoldenFactoryTone.entries[variant % 2]

internal fun previewGoldenFactoryToneList(count: Int = 2, variant: Int = 0): List<GoldenFactoryTone> = List(count) { index -> previewGoldenFactoryTone(variant = variant + index) }

internal class GoldenFactoryTonePreviewProvider : PreviewParameterProvider<GoldenFactoryTone> {
  override val values: Sequence<GoldenFactoryTone> = sequenceOf(
        previewGoldenFactoryTone(0),
        previewGoldenFactoryTone(1),
        previewGoldenFactoryTone(2),
      )
}
