package com.previewkit.ksp.resolve

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSTypeParameter
import com.squareup.kotlinpoet.ClassName

internal fun KSType.withoutAlias(): KSType {
    val alias = declaration as? KSTypeAlias ?: return this
    val inner = alias.type.resolve()
    val substituted = substituteAliasArguments(alias, inner, arguments)
    val restored = if (isMarkedNullable) substituted.makeNullable() else substituted
    return restored.withoutAlias()
}

private fun substituteAliasArguments(
    alias: KSTypeAlias,
    inner: KSType,
    callArguments: List<KSTypeArgument>,
): KSType {
    val parameters = alias.typeParameters
    if (parameters.isEmpty()) return inner
    val argumentByName = mutableMapOf<String, KSTypeArgument>()
    parameters.forEachIndexed { index, parameter ->
        val argument = callArguments.getOrNull(index) ?: return@forEachIndexed
        argumentByName[parameter.name.asString()] = argument
    }
    val substitutedArguments = inner.arguments.map { argument ->
        val parameterName = (argument.type?.resolve()?.declaration as? KSTypeParameter)
            ?.name?.asString()
        val mapped = parameterName?.let { name -> argumentByName[name] }
        mapped ?: argument
    }
    return inner.replace(substitutedArguments)
}

internal fun buildFunctionName(declaration: KSClassDeclaration): String =
    "preview${buildCompoundSimpleName(declaration)}"

internal fun buildCompoundSimpleName(declaration: KSClassDeclaration): String =
    buildNameParts(declaration).joinToString(separator = "")

@Suppress("SpreadOperator")
internal fun buildClassName(declaration: KSClassDeclaration): ClassName {
    val packageName = declaration.packageName.asString()
    val parts = buildNameParts(declaration)
    return ClassName(packageName, parts.first(), *parts.drop(1).toTypedArray())
}

private fun buildNameParts(declaration: KSClassDeclaration): List<String> {
    return buildList {
        var current: KSDeclaration? = declaration
        while (current is KSClassDeclaration) {
            add(0, current.simpleName.asString())
            current = current.parentDeclaration
        }
    }
}

internal fun declarationFqn(declaration: KSDeclaration): String? {
    declaration.qualifiedName?.asString()?.let { return it }
    if (declaration !is KSClassDeclaration) return null
    val parts = buildNameParts(declaration)
    if (parts.isEmpty()) return null
    val packageName = declaration.packageName.asString()
    return when {
        packageName.isEmpty() -> parts.joinToString(separator = ".")
        else -> "$packageName.${parts.joinToString(separator = ".")}"
    }
}
