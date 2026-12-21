package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenCollectionsScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenCollectionsScreen(
      titles = listOf(
        arrayOf("apple", "brave", "cloud")[variant % 3],
        arrayOf("dream", "eagle", "flame")[variant % 3],
      ),
      tones = mapOf(
        previewGoldenTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
        previewGoldenTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
      ),
    )
  }
}
