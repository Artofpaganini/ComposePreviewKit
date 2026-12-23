package com.previewkit.goldenkmp

import androidx.compose.ui.tooling.preview.Preview
import com.previewkit.annotation.PreviewKitAnnotations
import com.previewkit.annotation.PreviewSurface

@PreviewSurface(id = "phone", boxFqn = "com.previewkit.goldenkmp.GoldenKmpBox")
@Preview(showBackground = true)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FUNCTION)
internal annotation class GoldenKmpPhoneSurface

@PreviewKitAnnotations(GoldenKmpPhoneSurface::class)
internal object GoldenKmpPreviewRegistry
