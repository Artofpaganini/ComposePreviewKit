package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.TABLET_LANDSCAPE)
@Preview(name = "Tablet-Landscape", device = TABLET_LANDSCAPE_DEVICE, showBackground = true)
public annotation class PreviewTabletLandscape
