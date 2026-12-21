package com.previewkit.golden

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@GoldenPhoneSurface
@Composable
private fun GoldenGraphicScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenGraphicScreen(
      painter = ColorPainter(Color.Magenta),
      icon = ImageVector.Builder(
        name = "PreviewKitIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
      ).apply {
        path(
          fill = SolidColor(Color.Black),
        ) {
          moveTo(12f, 4f)
          lineTo(20f, 20f)
          lineTo(4f, 20f)
          close()
        }
      }.build(),
    )
  }
}
