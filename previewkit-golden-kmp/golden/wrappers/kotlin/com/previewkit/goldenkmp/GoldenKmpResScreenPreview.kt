package com.previewkit.goldenkmp

import android.R
import androidx.compose.runtime.Composable

@GoldenKmpPhoneSurface
@Composable
private fun GoldenKmpResScreenGoldenKmpPhoneSurfacePreview() {
  val variant = 0
  GoldenKmpBox {
    GoldenKmpResScreen(
      iconId = R.drawable.ic_delete,
      // PreviewKit: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes)
      paddingId = TODO("PreviewKit: собери это руками: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes)"),
    )
  }
}
