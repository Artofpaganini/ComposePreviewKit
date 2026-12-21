package com.previewkit.golden

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenGraphicModel(variant: Int = 0): GoldenGraphicModel = GoldenGraphicModel(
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

internal fun previewGoldenGraphicModelList(count: Int = 2, variant: Int = 0): List<GoldenGraphicModel> = List(count) { index -> previewGoldenGraphicModel(variant = variant + index) }

internal class GoldenGraphicModelPreviewProvider : PreviewParameterProvider<GoldenGraphicModel> {
  override val values: Sequence<GoldenGraphicModel> = sequenceOf(
        previewGoldenGraphicModel(0),
        previewGoldenGraphicModel(1),
        previewGoldenGraphicModel(2),
      )
}
