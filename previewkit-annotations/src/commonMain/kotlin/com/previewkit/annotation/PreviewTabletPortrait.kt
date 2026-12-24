package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.TABLET_PORTRAIT)
@Preview(name = "Tablet-Portrait", device = TABLET_PORTRAIT_DEVICE, showBackground = true)
public annotation class PreviewTabletPortrait
