package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.COMPACT_LANDSCAPE)
@Preview(name = "Compact-Landscape", device = COMPACT_LANDSCAPE_DEVICE, showBackground = true)
public annotation class PreviewCompactLandscape
