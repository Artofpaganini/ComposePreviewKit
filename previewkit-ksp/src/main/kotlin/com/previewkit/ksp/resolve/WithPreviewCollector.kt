package com.previewkit.ksp.resolve

import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.FunctionKind
import com.google.devtools.ksp.symbol.Origin
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.Visibility
import com.previewkit.ksp.manifest.UnsupportedManifestSink

internal const val WITH_PREVIEW_FQN = "com.previewkit.annotation.WithPreview"

private const val REASON_PRIVATE_FUNCTION = "private function"
private const val REASON_LOCAL_FUNCTION = "local function"
private const val REASON_MEMBER_FUNCTION = "member function (call requires a receiver)"
private const val REASON_EXTENSION_FUNCTION = "extension function (call requires a receiver)"
private const val REASON_DUPLICATE_TARGET = "duplicate @WithPreview target in package, wrapper file already generated"

/**
 * Собирает функции, помеченные @WithPreview, и читает параметры аннотации.
 */
internal class WithPreviewCollector(
    private val logger: KSPLogger,
    private val manifestSink: UnsupportedManifestSink,
) {

    internal fun collect(resolver: Resolver): List<WithPreviewTarget> {
        val targets = mutableListOf<WithPreviewTarget>()
        val seenKeys = mutableSetOf<Pair<String, String>>()
        resolver.getSymbolsWithAnnotation(WITH_PREVIEW_FQN)
            .filterIsInstance<KSFunctionDeclaration>()
            .mapNotNull { function -> buildTarget(function) }
            .forEach { target ->
                val key = target.function.packageName.asString() to target.function.simpleName.asString()
                if (seenKeys.add(key)) {
                    targets += target
                } else {
                    recordSkip(target.function, REASON_DUPLICATE_TARGET)
                }
            }
        return targets
    }

    private fun buildTarget(function: KSFunctionDeclaration): WithPreviewTarget? {
        val simpleName = function.simpleName.asString()

        val visibility = function.getVisibility()
        if (visibility == Visibility.PRIVATE || visibility == Visibility.LOCAL) {
            val reason = if (visibility == Visibility.PRIVATE) REASON_PRIVATE_FUNCTION else REASON_LOCAL_FUNCTION
            manifestSink.recordPrivateOrLocalFunction(
                sourceFilePath = function.containingFile?.filePath.orEmpty(),
                packageName = function.packageName.asString(),
                functionName = simpleName,
                reason = reason,
            )
            logger.warn("WithPreview: skipping '$simpleName' — private/local functions cannot generate wrappers")
            return null
        }

        if (function.extensionReceiver != null) {
            recordSkip(function, REASON_EXTENSION_FUNCTION)
            return null
        }
        if (function.functionKind == FunctionKind.MEMBER) {
            recordSkip(function, REASON_MEMBER_FUNCTION)
            return null
        }

        val annotation = function.annotations.find { annotation ->
            annotation.annotationType.resolve().declaration.qualifiedName?.asString() == WITH_PREVIEW_FQN
        } ?: return null

        reportUnsupportedArguments(annotation, function)

        return WithPreviewTarget(
            function = function,
            variant = readVariant(annotation),
            types = readTypes(annotation),
        )
    }

    private fun reportUnsupportedArguments(annotation: KSAnnotation, function: KSFunctionDeclaration) {
        val writtenArguments = annotation.arguments.filter { argument -> argument.origin != Origin.SYNTHETIC }
        for (argument in writtenArguments) {
            val argumentName = argument.name?.asString() ?: continue
            if (argumentName == "variant" || argumentName == "type") continue
            logger.error("unsupported @WithPreview argument '$argumentName' - upgrade previewkit-ksp", function)
        }
    }

    private fun recordSkip(
        function: KSFunctionDeclaration,
        reason: String,
    ) {
        val simpleName = function.simpleName.asString()
        manifestSink.recordSkippedFunction(
            sourceFilePath = function.containingFile?.filePath.orEmpty(),
            packageName = function.packageName.asString(),
            functionName = simpleName,
            reason = reason,
        )
        logger.warn("WithPreview: skipping '$simpleName' — $reason")
    }

    private fun readVariant(annotation: KSAnnotation): Int {
        val arg = annotation.arguments.find { arg -> arg.name?.asString() == "variant" }
        return (arg?.value as? Int) ?: 0
    }

    private fun readTypes(annotation: KSAnnotation): List<PreviewTypeRef> {
        val values = annotation.arguments
            .find { arg -> arg.name?.asString() == "type" }
            ?.value as? List<*> ?: return emptyList()
        return values.mapNotNull { value -> previewTypeRefOf(value) }
    }
}
