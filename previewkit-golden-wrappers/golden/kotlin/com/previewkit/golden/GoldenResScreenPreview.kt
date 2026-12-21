package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenResScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenResScreen(
      iconId = variant + 1,
      labelId = variant + 2,
      tintId = variant + 3,
      paddingId = variant + 4,
    )
  }
}
