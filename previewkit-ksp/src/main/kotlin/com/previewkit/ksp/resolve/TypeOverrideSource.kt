package com.previewkit.ksp.resolve

import com.google.devtools.ksp.processing.KSPLogger
import com.previewkit.config.ProviderContext
import com.previewkit.config.TypeMockProvider
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.MemberName
import java.util.ServiceLoader

private const val FQN_COLOR = "androidx.compose.ui.graphics.Color"
private const val FQN_DP = "androidx.compose.ui.unit.Dp"
private const val FQN_TEXT_UNIT = "androidx.compose.ui.unit.TextUnit"
private const val FQN_SHAPE = "androidx.compose.ui.graphics.Shape"
private const val FQN_BRUSH = "androidx.compose.ui.graphics.Brush"
private const val FQN_PAINTER = "androidx.compose.ui.graphics.painter.Painter"
private const val FQN_IMAGE_VECTOR = "androidx.compose.ui.graphics.vector.ImageVector"
private const val FQN_COLOR_PAINTER = "androidx.compose.ui.graphics.painter.ColorPainter"
private const val FQN_INT = "kotlin.Int"
private const val FQN_ANDROID_R = "android.R"
private const val FQN_DRAWABLE_RES = "androidx.annotation.DrawableRes"
private const val FQN_STRING_RES = "androidx.annotation.StringRes"
private const val FQN_COLOR_RES = "androidx.annotation.ColorRes"
private const val ANDROIDX_ANNOTATION_PACKAGE = "androidx.annotation."
private const val RES_ANNOTATION_SUFFIX = "Res"
private const val ANDROIDX_ANNOTATION_SIMPLE_DRAWABLE_RES = "DrawableRes"
private const val ANDROIDX_ANNOTATION_SIMPLE_STRING_RES = "StringRes"
private const val ANDROIDX_ANNOTATION_SIMPLE_COLOR_RES = "ColorRes"
private val SUPPORTED_RES_SIMPLE_NAMES = setOf(
    ANDROIDX_ANNOTATION_SIMPLE_DRAWABLE_RES,
    ANDROIDX_ANNOTATION_SIMPLE_STRING_RES,
    ANDROIDX_ANNOTATION_SIMPLE_COLOR_RES,
)
private const val KSP_ARG_FACTORIES = "previewMock.factories"
private const val FACTORY_ENTRY_SEPARATOR = ","
private const val FACTORY_KV_SEPARATOR = ":"
private const val PREVIEW_SIZE_VALUE = 16
private const val PREVIEW_ICON_NAME = "PreviewKitIcon"
private const val PREVIEW_ICON_SIZE = 24
private const val PREVIEW_ICON_PEAK_X = 12
private const val PREVIEW_ICON_PEAK_Y = 4
private const val PREVIEW_ICON_BOTTOM_RIGHT_X = 20
private const val PREVIEW_ICON_BOTTOM_Y = 20
private const val PREVIEW_ICON_BOTTOM_LEFT_X = 4
private val COLOR_CLASS = ClassName("androidx.compose.ui.graphics", "Color")
private val COLOR_PAINTER_CLASS = ClassName("androidx.compose.ui.graphics.painter", "ColorPainter")
private val IMAGE_VECTOR_BUILDER_CLASS = ClassName("androidx.compose.ui.graphics.vector", "ImageVector", "Builder")
private val SOLID_COLOR_CLASS = ClassName("androidx.compose.ui.graphics", "SolidColor")
private val DP_MEMBER = MemberName("androidx.compose.ui.unit", "dp")
private val PATH_MEMBER = MemberName("androidx.compose.ui.graphics.vector", "path")
private val ANDROID_R_CLASS = ClassName("android", "R")
private val ANDROID_R_DRAWABLE_CODE = CodeBlock.of("%T.drawable.ic_delete", ANDROID_R_CLASS)
private val ANDROID_R_STRING_CODE = CodeBlock.of("%T.string.ok", ANDROID_R_CLASS)
private val ANDROID_R_COLOR_CODE = CodeBlock.of("%T.color.holo_blue_bright", ANDROID_R_CLASS)

internal const val MOCK_REGISTRATION_RECIPE =
    "Register a mock: previewToolkit { typeFactory(\"<fqn>\", \"<functionFqn>\") } " +
        "or TypeMockProvider (META-INF/services/com.previewkit.config.TypeMockProvider)"

/**
 * Источник override-значений для конкретных типов при построении аргументов.
 *
 * Цепочка (chain-of-responsibility):
 * 1. SPI TypeMockProvider (зарегистрированные проектом через ServiceLoader)
 * 2. ksp-arg фабрики (escape hatch через previewMock.factories)
 * 3. Встроенные типы (Color, Dp, TextUnit, Shape, Brush, Painter, ImageVector,
 *    Int с @DrawableRes/@StringRes/@ColorRes)
 *
 * Явные фабрики проекта бьют встроенные подстановки. Android-ресурс-плейсхолдеры
 * (android.R.*) эмитятся только если android.R разрешается в текущей компиляции;
 * иначе цепочка проваливается дальше (scalar Int или Unsupported).
 */
internal class TypeOverrideSource(
    kspArgs: Map<String, String>,
    private val logger: KSPLogger,
    private val canResolveClass: (String) -> Boolean,
) {
    private val typeMockProviders: List<TypeMockProvider> =
        ServiceLoader.load(TypeMockProvider::class.java, TypeMockProvider::class.java.classLoader)
            .toList()
            .also { providers ->
                if (providers.isNotEmpty()) {
                    logger.info(
                        "PreviewKit: SPI TypeMockProvider(s): " +
                            providers.joinToString(separator = ", ") { provider -> provider::class.java.name },
                    )
                }
            }

    private val kspArgFactories: Map<String, CodeBlock> = parseKspArgFactories(kspArgs)

    internal fun buildForType(typeFqn: String, context: ProviderContext): CodeBlock? {
        for (provider in typeMockProviders) {
            val result = provider.mockCall(typeFqn, context)
            if (result != null) return result
        }

        kspArgFactories[typeFqn]?.let { factory -> return factory }

        return buildBuiltInCompose(typeFqn, context)
    }

    internal fun unsupportedIntReason(context: ProviderContext): String? =
        context.parameterAnnotationFqns
            .firstOrNull { annotationFqn -> isUnrecognizedResAnnotation(annotationFqn) }
            ?.let { annotationFqn ->
                "Int with resource annotation '$annotationFqn' is unsupported " +
                    "(supported: @DrawableRes, @StringRes, @ColorRes). " + MOCK_REGISTRATION_RECIPE
            }

    private fun buildBuiltInCompose(fqn: String, context: ProviderContext): CodeBlock? = when (fqn) {
        FQN_COLOR -> CodeBlock.of(
            "%T.Magenta",
            COLOR_CLASS,
        )
        FQN_DP -> CodeBlock.of(
            "%L.%M",
            PREVIEW_SIZE_VALUE,
            DP_MEMBER,
        )
        FQN_TEXT_UNIT -> CodeBlock.of(
            "%L.%M",
            PREVIEW_SIZE_VALUE,
            MemberName("androidx.compose.ui.unit", "sp"),
        )
        FQN_SHAPE -> CodeBlock.of(
            "%T",
            ClassName("androidx.compose.ui.graphics", "RectangleShape"),
        )
        FQN_BRUSH -> CodeBlock.of(
            "%T(%T.Magenta)",
            SOLID_COLOR_CLASS,
            COLOR_CLASS,
        )
        FQN_PAINTER -> buildPainterBuiltIn()
        FQN_IMAGE_VECTOR -> buildPreviewIconCode()
        FQN_INT -> buildAndroidResIdCode(context)
        else -> null
    }

    private fun buildPainterBuiltIn(): CodeBlock? =
        if (canResolveClass(FQN_COLOR_PAINTER)) {
            CodeBlock.of("%T(%T.Magenta)", COLOR_PAINTER_CLASS, COLOR_CLASS)
        } else {
            null
        }

    private fun buildAndroidResIdCode(context: ProviderContext): CodeBlock? {
        val annotationFqns = context.parameterAnnotationFqns
        val resCode = when {
            FQN_DRAWABLE_RES in annotationFqns -> ANDROID_R_DRAWABLE_CODE
            FQN_STRING_RES in annotationFqns -> ANDROID_R_STRING_CODE
            FQN_COLOR_RES in annotationFqns -> ANDROID_R_COLOR_CODE
            else -> null
        } ?: return null
        return if (canResolveClass(FQN_ANDROID_R)) resCode else null
    }

    private fun isUnrecognizedResAnnotation(annotationFqn: String): Boolean {
        if (!annotationFqn.startsWith(ANDROIDX_ANNOTATION_PACKAGE)) return false
        val simpleName = annotationFqn.removePrefix(ANDROIDX_ANNOTATION_PACKAGE)
        return simpleName.endsWith(RES_ANNOTATION_SUFFIX) && simpleName !in SUPPORTED_RES_SIMPLE_NAMES
    }

    private fun buildPreviewIconCode(): CodeBlock = CodeBlock.builder()
        .add("%T(\n", IMAGE_VECTOR_BUILDER_CLASS)
        .indent()
        .add("name = %S,\n", PREVIEW_ICON_NAME)
        .add("defaultWidth = %L.%M,\n", PREVIEW_ICON_SIZE, DP_MEMBER)
        .add("defaultHeight = %L.%M,\n", PREVIEW_ICON_SIZE, DP_MEMBER)
        .add("viewportWidth = %Lf,\n", PREVIEW_ICON_SIZE)
        .add("viewportHeight = %Lf,\n", PREVIEW_ICON_SIZE)
        .unindent()
        .add(").apply {\n")
        .indent()
        .add("%M(\n", PATH_MEMBER)
        .indent()
        .add("fill = %T(%T.Black),\n", SOLID_COLOR_CLASS, COLOR_CLASS)
        .unindent()
        .add(") {\n")
        .indent()
        .add("moveTo(%Lf, %Lf)\n", PREVIEW_ICON_PEAK_X, PREVIEW_ICON_PEAK_Y)
        .add("lineTo(%Lf, %Lf)\n", PREVIEW_ICON_BOTTOM_RIGHT_X, PREVIEW_ICON_BOTTOM_Y)
        .add("lineTo(%Lf, %Lf)\n", PREVIEW_ICON_BOTTOM_LEFT_X, PREVIEW_ICON_BOTTOM_Y)
        .add("close()\n")
        .unindent()
        .add("}\n")
        .unindent()
        .add("}.build()")
        .build()

    private fun parseKspArgFactories(kspArgs: Map<String, String>): Map<String, CodeBlock> {
        val arg = kspArgs[KSP_ARG_FACTORIES] ?: return emptyMap()
        return arg.split(FACTORY_ENTRY_SEPARATOR)
            .mapNotNull { entry -> parseFactoryEntry(entry.trim()) }
            .toMap()
    }

    private fun parseFactoryEntry(entry: String): Pair<String, CodeBlock>? {
        val parts = entry.split(FACTORY_KV_SEPARATOR)
        if (parts.size != 2) {
            logger.warn("PreviewKit: invalid factory entry '$entry', expected TypeFQN:FactoryFQN")
            return null
        }
        val typeFqn = parts[0].trim()
        val factoryFqn = parts[1].trim()
        val lastDot = factoryFqn.lastIndexOf('.')
        if (lastDot < 0) {
            logger.warn("PreviewKit: factory FQN '$factoryFqn' must be fully qualified (package.name)")
            return null
        }
        val factoryPackage = factoryFqn.substring(0, lastDot)
        val factoryName = factoryFqn.substring(lastDot + 1)
        val code = CodeBlock.of("%M()", MemberName(factoryPackage, factoryName))
        logger.logging("PreviewKit: registered ksp-arg factory $typeFqn -> $factoryFqn")
        return typeFqn to code
    }
}
