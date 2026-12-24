package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.FOLD_LANDSCAPE)
@Preview(name = "Fold-Landscape", device = FOLD_LANDSCAPE_DEVICE, showBackground = true)
public annotation class PreviewFoldLandscape
