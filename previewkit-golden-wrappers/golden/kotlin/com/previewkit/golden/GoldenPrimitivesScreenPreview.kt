package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter

@GoldenPhoneSurface
@Composable
private fun GoldenPrimitivesScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenPrimitivesScreen(
      model = previewGoldenPrimitivesModel(variant = variant),
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun GoldenPrimitivesScreenAllVariantsPreview(@PreviewParameter(GoldenPrimitivesModelPreviewProvider::class) model: GoldenPrimitivesModel) {
  val variant = 0
  GoldenPrimitivesScreen(
    model = model,
  )
}
