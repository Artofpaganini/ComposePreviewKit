package com.previewkit.ksp.emit

import com.google.devtools.ksp.getVisibility
import com.google.devtools.ksp.symbol.ClassKind
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeArgument
import com.google.devtools.ksp.symbol.KSValueParameter
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.symbol.Visibility
import com.previewkit.config.PreviewArgProvider
import com.previewkit.config.ProviderContext
import com.previewkit.ksp.resolve.MOCK_REGISTRATION_RECIPE
import com.previewkit.ksp.resolve.TypeOverrideSource
import com.previewkit.ksp.resolve.buildClassName
import com.previewkit.ksp.resolve.declarationFqn
import com.previewkit.ksp.resolve.findConcreteSubclasses
import com.previewkit.ksp.resolve.withoutAlias
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.MemberName
import java.util.ServiceLoader

private const val MAX_NESTING_DEPTH = 5
private const val MAX_ENUM_KEY_MAP_ENTRIES = 64
private const val MAX_ENUM_KEY_MAP_PAIRS = 512
private const val STRING_VARIANTS_COUNT = 3

private const val FQN_INT = "kotlin.Int"
private const val FQN_LONG = "kotlin.Long"
private const val FQN_BOOLEAN = "kotlin.Boolean"
private const val FQN_DOUBLE = "kotlin.Double"
private const val FQN_FLOAT = "kotlin.Float"
private const val FQN_STRING = "kotlin.String"
private const val FQN_LIST = "kotlin.collections.List"
private const val FQN_SET = "kotlin.collections.Set"
private const val FQN_MAP = "kotlin.collections.Map"

private const val FQN_STATE = "androidx.compose.runtime.State"
private const val FQN_MUTABLE_STATE = "androidx.compose.runtime.MutableState"
private const val FQN_INT_STATE = "androidx.compose.runtime.IntState"
private const val FQN_MUTABLE_INT_STATE = "androidx.compose.runtime.MutableIntState"
private const val FQN_LONG_STATE = "androidx.compose.runtime.LongState"
private const val FQN_MUTABLE_LONG_STATE = "androidx.compose.runtime.MutableLongState"
private const val FQN_FLOAT_STATE = "androidx.compose.runtime.FloatState"
private const val FQN_MUTABLE_FLOAT_STATE = "androidx.compose.runtime.MutableFloatState"
private const val FQN_DOUBLE_STATE = "androidx.compose.runtime.DoubleState"
private const val FQN_MUTABLE_DOUBLE_STATE = "androidx.compose.runtime.MutableDoubleState"
private const val FQN_SNAPSHOT_STATE_LIST = "androidx.compose.runtime.snapshots.SnapshotStateList"
private const val FQN_SNAPSHOT_STATE_MAP = "androidx.compose.runtime.snapshots.SnapshotStateMap"

private val REMEMBER_MEMBER = MemberName("androidx.compose.runtime", "remember")
private val MUTABLE_STATE_MEMBER = MemberName("androidx.compose.runtime", "mutableStateOf")
private val MUTABLE_INT_STATE_MEMBER = MemberName("androidx.compose.runtime", "mutableIntStateOf")
private val MUTABLE_LONG_STATE_MEMBER = MemberName("androidx.compose.runtime", "mutableLongStateOf")
private val MUTABLE_FLOAT_STATE_MEMBER = MemberName("androidx.compose.runtime", "mutableFloatStateOf")
private val MUTABLE_DOUBLE_STATE_MEMBER = MemberName("androidx.compose.runtime", "mutableDoubleStateOf")
private val MUTABLE_STATE_LIST_MEMBER = MemberName("androidx.compose.runtime", "mutableStateListOf")
private val MUTABLE_STATE_MAP_MEMBER = MemberName("androidx.compose.runtime", "mutableStateMapOf")

private typealias TypedArgumentHandler = (type: KSType, scope: TypeScope) -> ArgumentBuilder.Result

internal class ArgumentBuilder(
    private val words: List<String>,
    private val argProviders: List<PreviewArgProvider>,
    private val collectionSize: Int,
) {

    internal sealed interface Result {
        data class Success(val code: CodeBlock) : Result
        data class Unsupported(val reason: String) : Result
    }

    private val typedArgumentHandlers: Map<String, TypedArgumentHandler> = buildMap {
        val scalarBuilders: Map<String, (Int) -> CodeBlock> = mapOf(
            FQN_INT to { index -> buildIntArgument(index) },
            FQN_LONG to { index -> buildLongArgument(index) },
            FQN_BOOLEAN to { index -> buildBooleanArgument(index) },
            FQN_DOUBLE to { index -> buildDoubleArgument(index) },
            FQN_FLOAT to { index -> buildFloatArgument(index) },
            FQN_STRING to { index -> buildStringArgument(index) },
        )
        for ((fqn, buildValue) in scalarBuilders) {
            put(fqn, scalarHandler(buildValue))
        }
        put(FQN_LIST, collectionHandler("listOf"))
        put(FQN_SET, collectionHandler("setOf"))
        put(FQN_MAP) { type, scope -> buildMapEntries(type.arguments, CodeBlock.of("mapOf(\n"), scope) }
        put(FQN_STATE) { type, scope -> buildStateHolderArgument(type.arguments, scope) }
        put(FQN_MUTABLE_STATE) { type, scope -> buildStateHolderArgument(type.arguments, scope) }
        put(FQN_INT_STATE, scalarStateHandler(MUTABLE_INT_STATE_MEMBER) { index -> buildIntArgument(index) })
        put(FQN_MUTABLE_INT_STATE, scalarStateHandler(MUTABLE_INT_STATE_MEMBER) { index -> buildIntArgument(index) })
        put(FQN_LONG_STATE, scalarStateHandler(MUTABLE_LONG_STATE_MEMBER) { index -> buildLongArgument(index) })
        put(FQN_MUTABLE_LONG_STATE, scalarStateHandler(MUTABLE_LONG_STATE_MEMBER) { index -> buildLongArgument(index) })
        put(FQN_FLOAT_STATE, scalarStateHandler(MUTABLE_FLOAT_STATE_MEMBER) { index -> buildFloatArgument(index) })
        put(FQN_MUTABLE_FLOAT_STATE, scalarStateHandler(MUTABLE_FLOAT_STATE_MEMBER) { index -> buildFloatArgument(index) })
        put(FQN_DOUBLE_STATE, scalarStateHandler(MUTABLE_DOUBLE_STATE_MEMBER) { index -> buildDoubleArgument(index) })
        put(FQN_MUTABLE_DOUBLE_STATE, scalarStateHandler(MUTABLE_DOUBLE_STATE_MEMBER) { index -> buildDoubleArgument(index) })
        put(FQN_SNAPSHOT_STATE_LIST) { type, scope -> snapshotListResult(type.arguments, scope) }
        put(FQN_SNAPSHOT_STATE_MAP) { type, scope -> snapshotMapResult(type.arguments, scope) }
    }

    internal fun buildArgument(
        parameter: KSValueParameter,
        scope: TypeScope,
    ): Result {
        val resolvedType = parameter.type.resolve().withoutAlias()
        val result = buildTypedArgument(parameter = parameter, resolvedType = resolvedType, scope = scope)
        return when {
            result is Result.Unsupported && resolvedType.isMarkedNullable -> Result.Success(CodeBlock.of("null"))
            else -> result
        }
    }

    private fun buildTypedArgument(
        parameter: KSValueParameter,
        resolvedType: KSType,
        scope: TypeScope,
    ): Result {
        if (resolvedType.declaration.qualifiedName?.asString() == FQN_INT) {
            val annotationFqns = parameter.annotations
                .mapNotNull { annotation -> annotation.annotationType.resolve().declaration.qualifiedName?.asString() }
                .toList()
            val annotatedContext = scope.context.withParameterAnnotations(annotationFqns)
            scope.typeOverrideSource.buildForType(FQN_INT, annotatedContext)
                ?.let { override -> return Result.Success(override) }
            scope.typeOverrideSource.unsupportedIntReason(annotatedContext)
                ?.let { reason -> return Result.Unsupported(reason) }
        }
        return buildFromType(type = resolvedType, scope = scope)
    }

    @Suppress("ReturnCount")
    private fun buildFromType(
        type: KSType,
        scope: TypeScope,
    ): Result {
        val unwrappedType = type.withoutAlias()
        val declaration = unwrappedType.declaration
        val fqn = declarationFqn(declaration)
            ?: return Result.Unsupported("type with unknown FQN")

        val typeArgumentFqns = unwrappedType.arguments
            .mapNotNull { argument -> argument.type?.resolve()?.withoutAlias()?.declaration?.let(::declarationFqn) }
            .toList()
        val variantExpr = variantExpression(scope.variantOffset)
        val callContext: ProviderContext = scope.context
            .withVariantExpr(variantExpr)
            .withTypeArguments(typeArgumentFqns)

        val override = scope.typeOverrideSource.buildForType(fqn, callContext)
        if (override != null) return Result.Success(override)

        val factoryMemberName = scope.processedModels[fqn]
        if (factoryMemberName != null) {
            return Result.Success(CodeBlock.of("%M(variant = $variantExpr)", factoryMemberName))
        }

        for (provider in argProviders) {
            val provided = provider.provide(fqn, callContext)
            if (provided != null) return Result.Success(provided)
        }

        val handler = typedArgumentHandlers[fqn]
        if (handler != null) return handler(unwrappedType, scope)

        val classDecl = declaration as? KSClassDeclaration
            ?: return Result.Unsupported("not a class: $fqn")

        if (classDecl.classKind == ClassKind.ENUM_CLASS) {
            return buildEnumArgument(classDecl, scope.variantOffset)
        }

        if (Modifier.VALUE in classDecl.modifiers && classDecl.classKind == ClassKind.CLASS) {
            return buildValueClassArgument(classDecl = classDecl, scope = scope, fqn = fqn)
        }

        if (classDecl.classKind == ClassKind.OBJECT) {
            return buildObjectArgument(classDecl)
        }

        if (Modifier.SEALED in classDecl.modifiers) {
            return buildSealedArgument(classDecl = classDecl, scope = scope, fqn = fqn)
        }

        if (classDecl.classKind == ClassKind.CLASS && Modifier.DATA in classDecl.modifiers) {
            return buildInlineDataClass(classDecl = classDecl, scope = scope, fqn = fqn)
        }

        return Result.Unsupported(
            "unsupported type $fqn (classKind=${classDecl.classKind}). " + MOCK_REGISTRATION_RECIPE,
        )
    }

    private fun variantExpression(offset: Int): String =
        if (offset == 0) "variant" else "(variant + $offset)"

    private fun buildIntArgument(effectiveParamIndex: Int): CodeBlock =
        CodeBlock.of("variant + %L", effectiveParamIndex + 1)

    private fun buildLongArgument(effectiveParamIndex: Int): CodeBlock =
        CodeBlock.of("(variant + %L).toLong()", effectiveParamIndex + 1)

    private fun buildBooleanArgument(effectiveParamIndex: Int): CodeBlock =
        CodeBlock.of("variant %% 2 == %L", effectiveParamIndex % 2)

    private fun buildDoubleArgument(effectiveParamIndex: Int): CodeBlock =
        CodeBlock.of("(variant + %L).toDouble()", effectiveParamIndex + 1)

    private fun buildFloatArgument(effectiveParamIndex: Int): CodeBlock =
        CodeBlock.of("(variant + %L).toFloat()", effectiveParamIndex + 1)

    private fun buildStringArgument(effectiveParamIndex: Int): CodeBlock {
        val base = effectiveParamIndex * STRING_VARIANTS_COUNT
        val word0 = words[base % words.size]
        val word1 = words[(base + 1) % words.size]
        val word2 = words[(base + 2) % words.size]
        return CodeBlock.of(
            "arrayOf(%S, %S, %S)[variant %% %L]",
            word0,
            word1,
            word2,
            STRING_VARIANTS_COUNT,
        )
    }

    private fun buildEnumArgument(classDecl: KSClassDeclaration, variantOffset: Int): Result {
        val entryCount = classDecl.declarations
            .filterIsInstance<KSClassDeclaration>()
            .count { entry -> entry.classKind == ClassKind.ENUM_ENTRY }
        if (entryCount == 0) {
            return Result.Unsupported("enum '${classDecl.simpleName.asString()}' has no entries")
        }
        val className = buildClassName(classDecl)
        val variantExpr = variantExpression(variantOffset)
        return Result.Success(
            CodeBlock.of("%T.entries[$variantExpr %% %L]", className, entryCount),
        )
    }

    private fun buildObjectArgument(classDecl: KSClassDeclaration): Result {
        val className = buildClassName(classDecl)
        return Result.Success(CodeBlock.of("%T", className))
    }

    private fun scalarHandler(buildValue: (Int) -> CodeBlock): TypedArgumentHandler =
        { _, scope -> Result.Success(buildValue(scope.paramIndex + scope.variantOffset)) }

    private fun scalarStateHandler(
        factoryMember: MemberName,
        buildValue: (Int) -> CodeBlock,
    ): TypedArgumentHandler =
        { _, scope ->
            buildScalarStateHolderArgument(
                factoryMember = factoryMember,
                valueCode = buildValue(scope.paramIndex + scope.variantOffset),
                inComposableContext = scope.inComposableContext,
            )
        }

    private fun collectionHandler(collectionFn: String): TypedArgumentHandler =
        { type, scope -> buildCollectionElements(type.arguments, CodeBlock.of("$collectionFn(\n"), scope) }

    @Suppress("ReturnCount")
    private fun buildValueClassArgument(
        classDecl: KSClassDeclaration,
        scope: TypeScope,
        fqn: String,
    ): Result {
        if (scope.depth >= MAX_NESTING_DEPTH) {
            return Result.Unsupported("max nesting depth $MAX_NESTING_DEPTH at value class $fqn")
        }
        if (fqn in scope.visited) {
            return Result.Unsupported("cyclic reference at value class $fqn")
        }
        val ctor = classDecl.primaryConstructor
            ?: return Result.Unsupported("no primary constructor for value class $fqn")
        val params = ctor.parameters.toList()
        if (params.size != 1) {
            return Result.Unsupported(
                "value class $fqn has ${params.size} params, expected exactly 1",
            )
        }
        val ctorVisibility = ctor.getVisibility()
        if (ctorVisibility != Visibility.PUBLIC && ctorVisibility != Visibility.INTERNAL) {
            return Result.Unsupported("value class $fqn constructor is $ctorVisibility")
        }
        val innerParam = params[0]
        val innerType = innerParam.type.resolve()
        val isInnerNullable = innerType.isMarkedNullable
        val innerResult = buildFromType(type = innerType, scope = scope.nested(fqn))
        val innerCode = when {
            innerResult is Result.Success -> innerResult.code
            isInnerNullable -> CodeBlock.of("null")
            else -> return Result.Unsupported(
                "value class $fqn inner param: ${(innerResult as Result.Unsupported).reason}",
            )
        }
        val className = buildClassName(classDecl)
        return Result.Success(
            CodeBlock.builder()
                .add("%T(", className)
                .add(innerCode)
                .add(")")
                .build(),
        )
    }

    @Suppress("ReturnCount")
    private fun buildSealedArgument(
        classDecl: KSClassDeclaration,
        scope: TypeScope,
        fqn: String,
    ): Result {
        if (scope.depth >= MAX_NESTING_DEPTH) {
            return Result.Unsupported("max nesting depth $MAX_NESTING_DEPTH at sealed $fqn")
        }
        if (fqn in scope.visited) {
            return Result.Unsupported("cyclic reference at sealed $fqn")
        }
        val concretes = findConcreteSubclasses(classDecl)
        if (concretes.isEmpty()) {
            return Result.Unsupported("no concrete subclasses for sealed $fqn")
        }

        val concreteScope = scope.nested(fqn)

        if (concretes.size == 1) {
            return buildConcreteInstance(concrete = concretes[0], scope = concreteScope)
        }

        val code = CodeBlock.builder()
        code.add("when (${variantExpression(scope.variantOffset)} %% %L) {\n", concretes.size)
        code.indent()

        for ((index, concrete) in concretes.withIndex()) {
            val concreteResult = buildConcreteInstance(concrete = concrete, scope = concreteScope)
            val concreteCode = when (concreteResult) {
                is Result.Unsupported -> return Result.Unsupported(
                    "sealed concrete at index $index: ${concreteResult.reason}",
                )
                is Result.Success -> concreteResult.code
            }
            if (index == concretes.size - 1) {
                code.add("else -> ")
            } else {
                code.add("%L -> ", index)
            }
            code.add(concreteCode)
            code.add("\n")
        }

        code.unindent()
        code.add("}")
        return Result.Success(code.build())
    }

    @Suppress("ReturnCount")
    private fun buildConcreteInstance(
        concrete: KSClassDeclaration,
        scope: TypeScope,
    ): Result {
        val concreteFqn = declarationFqn(concrete)
            ?: return Result.Unsupported("concrete subclass with unknown FQN")

        val factoryMemberName = scope.processedModels[concreteFqn]
        if (factoryMemberName != null) {
            val variantExpr = variantExpression(scope.variantOffset)
            return Result.Success(CodeBlock.of("%M(variant = $variantExpr)", factoryMemberName))
        }

        if (concrete.classKind == ClassKind.OBJECT) {
            return buildObjectArgument(concrete)
        }

        if (concrete.classKind == ClassKind.CLASS && Modifier.DATA in concrete.modifiers) {
            return buildInlineDataClass(classDecl = concrete, scope = scope, fqn = concreteFqn)
        }

        return Result.Unsupported("unsupported concrete kind for $concreteFqn")
    }

    @Suppress("ReturnCount")
    private fun buildCollectionElements(
        elementTypes: List<KSTypeArgument>,
        creationHeader: CodeBlock,
        scope: TypeScope,
    ): Result {
        if (elementTypes.isEmpty()) {
            return Result.Unsupported("collection with no type arguments")
        }
        val elementType = elementTypes[0].type?.resolve()
            ?: return Result.Unsupported("collection element type is unresolvable")

        val code = CodeBlock.builder()
        code.add(creationHeader)
        code.indent()

        for (elementIndex in 0 until collectionSize) {
            val elementIsNullable = elementType.isMarkedNullable
            val elementResult = buildFromType(type = elementType, scope = scope.copy(variantOffset = elementIndex))
            val elementCode = when {
                elementResult is Result.Success -> elementResult.code
                elementIsNullable -> CodeBlock.of("null")
                else -> return Result.Unsupported(
                    "collection element[$elementIndex]: ${(elementResult as Result.Unsupported).reason}",
                )
            }
            code.add(elementCode)
            code.add(",\n")
        }

        code.unindent()
        code.add(")")
        return Result.Success(code.build())
    }

    @Suppress("ReturnCount")
    private fun buildMapEntries(
        typeArguments: List<KSTypeArgument>,
        creationHeader: CodeBlock,
        scope: TypeScope,
    ): Result {
        if (typeArguments.size < 2) {
            return Result.Unsupported("Map with fewer than 2 type arguments")
        }
        val keyType = typeArguments[0].type?.resolve()
            ?: return Result.Unsupported("Map key type is unresolvable")
        val valueType = typeArguments[1].type?.resolve()
            ?: return Result.Unsupported("Map value type is unresolvable")

        val keyDeclaration = keyType.withoutAlias().declaration as? KSClassDeclaration
        if (
            keyDeclaration != null &&
            keyDeclaration.classKind == ClassKind.ENUM_CLASS &&
            isEnumKeyFullCoverageEligible(keyDeclaration = keyDeclaration, keyType = keyType, scope = scope)
        ) {
            return buildEnumKeyMapEntries(
                keyDeclaration = keyDeclaration,
                valueType = valueType,
                creationHeader = creationHeader,
                scope = scope,
            )
        }

        val code = CodeBlock.builder()
        code.add(creationHeader)
        code.indent()

        for (pairIndex in 0 until collectionSize) {
            val keyIsNullable = keyType.isMarkedNullable
            val valueIsNullable = valueType.isMarkedNullable
            val keyResult = buildFromType(type = keyType, scope = scope.copy(variantOffset = pairIndex * 2))
            val valueResult = buildFromType(type = valueType, scope = scope.copy(variantOffset = pairIndex * 2 + 1))

            val keyCode = when {
                keyResult is Result.Success -> keyResult.code
                keyIsNullable -> CodeBlock.of("null")
                else -> return Result.Unsupported(
                    "Map key[$pairIndex]: ${(keyResult as Result.Unsupported).reason}",
                )
            }
            val valueCode = when {
                valueResult is Result.Success -> valueResult.code
                valueIsNullable -> CodeBlock.of("null")
                else -> return Result.Unsupported(
                    "Map value[$pairIndex]: ${(valueResult as Result.Unsupported).reason}",
                )
            }

            code.add(keyCode)
            code.add(" to ")
            code.add(valueCode)
            code.add(",\n")
        }

        code.unindent()
        code.add(")")
        return Result.Success(code.build())
    }

    private fun isEnumKeyFullCoverageEligible(
        keyDeclaration: KSClassDeclaration,
        keyType: KSType,
        scope: TypeScope,
    ): Boolean {
        val entryCount = keyDeclaration.enumEntryCount()
        if (entryCount == 0 || entryCount > MAX_ENUM_KEY_MAP_ENTRIES) return false
        if (scope.coverageProduct * entryCount > MAX_ENUM_KEY_MAP_PAIRS) return false
        return !isKeyClaimedByExtension(keyType = keyType, scope = scope)
    }

    private fun isKeyClaimedByExtension(keyType: KSType, scope: TypeScope): Boolean {
        val keyFqn = declarationFqn(keyType.withoutAlias().declaration)
            ?: return true
        val callContext: ProviderContext = scope.context
            .withVariantExpr(variantExpression(scope.variantOffset))
            .withTypeArguments(emptyList())
        val override = scope.typeOverrideSource.buildForType(keyFqn, callContext)
        return override != null ||
            argProviders.any { provider -> provider.provide(keyFqn, callContext) != null }
    }

    @Suppress("ReturnCount")
    private fun buildEnumKeyMapEntries(
        keyDeclaration: KSClassDeclaration,
        valueType: KSType,
        creationHeader: CodeBlock,
        scope: TypeScope,
    ): Result {
        val entryCount = keyDeclaration.enumEntryCount()
        val keyClassName = buildClassName(keyDeclaration)

        val code = CodeBlock.builder()
        code.add(creationHeader)
        code.indent()

        for (entryIndex in 0 until entryCount) {
            val valueResult = buildFromType(
                type = valueType,
                scope = scope.copy(
                    variantOffset = entryIndex,
                    coverageProduct = scope.coverageProduct * entryCount,
                ),
            )
            val valueCode = when {
                valueResult is Result.Success -> valueResult.code
                valueType.isMarkedNullable -> CodeBlock.of("null")
                else -> return Result.Unsupported(
                    "Map value[$entryIndex]: ${(valueResult as Result.Unsupported).reason}",
                )
            }

            code.add("%T.entries[%L]", keyClassName, entryIndex)
            code.add(" to ")
            code.add(valueCode)
            code.add(",\n")
        }

        code.unindent()
        code.add(")")
        return Result.Success(code.build())
    }

    @Suppress("ReturnCount")
    private fun buildStateHolderArgument(
        typeArguments: List<KSTypeArgument>,
        scope: TypeScope,
    ): Result {
        if (scope.depth >= MAX_NESTING_DEPTH) {
            return Result.Unsupported("max nesting depth $MAX_NESTING_DEPTH at state holder")
        }
        if (typeArguments.isEmpty()) {
            return Result.Unsupported("State with no/unresolvable type argument")
        }
        val valueType = typeArguments[0].type?.resolve()?.withoutAlias()
            ?: return Result.Unsupported("State with no/unresolvable type argument")
        val valueResult = buildFromType(
            type = valueType,
            scope = scope.flat().copy(depth = scope.depth + 1, variantOffset = 0),
        )
        val valueCode = when {
            valueResult is Result.Success -> valueResult.code
            valueType.isMarkedNullable -> CodeBlock.of("null")
            else -> return Result.Unsupported("State value: ${(valueResult as Result.Unsupported).reason}")
        }
        val creationCode = CodeBlock.builder()
            .add("%M(", MUTABLE_STATE_MEMBER)
            .add(valueCode)
            .add(")")
            .build()
        return Result.Success(wrapStateHolderCreation(creationCode, scope.inComposableContext))
    }

    private fun buildScalarStateHolderArgument(
        factoryMember: MemberName,
        valueCode: CodeBlock,
        inComposableContext: Boolean,
    ): Result = Result.Success(
        wrapStateHolderCreation(
            CodeBlock.builder()
                .add("%M(", factoryMember)
                .add(valueCode)
                .add(")")
                .build(),
            inComposableContext,
        ),
    )

    private fun snapshotListResult(typeArguments: List<KSTypeArgument>, scope: TypeScope): Result =
        wrapStateHolderResult(
            result = buildCollectionElements(
                elementTypes = typeArguments,
                creationHeader = CodeBlock.of("%M(\n", MUTABLE_STATE_LIST_MEMBER),
                scope = scope.flat(),
            ),
            inComposableContext = scope.inComposableContext,
        )

    private fun snapshotMapResult(typeArguments: List<KSTypeArgument>, scope: TypeScope): Result =
        wrapStateHolderResult(
            result = buildMapEntries(
                typeArguments = typeArguments,
                creationHeader = CodeBlock.of("%M(\n", MUTABLE_STATE_MAP_MEMBER),
                scope = scope.flat(),
            ),
            inComposableContext = scope.inComposableContext,
        )

    private fun wrapStateHolderResult(result: Result, inComposableContext: Boolean): Result =
        when (result) {
            is Result.Unsupported -> result
            is Result.Success -> Result.Success(
                wrapStateHolderCreation(result.code, inComposableContext),
            )
        }

    private fun wrapStateHolderCreation(creationCode: CodeBlock, inComposableContext: Boolean): CodeBlock =
        if (inComposableContext) {
            CodeBlock.builder()
                .add("%M {\n", REMEMBER_MEMBER)
                .indent()
                .add(creationCode)
                .add("\n")
                .unindent()
                .add("}")
                .build()
        } else {
            creationCode
        }

    @Suppress("ReturnCount")
    internal fun buildInlineDataClass(
        classDecl: KSClassDeclaration,
        scope: TypeScope,
        fqn: String,
    ): Result {
        if (scope.depth >= MAX_NESTING_DEPTH) {
            return Result.Unsupported("max nesting depth $MAX_NESTING_DEPTH at $fqn")
        }
        if (fqn in scope.visited) {
            return Result.Unsupported("cyclic reference at $fqn")
        }

        val ctor = classDecl.primaryConstructor
            ?: return Result.Unsupported("no primary constructor for $fqn")

        val ctorVisibility = ctor.getVisibility()
        if (ctorVisibility != Visibility.PUBLIC) {
            return Result.Unsupported(
                "inline build for $fqn requires public primary constructor, actual: $ctorVisibility",
            )
        }

        val className = buildClassName(classDecl)
        val nestedScope = scope.nested(fqn)
        val codeBuilder = CodeBlock.builder()
        codeBuilder.add("%T(\n", className)
        codeBuilder.indent()

        for ((index, param) in ctor.parameters.withIndex()) {
            val paramName = param.name?.asString()
                ?: return Result.Unsupported("unnamed constructor parameter at index $index in $fqn")

            val resolvedParamType = param.type.resolve().withoutAlias()
            val isParamNullable = resolvedParamType.isMarkedNullable

            val argResult = buildTypedArgument(
                parameter = param,
                resolvedType = resolvedParamType,
                scope = nestedScope.copy(paramIndex = nestedScope.paramIndex + index),
            )

            val paramCode = when {
                argResult is Result.Success -> argResult.code
                isParamNullable -> CodeBlock.of("null")
                else -> return Result.Unsupported(
                    "unsupported param '$paramName' in $fqn: ${(argResult as Result.Unsupported).reason}",
                )
            }

            codeBuilder.add("%N = ", paramName)
            codeBuilder.add(paramCode)
            codeBuilder.add(",\n")
        }

        codeBuilder.unindent()
        codeBuilder.add(")")
        return Result.Success(codeBuilder.build())
    }
}

internal fun loadArgProviders(): List<PreviewArgProvider> =
    ServiceLoader.load(PreviewArgProvider::class.java, PreviewArgProvider::class.java.classLoader).toList()

private fun KSClassDeclaration.enumEntryCount(): Int =
    declarations
        .filterIsInstance<KSClassDeclaration>()
        .count { entry -> entry.classKind == ClassKind.ENUM_ENTRY }
