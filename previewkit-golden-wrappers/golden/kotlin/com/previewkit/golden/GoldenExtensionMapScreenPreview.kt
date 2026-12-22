package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenExtensionMapScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenExtensionMapScreen(
      mockTones = mapOf(
        GoldenMockTone.entries.last() to arrayOf("dream", "eagle", "flame")[variant % 3],
        GoldenMockTone.entries.last() to arrayOf("jewel", "karma", "lemon")[variant % 3],
      ),
      providedTones = mapOf(
        previewGoldenProvidedTone(variant = variant) to arrayOf("grace", "heart", "ivory")[variant % 3],
        previewGoldenProvidedTone(variant = (variant + 2)) to arrayOf("magic", "noble", "ocean")[variant % 3],
      ),
      factoryTones = mapOf(
        goldenFactoryTone() to arrayOf("jewel", "karma", "lemon")[variant % 3],
        goldenFactoryTone() to arrayOf("pearl", "quiet", "river")[variant % 3],
      ),
    )
  }
}
