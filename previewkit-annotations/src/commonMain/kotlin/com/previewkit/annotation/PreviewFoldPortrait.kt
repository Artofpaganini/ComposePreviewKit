package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.FOLD_PORTRAIT)
@Preview(name = "Fold-Portrait", device = FOLD_PORTRAIT_DEVICE, showBackground = true)
public annotation class PreviewFoldPortrait
