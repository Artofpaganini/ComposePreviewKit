package com.previewkit.golden

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable

@Composable
internal fun GoldenBox(content: @Composable () -> Unit) {
    Box {
        content()
    }
}
