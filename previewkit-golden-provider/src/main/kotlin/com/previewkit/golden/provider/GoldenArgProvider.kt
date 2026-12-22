package com.previewkit.golden.provider

import com.previewkit.config.ProviderContext
import com.previewkit.config.PreviewArgProvider
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

private const val GOLDEN_EXTERNAL_FQN = "com.previewkit.golden.GoldenExternal"
private const val GOLDEN_PROVIDED_TONE_FQN = "com.previewkit.golden.GoldenProvidedTone"
private const val GOLDEN_PROVIDED_TONE_ENTRY = "BRIGHT"
private val GOLDEN_EXTERNAL_CLASS = ClassName("com.previewkit.golden", "GoldenExternal")
private val GOLDEN_PROVIDED_TONE_CLASS = ClassName("com.previewkit.golden", "GoldenProvidedTone")

class GoldenArgProvider : PreviewArgProvider {

    override fun provide(typeFqn: String, context: ProviderContext): CodeBlock? =
        when (typeFqn) {
            GOLDEN_EXTERNAL_FQN -> CodeBlock.of("%T.mock()", GOLDEN_EXTERNAL_CLASS)
            GOLDEN_PROVIDED_TONE_FQN -> CodeBlock.of("%T.%L", GOLDEN_PROVIDED_TONE_CLASS, GOLDEN_PROVIDED_TONE_ENTRY)
            else -> null
        }
}
