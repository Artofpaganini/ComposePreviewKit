package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.previewkit.`annotation`.PreviewCompactLandscape

@PreviewCompactLandscape
@Composable
private fun GoldenModelTypeScreenCompactLandscapePreview() {
  val variant = 0
  GoldenModelTypeScreen(
    enums = previewGoldenEnumModel(variant = variant),
  )
}

@Preview(showBackground = true)
@Composable
private fun GoldenModelTypeScreenAllVariantsPreview(@PreviewParameter(GoldenEnumModelPreviewProvider::class) enums: GoldenEnumModel) {
  val variant = 0
  GoldenModelTypeScreen(
    enums = enums,
  )
}
