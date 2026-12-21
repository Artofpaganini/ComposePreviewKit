package com.previewkit.ksp.emit

import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Visibility
import com.previewkit.ksp.context.KspProviderContext
import com.previewkit.ksp.resolve.ModelToGenerate
import com.previewkit.ksp.resolve.TypeOverrideSource
import com.previewkit.ksp.resolve.buildFunctionName
import com.previewkit.ksp.resolve.declarationFqn
import com.squareup.kotlinpoet.MemberName

internal fun toFactoryNames(models: List<ModelToGenerate>): Map<String, MemberName> =
    models.mapNotNull { model ->
        val fqn = declarationFqn(model.declaration) ?: return@mapNotNull null
        val packageName = model.declaration.packageName.asString()
        val functionName = buildFunctionName(model.declaration)
        fqn to MemberName(packageName, functionName)
    }.toMap()

internal fun logModelSkip(
    logger: KSPLogger,
    isAnnotated: Boolean,
    className: String,
    reason: String,
) {
    if (isAnnotated) {
        logger.error(
            "PreviewKit: @PreviewMock on '$className' cannot generate factory — $reason. " +
                "Annotate nested types with @PreviewMock or use only supported types.",
        )
    } else {
        logger.warn("PreviewKit: skipping '$className' (auto-scan) — $reason")
    }
}

internal class ModelBuildCheck(
    private val logger: KSPLogger,
    private val argumentBuilder: ArgumentBuilder,
    private val typeOverrideSource: TypeOverrideSource,
) {

    internal fun filterBuildable(models: List<ModelToGenerate>): List<ModelToGenerate> {
        var candidates = models
        while (true) {
            val factoryNames = toFactoryNames(candidates)
            val failures = candidates.mapNotNull { model ->
                unsupportedReason(model, factoryNames)?.let { reason -> model to reason }
            }.toMap()
            if (failures.isEmpty()) return candidates
            for ((model, reason) in failures) {
                logModelSkip(logger, model.isAnnotated, model.declaration.simpleName.asString(), reason)
            }
            candidates = candidates.filterNot { candidate -> candidate in failures.keys }
        }
    }

    private fun unsupportedReason(
        model: ModelToGenerate,
        factoryNames: Map<String, MemberName>,
    ): String? = when (model) {
        is ModelToGenerate.DataClassModel -> dataClassReason(model, factoryNames)
        is ModelToGenerate.SealedModel -> sealedReason(model, factoryNames)
        is ModelToGenerate.EnumModel -> enumReason(model)
        is ModelToGenerate.ValueClassModel -> valueClassReason(model, factoryNames)
        is ModelToGenerate.ObjectModel -> null
    }

    private fun dataClassReason(
        model: ModelToGenerate.DataClassModel,
        factoryNames: Map<String, MemberName>,
    ): String? {
        val primaryCtor = model.declaration.primaryConstructor ?: return "no primary constructor"
        val ctorVisibility = primaryCtor.getVisibility()
        if (ctorVisibility != Visibility.PUBLIC && ctorVisibility != Visibility.INTERNAL) {
            return "constructor is $ctorVisibility"
        }
        val context = buildContext(factoryNames)
        return primaryCtor.parameters
            .mapIndexed { index, param -> paramReason(index, param, factoryNames, context) }
            .firstOrNull { reason -> reason != null }
    }

    private fun valueClassReason(
        model: ModelToGenerate.ValueClassModel,
        factoryNames: Map<String, MemberName>,
    ): String? {
        val primaryCtor = model.declaration.primaryConstructor ?: return "no primary constructor"
        val ctorVisibility = primaryCtor.getVisibility()
        if (ctorVisibility != Visibility.PUBLIC && ctorVisibility != Visibility.INTERNAL) {
            return "constructor is $ctorVisibility"
        }
        val params = primaryCtor.parameters.toList()
        if (params.size != 1) {
            return "value class has ${params.size} params, expected 1"
        }
        return paramReason(0, params[0], factoryNames, buildContext(factoryNames))
    }

    private fun enumReason(model: ModelToGenerate.EnumModel): String? {
        val entryCount = model.declaration.declarations
            .filterIsInstance<KSClassDeclaration>()
            .count { entry -> entry.classKind == ClassKind.ENUM_ENTRY }
        return if (entryCount == 0) "enum has no entries" else null
    }

    private fun sealedReason(
        model: ModelToGenerate.SealedModel,
        factoryNames: Map<String, MemberName>,
    ): String? {
        val concretes = model.concretes
        if (concretes.isEmpty()) return "no concrete subclasses found"
        val blocking = concretes.firstOrNull { concrete ->
            val concreteFqn = declarationFqn(concrete)
            concreteFqn == null || concreteFqn !in factoryNames.keys
        } ?: return null
        val blockingFqn = declarationFqn(blocking).orEmpty()
        return "concrete subclass '$blockingFqn' has no buildable factory"
    }

    private fun paramReason(
        index: Int,
        param: KSValueParameter,
        factoryNames: Map<String, MemberName>,
        context: KspProviderContext,
    ): String? {
        val paramName = param.name?.asString()
            ?: return "unnamed constructor parameter at index $index"
        val argument = argumentBuilder.buildArgument(
            parameter = param,
            scope = TypeScope.root(
                processedModels = factoryNames,
                typeOverrideSource = typeOverrideSource,
                context = context,
                inComposableContext = false,
                paramIndex = index,
            ),
        )
        return when (argument) {
            is ArgumentBuilder.Result.Unsupported -> "parameter '$paramName': ${argument.reason}"
            is ArgumentBuilder.Result.Success -> null
        }
    }

    private fun buildContext(factoryNames: Map<String, MemberName>): KspProviderContext =
        KspProviderContext(
            logger = logger,
            variantExpr = "variant",
            parameterAnnotationFqns = emptyList(),
            typeArgumentFqns = emptyList(),
            processedModelsWithPackage = factoryNames.mapValues { (_, memberName) ->
                memberName.packageName to memberName.simpleName
            },
        )
}
