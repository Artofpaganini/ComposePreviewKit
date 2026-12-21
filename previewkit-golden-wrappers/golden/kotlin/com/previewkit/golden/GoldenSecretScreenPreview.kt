package com.previewkit.golden

import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenSecretScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenSecretScreen(
      // PreviewKit: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE
      model = TODO("PreviewKit: собери это руками: inline build for com.previewkit.golden.GoldenSecretModel requires public primary constructor, actual: PRIVATE"),
      // PreviewKit: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE
      secretValue = TODO("PreviewKit: собери это руками: value class com.previewkit.golden.GoldenSecretValue constructor is PRIVATE"),
    )
  }
}
