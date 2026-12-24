package com.previewkit.ksp.resolve

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType

private const val PREVIEW_FQN = "androidx.compose.ui.tooling.preview.Preview"
private const val PREVIEW_SURFACE_FQN = "com.previewkit.annotation.PreviewSurface"
private const val PREVIEW_KIT_ANNOTATIONS_FQN = "com.previewkit.annotation.PreviewKitAnnotations"
private const val PREVIEW_DEVICE_FQN = "com.previewkit.annotation.PreviewDevice"
private const val MAX_DEPTH = 10

internal const val KSP_ARG_REGISTRY = "previewkit.registry"
internal const val BUILT_IN_ANNOTATIONS_FQN = "com.previewkit.annotation.BuiltInPreviewAnnotations"

internal class MultipreviewCatalog(
    private val logger: KSPLogger,
    private val resolver: Resolver,
    private val strict: Boolean,
) {

    var degraded: Boolean = false
        private set

    internal fun build(registryFqn: String): List<PreviewAnnotationRef> {
        val (registryDecl, registryAnn) = resolveRegistryFrom(registryFqn) ?: return emptyList()

        @Suppress("UNCHECKED_CAST")
        val annotationTypes = registryAnn.arguments
            .find { arg -> arg.name?.asString() == "value" }
            ?.value as? List<KSType> ?: emptyList()

        val refs = annotationTypes.mapNotNull { ksType ->
            val decl = ksType.declaration as? KSClassDeclaration ?: return@mapNotNull null
            buildRef(decl)
        }

        logger.warn("MultipreviewCatalog: catalog=${refs.size} from registry '$registryFqn'")
        return refs
    }

    private fun reportRegistryProblem(message: String, symbol: KSClassDeclaration? = null) {
        if (strict) {
            logger.error(message, symbol)
        } else {
            degraded = true
            logger.warn(message, symbol)
        }
    }

    private fun resolveRegistryFrom(registryFqn: String): Pair<KSClassDeclaration, KSAnnotation>? {
        val registryDecl = resolver.getClassDeclarationByName(resolver.getKSNameFromString(registryFqn))
        if (registryDecl == null) {
            reportRegistryProblem("MultipreviewCatalog: registry '$registryFqn' not found (getClassDeclarationByName returned null). Check the FQN in ksp-arg '$KSP_ARG_REGISTRY'.")
            return null
        }
        val registryAnn = registryDecl.annotations.find { ann ->
            ann.annotationType.resolve().declaration.qualifiedName?.asString() == PREVIEW_KIT_ANNOTATIONS_FQN
        }
        if (registryAnn == null) {
            reportRegistryProblem("MultipreviewCatalog: registry '$registryFqn' has no @PreviewKitAnnotations annotation.")
            return null
        }
        return registryDecl to registryAnn
    }

    private fun buildRef(decl: KSClassDeclaration): PreviewAnnotationRef? {
        val fqn = decl.qualifiedName?.asString() ?: return null
        val simpleName = decl.simpleName.asString()
        return resolveAnnotationRef(decl, fqn, simpleName)
    }

    private fun resolveAnnotationRef(decl: KSClassDeclaration, fqn: String, simpleName: String): PreviewAnnotationRef? {
        val surfaceAnn = decl.annotations.find { ann ->
            ann.annotationType.resolve().declaration.qualifiedName?.asString() == PREVIEW_SURFACE_FQN
        }
        if (surfaceAnn != null) {
            val boxFqn = surfaceAnn.arguments.find { arg -> arg.name?.asString() == "boxFqn" }?.value as? String ?: ""
            return PreviewAnnotationRef(fqn = fqn, simpleName = simpleName, isSurface = true, boxFqn = boxFqn, previewType = null)
        }
        val previewTypeRef = readPreviewDeviceMarker(decl, fqn)
        if (previewTypeRef != null) {
            if (!hasDirectPreview(decl)) {
                reportRegistryProblem(
                    "MultipreviewCatalog: registry entry '$fqn' has @PreviewDevice marker but no direct @Preview - fix the registry entry",
                    decl,
                )
                return null
            }
            return PreviewAnnotationRef(fqn = fqn, simpleName = simpleName, isSurface = false, boxFqn = "", previewType = previewTypeRef)
        }
        if (reachesPreview(decl, mutableSetOf(), 0)) {
            return PreviewAnnotationRef(fqn = fqn, simpleName = simpleName, isSurface = false, boxFqn = "", previewType = null)
        }
        logger.warn("MultipreviewCatalog: skipping '$fqn' — not a @PreviewSurface and does not reach @Preview transitively.")
        return null
    }

    private fun readPreviewDeviceMarker(decl: KSClassDeclaration, fqn: String): PreviewTypeRef? {
        val markerAnn = decl.annotations.find { ann ->
            ann.annotationType.resolve().declaration.qualifiedName?.asString() == PREVIEW_DEVICE_FQN
        } ?: return null
        val markerValue = markerAnn.arguments.find { arg -> arg.name?.asString() == "value" }?.value
        val previewTypeRef = previewTypeRefOf(markerValue)
        if (previewTypeRef == null) {
            reportRegistryProblem(
                "MultipreviewCatalog: registry entry '$fqn' has @PreviewDevice marker with unreadable value - fix the registry entry",
                decl,
            )
            return null
        }
        return previewTypeRef
    }

    private fun hasDirectPreview(decl: KSClassDeclaration): Boolean =
        decl.annotations.any { ann ->
            ann.annotationType.resolve().declaration.qualifiedName?.asString() == PREVIEW_FQN
        }

    private fun reachesPreview(decl: KSClassDeclaration, visited: MutableSet<String>, depth: Int): Boolean {
        val fqn = decl.qualifiedName?.asString()
        if (depth > MAX_DEPTH || fqn == null || !visited.add(fqn)) return false
        return decl.annotations.any { ann -> annotationReachesPreview(ann, visited, depth) }
    }

    private fun annotationReachesPreview(ann: KSAnnotation, visited: MutableSet<String>, depth: Int): Boolean {
        val metaDecl = ann.annotationType.resolve().declaration as? KSClassDeclaration ?: return false
        val metaFqn = metaDecl.qualifiedName?.asString() ?: return false
        return metaFqn == PREVIEW_FQN || reachesPreview(metaDecl, visited, depth + 1)
    }
}
