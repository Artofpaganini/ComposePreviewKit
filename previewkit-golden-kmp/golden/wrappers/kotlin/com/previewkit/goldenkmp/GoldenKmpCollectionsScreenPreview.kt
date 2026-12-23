package com.previewkit.goldenkmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter

@GoldenKmpPhoneSurface
@Composable
private fun GoldenKmpCollectionsScreenGoldenKmpPhoneSurfacePreview() {
  val variant = 0
  GoldenKmpBox {
    GoldenKmpCollectionsScreen(
      model = previewGoldenKmpCollectionsModel(variant = variant),
    )
  }
}

@Preview(showBackground = true)
@Composable
private fun GoldenKmpCollectionsScreenAllVariantsPreview(@PreviewParameter(GoldenKmpCollectionsModelPreviewProvider::class) model: GoldenKmpCollectionsModel) {
  val variant = 0
  GoldenKmpBox {
    GoldenKmpCollectionsScreen(
      model = model,
    )
  }
}
