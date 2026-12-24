package com.previewkit.golden

import androidx.compose.runtime.Composable
import com.previewkit.`annotation`.PreviewFoldLandscape
import com.previewkit.`annotation`.PreviewTabletLandscape

@PreviewTabletLandscape
@Composable
private fun GoldenTwoTypesScreenTabletLandscapePreview() {
  val variant = 0
  GoldenTwoTypesScreen(
  )
}

@PreviewFoldLandscape
@Composable
private fun GoldenTwoTypesScreenFoldLandscapePreview() {
  val variant = 0
  GoldenTwoTypesScreen(
  )
}
