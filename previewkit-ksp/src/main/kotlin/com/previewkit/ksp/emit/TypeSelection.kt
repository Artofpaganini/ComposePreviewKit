package com.previewkit.ksp.emit

import com.previewkit.ksp.resolve.PreviewAnnotationRef
import com.previewkit.ksp.resolve.PreviewTypeRef

internal fun collectLeafTypeNames(catalog: List<PreviewAnnotationRef>): Set<String> =
    catalog.mapNotNull { ref -> ref.previewType?.name }.toSet()

internal fun selectCatalogEntries(
    catalog: List<PreviewAnnotationRef>,
    requestedTypes: List<PreviewTypeRef>,
): List<PreviewAnnotationRef> {
    if (requestedTypes.isEmpty()) return catalog
    val requestedNames = requestedTypes.map { type -> type.name }.toSet()
    return catalog
        .filter { ref -> ref.previewType?.let { type -> type.name in requestedNames } == true }
        .distinctBy { ref -> ref.fqn }
}
