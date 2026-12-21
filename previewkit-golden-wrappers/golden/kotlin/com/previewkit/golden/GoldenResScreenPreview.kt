package com.previewkit.golden

import android.R
import androidx.compose.runtime.Composable

@GoldenPhoneSurface
@Composable
private fun GoldenResScreenGoldenPhoneSurfacePreview() {
  val variant = 0
  GoldenBox {
    GoldenResScreen(
      iconId = R.drawable.ic_delete,
      labelId = R.string.ok,
      tintId = R.color.holo_blue_bright,
      // PreviewKit: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes)
      paddingId = TODO("PreviewKit: собери это руками: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes)"),
    )
  }
}
