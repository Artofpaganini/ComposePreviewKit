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
      // PreviewKit: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory("<fqn>", "<functionFqn>") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)
      paddingId = TODO("PreviewKit: собери это руками: Int with resource annotation 'androidx.annotation.DimenRes' is unsupported (supported: @DrawableRes, @StringRes, @ColorRes). Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"),
    )
  }
}
