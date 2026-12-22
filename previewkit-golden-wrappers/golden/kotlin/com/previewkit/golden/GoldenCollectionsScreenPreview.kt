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
        GoldenTone.entries[0] to arrayOf("dream", "eagle", "flame")[variant % 3],
        GoldenTone.entries[1] to arrayOf("grace", "heart", "ivory")[variant % 3],
      ),
    )
  }
}
