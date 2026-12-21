package com.previewkit.sample

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "com.previewkit.sample.SampleBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
annotation class PreviewSamplePhoneSurface
