package com.previewkit.ksp

import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.symbol.KSNode

internal class ErrorTrackingLogger(
    private val delegate: KSPLogger,
) : KSPLogger {

    private var errorReported = false

    val hasErrors: Boolean
        get() = errorReported

    override fun logging(message: String, symbol: KSNode?) {
        delegate.logging(message, symbol)
    }

    override fun info(message: String, symbol: KSNode?) {
        delegate.info(message, symbol)
    }

    override fun warn(message: String, symbol: KSNode?) {
        delegate.warn(message, symbol)
    }

    override fun error(message: String, symbol: KSNode?) {
        errorReported = true
        delegate.error(message, symbol)
    }

    override fun exception(e: Throwable) {
        delegate.exception(e)
    }
}
