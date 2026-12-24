package com.previewkit.ksp

import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.symbol.KSAnnotated
import com.previewkit.ksp.context.KspProviderContext
import com.previewkit.ksp.emit.ArgumentBuilder
import com.previewkit.ksp.emit.FunctionEmitter
import com.previewkit.ksp.emit.ModelBuildCheck
import com.previewkit.ksp.emit.SurfaceEmitter
import com.previewkit.ksp.emit.collectLeafTypeNames
import com.previewkit.ksp.emit.loadArgProviders
import com.previewkit.ksp.emit.toFactoryNames
import com.previewkit.ksp.faker.loadWords
import com.previewkit.ksp.manifest.UnsupportedManifestSink
import com.previewkit.ksp.resolve.BUILT_IN_ANNOTATIONS_FQN
import com.previewkit.ksp.resolve.KSP_ARG_REGISTRY
import com.previewkit.ksp.resolve.ModelCollector
import com.previewkit.ksp.resolve.declarationFqn
import com.previewkit.ksp.resolve.MultipreviewCatalog
import com.previewkit.ksp.resolve.PreviewTypeRef
import com.previewkit.ksp.resolve.TypeOverrideSource
import com.previewkit.ksp.resolve.WithPreviewCollector
import com.previewkit.ksp.resolve.WithPreviewTarget
import com.previewkit.ksp.resolve.buildCompoundSimpleName
import com.squareup.kotlinpoet.MemberName

private const val KSP_ARG_GATE_NAME_KEY = "previewkit.gateArgName"
private const val DEFAULT_GATE_ARG_NAME = "previewkit.enabled"
private const val KSP_ARG_DEFAULT_BOX_KEY = "previewkit.defaultBox"
private const val KSP_ARG_GENERATE_KEY = "previewkit.generate"
private const val KSP_ARG_NAME_PREFIX_KEY = "previewkit.namePrefix"
private const val KSP_ARG_NAME_SUFFIXES_KEY = "previewkit.nameSuffixes"
private const val KSP_ARG_COLLECTION_SIZE = "previewkit.collectionSize"
private const val KSP_ARG_PROVIDER_VARIANTS = "previewkit.providerVariants"
private const val KSP_ARG_STRICT = "previewkit.strict"
private const val KSP_ARG_UNSUPPORTED_STUB = "previewkit.unsupportedStub"
private const val KSP_ARG_OUTPUT_ROUTING = "previewkit.outputRouting"
private const val KSP_ARG_ROUND = "previewkit.round"
private const val OUTPUT_ROUTING_STAGING = "staging"
private const val ROUND_FACTORIES = "factories"
private const val ROUND_WRAPPERS = "wrappers"
private const val ROUND_FLAG_EMPTY = "empty"
private const val ROUND_FLAG_DEGRADED = "degraded"
private const val DEFAULT_COLLECTION_SIZE = 2
private const val DEFAULT_PROVIDER_VARIANTS = 3
private const val DEFAULT_NAME_PREFIX = "Preview"

internal class PreviewKitProcessor(
    private val environment: SymbolProcessorEnvironment,
) : SymbolProcessor {

    private var processed = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        if (processed) return emptyList()
        processed = true

        val logger = ErrorTrackingLogger(environment.logger)
        val codeGenerator = environment.codeGenerator
        val options = environment.options

        val typeOverrideSource = TypeOverrideSource(
            kspArgs = options,
            logger = logger,
            canResolveClass = { fqn -> resolver.getClassDeclarationByName(resolver.getKSNameFromString(fqn)) != null },
        )

        val words = loadWords()
        val argProviders = loadArgProviders()
        if (argProviders.isNotEmpty()) {
            logger.info(
                "PreviewKit: SPI PreviewArgProvider(s): " +
                    argProviders.joinToString(separator = ", ") { provider -> provider::class.java.name },
            )
        }

        val argumentBuilder = ArgumentBuilder(
            words = words,
            argProviders = argProviders,
            collectionSize = options[KSP_ARG_COLLECTION_SIZE]?.toIntOrNull() ?: DEFAULT_COLLECTION_SIZE,
        )

        val requestedMode = GenerationMode.from(options[KSP_ARG_GENERATE_KEY])

        val gateArgName = options[KSP_ARG_GATE_NAME_KEY] ?: DEFAULT_GATE_ARG_NAME
        val gateEnabled = options[gateArgName] == "true"

        val mode = when (requestedMode) {
            GenerationMode.AUTO -> if (isAndroidCompilation(resolver)) {
                GenerationMode.WRAPPERS_ONLY
            } else {
                GenerationMode.FACTORIES_ONLY
            }
            else -> requestedMode
        }

        val stagingEnabled = options[KSP_ARG_OUTPUT_ROUTING] == OUTPUT_ROUTING_STAGING
        val round = when (options[KSP_ARG_ROUND]) {
            ROUND_FACTORIES -> ROUND_FACTORIES
            ROUND_WRAPPERS -> ROUND_WRAPPERS
            else -> ROUND_FACTORIES
        }
        val outputRouter = PreviewKitOutputRouter(
            delegate = codeGenerator,
            stagingEnabled = stagingEnabled,
            round = round,
        )

        val manifestSink = UnsupportedManifestSink()
        val targets = if (gateEnabled) WithPreviewCollector(logger, manifestSink).collect(resolver) else emptyList()
        if (gateEnabled && targets.isEmpty()) {
            outputRouter.writeRoundFlag(ROUND_FLAG_EMPTY, logger.hasErrors)
        }

        val collectedModels = ModelCollector(logger).collect(resolver, targets)
        val buildCheck = ModelBuildCheck(
            logger = logger,
            argumentBuilder = argumentBuilder,
            typeOverrideSource = typeOverrideSource,
        )
        val models = buildCheck.filterBuildable(collectedModels)

        val processedModels: Map<String, MemberName> = toFactoryNames(models)

        val processedProviders: Map<String, MemberName> = models
            .mapNotNull { model ->
                val fqn = declarationFqn(model.declaration) ?: return@mapNotNull null
                val packageName = model.declaration.packageName.asString()
                val providerName = buildCompoundSimpleName(model.declaration) + "PreviewProvider"
                fqn to MemberName(packageName, providerName)
            }
            .toMap()

        val providerContext = KspProviderContext(
            logger = logger,
            variantExpr = "variant",
            parameterAnnotationFqns = emptyList(),
            typeArgumentFqns = emptyList(),
            processedModelsWithPackage = processedModels.mapValues { (_, memberName) ->
                memberName.packageName to memberName.simpleName
            },
        )

        val emitter = FunctionEmitter(
            logger = logger,
            codeGenerator = outputRouter,
            processedModels = processedModels,
            typeOverrideSource = typeOverrideSource,
            argumentBuilder = argumentBuilder,
            providerContext = providerContext,
            collectionSize = options[KSP_ARG_COLLECTION_SIZE]?.toIntOrNull() ?: DEFAULT_COLLECTION_SIZE,
            providerVariants = options[KSP_ARG_PROVIDER_VARIANTS]?.toIntOrNull() ?: DEFAULT_PROVIDER_VARIANTS,
        )

        if (mode != GenerationMode.WRAPPERS_ONLY) {
            for (model in models) {
                emitter.emit(model)
            }
        }

        if (mode == GenerationMode.FACTORIES_ONLY || !gateEnabled) {
            outputRouter.writeRoundMarker(hasErrors = logger.hasErrors)
            return emptyList()
        }

        val defaultBox = options[KSP_ARG_DEFAULT_BOX_KEY].orEmpty()

        val strict = options[KSP_ARG_STRICT] == "true"

        val registryArg = options[KSP_ARG_REGISTRY]?.takeIf { registryValue -> registryValue.isNotBlank() }
        val registryFqn = registryArg ?: BUILT_IN_ANNOTATIONS_FQN
        val catalogSource = MultipreviewCatalog(logger, resolver, strict)
        val catalog = catalogSource.build(registryFqn)
        if (!strict && catalogSource.degraded) {
            outputRouter.writeRoundFlag(ROUND_FLAG_DEGRADED, logger.hasErrors)
        }

        val namePrefix = options[KSP_ARG_NAME_PREFIX_KEY] ?: if (registryArg == null) DEFAULT_NAME_PREFIX else ""
        val nameSuffixes = options[KSP_ARG_NAME_SUFFIXES_KEY]
            ?.split(",")?.map { s -> s.trim() }.orEmpty()

        val surfaceEmitter = SurfaceEmitter(
            logger = logger,
            codeGenerator = outputRouter,
            processedModels = processedModels,
            processedProviders = processedProviders,
            argumentBuilder = argumentBuilder,
            typeOverrideSource = typeOverrideSource,
            providerContext = providerContext,
            defaultBox = defaultBox,
            catalog = catalog,
            namePrefix = namePrefix,
            nameSuffixes = nameSuffixes,
            strict = strict,
            unsupportedStub = options[KSP_ARG_UNSUPPORTED_STUB] != "false",
            manifestSink = manifestSink,
        )

        val leafTypeNames = collectLeafTypeNames(catalog)
        for (target in targets) {
            if (target.types.isEmpty() || catalog.isEmpty()) {
                if (target.types.isNotEmpty()) {
                    logger.warn(
                        "type ignored for '${target.function.simpleName.asString()}' - " +
                            "registry degraded, generating a plain @Preview wrapper",
                        target.function,
                    )
                }
                surfaceEmitter.emit(target, requestedTypes = emptyList())
                continue
            }
            val supportedTypes = filterKnownTypes(
                target = target,
                leafTypeNames = leafTypeNames,
                strict = strict,
                logger = logger,
                manifestSink = manifestSink,
            )
            if (supportedTypes.isEmpty()) continue
            surfaceEmitter.emit(target, supportedTypes)
        }

        manifestSink.writeTo(outputRouter)
        outputRouter.writeRoundMarker(hasErrors = logger.hasErrors)

        return emptyList()
    }

    private fun filterKnownTypes(
        target: WithPreviewTarget,
        leafTypeNames: Set<String>,
        strict: Boolean,
        logger: ErrorTrackingLogger,
        manifestSink: UnsupportedManifestSink,
    ): List<PreviewTypeRef> {
        val supportedTypes = mutableListOf<PreviewTypeRef>()
        for (type in target.types.distinctBy { candidate -> candidate.name }) {
            if (type.name in leafTypeNames) {
                supportedTypes += type
                continue
            }
            val message =
                "type '${type.name}' has no leaf entry in registry - " +
                    "add a registry entry annotated @PreviewDevice(${type.name}) with a direct @Preview, " +
                    "or list a built-in Preview<Device><Orientation>"
            if (strict) {
                logger.error(message, target.function)
            } else {
                logger.warn(message, target.function)
                manifestSink.recordUnsupportedPreviewType(
                    sourceFilePath = target.function.containingFile?.filePath.orEmpty(),
                    packageName = target.function.packageName.asString(),
                    functionName = target.function.simpleName.asString(),
                    typeName = type.name,
                    reason = message,
                )
            }
        }
        return supportedTypes
    }

    private fun isAndroidCompilation(resolver: Resolver): Boolean =
        resolver.getClassDeclarationByName(resolver.getKSNameFromString(ANDROID_CONTEXT_FQN)) != null
}

private const val ANDROID_CONTEXT_FQN = "android.content.Context"
