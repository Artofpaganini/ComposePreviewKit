package com.previewkit.golden.provider

import com.previewkit.config.PreviewArgProvider
import com.previewkit.config.ProviderContext
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

private const val GOLDEN_EXTERNAL_FQN = "com.previewkit.golden.GoldenExternal"
private val GOLDEN_EXTERNAL_CLASS = ClassName("com.previewkit.golden", "GoldenExternal")

class GoldenArgProvider : PreviewArgProvider {

    override fun provide(typeFqn: String, context: ProviderContext): CodeBlock? =
        when (typeFqn) {
            GOLDEN_EXTERNAL_FQN -> CodeBlock.of("%T.mock()", GOLDEN_EXTERNAL_CLASS)
            else -> null
        }
}
