package com.previewkit.ksp.resolve

import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSType

internal fun previewTypeRefOf(value: Any?): PreviewTypeRef? = when (value) {
    is KSType -> value.declaration as? KSClassDeclaration
    is KSClassDeclaration -> value
    else -> null
}?.let { entryDeclaration -> PreviewTypeRef(name = entryDeclaration.simpleName.asString()) }
