package com.previewkit.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.KSFunctionDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import java.io.File
import java.io.OutputStream

private const val KOTLIN_SOURCE_EXTENSION = "kt"
private const val STAGED_KOTLIN_EXTENSION = "previewkit"
private const val ROUND_MARKER_EXTENSION = "complete"
private const val STAGING_DIR_PREFIX = "previewkit/staging"
private const val STAGED_KOTLIN_DIR = "kotlin"
private const val ROUNDS_DIR_PREFIX = "previewkit/rounds"

internal class PreviewKitOutputRouter(
    private val delegate: CodeGenerator,
    private val stagingEnabled: Boolean,
    private val round: String,
) : CodeGenerator {

    override fun createNewFile(
        dependencies: Dependencies,
        packageName: String,
        fileName: String,
        extensionName: String,
    ): OutputStream {
        if (stagingEnabled && extensionName == KOTLIN_SOURCE_EXTENSION) {
            return delegate.createNewFileByPath(
                dependencies = dependencies,
                path = stagedKotlinPath(packageName, fileName),
                extensionName = STAGED_KOTLIN_EXTENSION,
            )
        }
        return delegate.createNewFile(
            dependencies = dependencies,
            packageName = packageName,
            fileName = fileName,
            extensionName = extensionName,
        )
    }

    override fun createNewFileByPath(
        dependencies: Dependencies,
        path: String,
        extensionName: String,
    ): OutputStream = delegate.createNewFileByPath(dependencies, path, extensionName)

    override fun associate(
        sources: List<KSFile>,
        packageName: String,
        fileName: String,
        extensionName: String,
    ): Unit = delegate.associate(sources, packageName, fileName, extensionName)

    override fun associateByPath(
        sources: List<KSFile>,
        path: String,
        extensionName: String,
    ): Unit = delegate.associateByPath(sources, path, extensionName)

    override fun associateWithClasses(
        classes: List<KSClassDeclaration>,
        packageName: String,
        fileName: String,
        extensionName: String,
    ): Unit = delegate.associateWithClasses(classes, packageName, fileName, extensionName)

    override fun associateWithFunctions(
        functions: List<KSFunctionDeclaration>,
        packageName: String,
        fileName: String,
        extensionName: String,
    ): Unit = delegate.associateWithFunctions(functions, packageName, fileName, extensionName)

    override fun associateWithProperties(
        properties: List<KSPropertyDeclaration>,
        packageName: String,
        fileName: String,
        extensionName: String,
    ): Unit = delegate.associateWithProperties(properties, packageName, fileName, extensionName)

    override val generatedFile: Collection<File>
        get() = delegate.generatedFile

    internal fun writeRoundMarker(hasErrors: Boolean) {
        writeRoundFile(fileName = round, extension = ROUND_MARKER_EXTENSION, hasErrors = hasErrors, content = round)
    }

    internal fun writeRoundFlag(flag: String, hasErrors: Boolean) {
        writeRoundFile(fileName = round, extension = flag, hasErrors = hasErrors, content = flag)
    }

    private fun writeRoundFile(fileName: String, extension: String, hasErrors: Boolean, content: String) {
        if (!stagingEnabled || hasErrors) return
        val outputStream = delegate.createNewFileByPath(
            dependencies = Dependencies.ALL_FILES,
            path = "$ROUNDS_DIR_PREFIX/$fileName",
            extensionName = extension,
        )
        outputStream.bufferedWriter(Charsets.UTF_8).use { writer -> writer.write(content) }
    }

    private fun stagedKotlinPath(packageName: String, fileName: String): String {
        val packageDirs = when (packageName) {
            "" -> ""
            else -> packageName.split(".").joinToString(separator = "/") + "/"
        }
        return "$STAGING_DIR_PREFIX/$round/$STAGED_KOTLIN_DIR/$packageDirs$fileName.$KOTLIN_SOURCE_EXTENSION"
    }
}
