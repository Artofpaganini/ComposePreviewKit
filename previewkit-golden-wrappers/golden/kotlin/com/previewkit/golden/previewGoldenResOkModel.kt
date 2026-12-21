package com.previewkit.golden

import android.R
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import kotlin.Int
import kotlin.collections.List
import kotlin.sequences.Sequence

internal fun previewGoldenResOkModel(variant: Int = 0): GoldenResOkModel = GoldenResOkModel(
  iconId = R.drawable.ic_delete,
  labelId = R.string.ok,
  tintId = R.color.holo_blue_bright,
)

internal fun previewGoldenResOkModelList(count: Int = 2, variant: Int = 0): List<GoldenResOkModel> = List(count) { index -> previewGoldenResOkModel(variant = variant + index) }

internal class GoldenResOkModelPreviewProvider : PreviewParameterProvider<GoldenResOkModel> {
  override val values: Sequence<GoldenResOkModel> = sequenceOf(
        previewGoldenResOkModel(0),
        previewGoldenResOkModel(1),
        previewGoldenResOkModel(2),
      )
}
