package com.previewkit.sample.android

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "com.previewkit.sample.android.SampleAndroidBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class SampleAndroidPhoneSurface
