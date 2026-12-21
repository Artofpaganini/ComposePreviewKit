package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@GoldenPhoneSurface
@Composable
private fun GoldenStateScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenStateScreen(
      title = remember {
        mutableStateOf(arrayOf("apple", "brave", "cloud")[variant % 3])
      },
      tones = remember {
        mutableStateListOf(
          previewGoldenTone(variant = variant),
          previewGoldenTone(variant = (variant + 1)),
        )
      },
    )
  }
}
