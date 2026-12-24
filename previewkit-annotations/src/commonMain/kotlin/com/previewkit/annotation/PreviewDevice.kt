package com.previewkit.annotation

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS)
public annotation class PreviewDevice(
    val value: PreviewType,
)
