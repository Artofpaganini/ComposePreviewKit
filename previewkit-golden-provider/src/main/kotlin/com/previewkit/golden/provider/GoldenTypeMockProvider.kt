package com.previewkit.golden.provider

import com.previewkit.config.ProviderContext
import com.previewkit.config.TypeMockProvider
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

private const val GOLDEN_URI_LIKE_FQN = "com.previewkit.golden.GoldenUriLike"
private const val GOLDEN_URI_MOCK_LITERAL = "golden://mock"
private val GOLDEN_URI_LIKE_CLASS = ClassName("com.previewkit.golden", "GoldenUriLike")

class GoldenTypeMockProvider : TypeMockProvider {

    override fun mockCall(typeFqn: String, context: ProviderContext): CodeBlock? =
        when (typeFqn) {
            GOLDEN_URI_LIKE_FQN -> CodeBlock.of("%T(%S)", GOLDEN_URI_LIKE_CLASS, GOLDEN_URI_MOCK_LITERAL)
            else -> null
        }
}
