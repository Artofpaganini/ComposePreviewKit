package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenMapScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenMapScreen(
      resultsByTone = mapOf(
        GoldenTone.entries[0] to previewGoldenResult(variant = variant),
        GoldenTone.entries[1] to previewGoldenResult(variant = (variant + 1)),
      ),
      countsByTitle = mapOf(
        arrayOf("dream", "eagle", "flame")[variant % 3] to variant + 3,
        arrayOf("jewel", "karma", "lemon")[variant % 3] to variant + 5,
      ),
    )
  }
}
