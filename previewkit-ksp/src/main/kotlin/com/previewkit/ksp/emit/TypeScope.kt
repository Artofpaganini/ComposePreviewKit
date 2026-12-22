package com.previewkit.ksp.emit

import com.previewkit.ksp.context.KspProviderContext
import com.previewkit.ksp.resolve.TypeOverrideSource
import com.squareup.kotlinpoet.MemberName

internal data class TypeScope(
    val processedModels: Map<String, MemberName>,
    val typeOverrideSource: TypeOverrideSource,
    val context: KspProviderContext,
    val inComposableContext: Boolean,
    val paramIndex: Int,
    val variantOffset: Int,
    val depth: Int,
    val visited: Set<String>,
    val coverageProduct: Int,
) {
    companion object {
        internal fun root(
            processedModels: Map<String, MemberName>,
            typeOverrideSource: TypeOverrideSource,
            context: KspProviderContext,
            inComposableContext: Boolean,
            paramIndex: Int,
        ): TypeScope = TypeScope(
            processedModels = processedModels,
            typeOverrideSource = typeOverrideSource,
            context = context,
            inComposableContext = inComposableContext,
            paramIndex = paramIndex,
            variantOffset = 0,
            depth = 0,
            visited = emptySet(),
            coverageProduct = 1,
        )
    }
}
