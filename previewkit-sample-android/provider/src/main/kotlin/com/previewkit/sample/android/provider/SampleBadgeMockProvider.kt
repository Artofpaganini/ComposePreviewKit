package com.previewkit.sample.android.provider

import com.previewkit.config.ProviderContext
import com.previewkit.config.TypeMockProvider
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock

private const val SAMPLE_BADGE_FQN = "com.previewkit.sample.android.SampleBadge"
private val SAMPLE_BADGE_CLASS = ClassName("com.previewkit.sample.android", "SampleBadge")

class SampleBadgeMockProvider : TypeMockProvider {

    override fun mockCall(typeFqn: String, context: ProviderContext): CodeBlock? =
        when (typeFqn) {
            SAMPLE_BADGE_FQN -> CodeBlock.of("%T(%L)", SAMPLE_BADGE_CLASS, context.variantExpr)
            else -> null
        }
}
