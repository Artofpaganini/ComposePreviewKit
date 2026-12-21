package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@GoldenPhoneSurface
@Composable
private fun GoldenComposeScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenComposeScreen(
      tint = Color.Magenta,
      size = 16.dp,
      fontSize = 16.sp,
      shape = RectangleShape,
      brush = SolidColor(Color.Magenta),
    )
  }
}
