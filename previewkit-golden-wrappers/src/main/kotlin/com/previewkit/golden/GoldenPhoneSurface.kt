package com.previewkit.golden

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "com.previewkit.golden.GoldenBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class GoldenPhoneSurface
