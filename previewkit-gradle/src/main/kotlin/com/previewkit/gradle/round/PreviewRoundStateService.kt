package com.previewkit.gradle.round

import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import java.util.concurrent.atomic.AtomicBoolean

internal abstract class PreviewRoundStateService : BuildService<BuildServiceParameters.None> {

    val androidRoundInGraph: AtomicBoolean = AtomicBoolean(false)

    val androidRoundSucceeded: AtomicBoolean = AtomicBoolean(false)

    val factoriesPublished: AtomicBoolean = AtomicBoolean(false)

    val wrappersPublished: AtomicBoolean = AtomicBoolean(false)
}
