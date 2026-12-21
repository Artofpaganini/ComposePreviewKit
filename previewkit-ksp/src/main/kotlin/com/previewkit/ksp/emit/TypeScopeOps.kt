package com.previewkit.ksp.emit

internal fun TypeScope.nested(fqn: String): TypeScope =
    copy(depth = depth + 1, visited = visited + fqn)

internal fun TypeScope.flat(): TypeScope =
    copy(inComposableContext = false)
