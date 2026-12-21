package com.previewkit.sample.android

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable

@Composable
internal fun SampleAndroidBox(content: @Composable () -> Unit) {
    Box {
        content()
    }
}
