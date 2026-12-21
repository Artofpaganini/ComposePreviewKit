package com.previewkit.golden

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenComposeModel(variant: Int = 0): GoldenComposeModel = GoldenComposeModel(
  tint = Color.Magenta,
  size = 16.dp,
  fontSize = 16.sp,
  shape = RectangleShape,
  brush = SolidColor(Color.Magenta),
)

internal fun previewGoldenComposeModelList(count: Int = 2, variant: Int = 0): List<GoldenComposeModel> = List(count) { index -> previewGoldenComposeModel(variant = variant + index) }

internal class GoldenComposeModelPreviewProvider : PreviewParameterProvider<GoldenComposeModel> {
  override val values: Sequence<GoldenComposeModel> = sequenceOf(
        previewGoldenComposeModel(0),
        previewGoldenComposeModel(1),
        previewGoldenComposeModel(2),
      )
}
