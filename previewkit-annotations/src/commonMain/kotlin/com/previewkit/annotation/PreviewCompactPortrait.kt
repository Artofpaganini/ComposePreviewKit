package com.previewkit.annotation

import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@PreviewDevice(PreviewType.COMPACT_PORTRAIT)
@Preview(name = "Compact-Portrait", device = COMPACT_PORTRAIT_DEVICE, showBackground = true)
public annotation class PreviewCompactPortrait
