package com.previewkit.goldenkmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter

@GoldenKmpPhoneSurface
@Composable
private fun GoldenKmpPrimitivesScreenGoldenKmpPhoneSurfacePreview() {
  val variant = 0
  GoldenKmpBox {
    GoldenKmpPrimitivesScreen(
      model = previewGoldenKmpPrimitivesModel(variant = variant),
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun GoldenKmpPrimitivesScreenAllVariantsPreview(@PreviewParameter(GoldenKmpPrimitivesModelPreviewProvider::class) model: GoldenKmpPrimitivesModel) {
  val variant = 0
  GoldenKmpBox {
    GoldenKmpPrimitivesScreen(
      model = model,
    )
  }
}
