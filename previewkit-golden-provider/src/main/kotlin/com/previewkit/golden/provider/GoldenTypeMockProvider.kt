package com.previewkit.golden.provider

import com.previewkit.config.ProviderContext
import com.previewkit.config.TypeMockProvider
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

private const val GOLDEN_URI_LIKE_FQN = "com.previewkit.golden.GoldenUriLike"
private const val GOLDEN_URI_MOCK_LITERAL = "golden://mock"
private const val GOLDEN_MOCK_TONE_FQN = "com.previewkit.golden.GoldenMockTone"
private val GOLDEN_URI_LIKE_CLASS = ClassName("com.previewkit.golden", "GoldenUriLike")
private val GOLDEN_MOCK_TONE_CLASS = ClassName("com.previewkit.golden", "GoldenMockTone")

class GoldenTypeMockProvider : TypeMockProvider {

    override fun mockCall(typeFqn: String, context: ProviderContext): CodeBlock? =
        when (typeFqn) {
            GOLDEN_URI_LIKE_FQN -> CodeBlock.of("%T(%S)", GOLDEN_URI_LIKE_CLASS, GOLDEN_URI_MOCK_LITERAL)
            GOLDEN_MOCK_TONE_FQN -> CodeBlock.of("%T.entries.last()", GOLDEN_MOCK_TONE_CLASS)
            else -> null
        }
}
