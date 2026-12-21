package com.previewkit.idea.util

import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.module.ModuleUtilCore
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ModuleRootManager
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiManager
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction
import java.nio.file.Path

internal object GeneratedPreviewChecker {

    private const val GENERATED_ROOT: String = "build/generated/ksp/android/androidMain/kotlin"
    private const val FILE_SUFFIX: String = "Preview.kt"

    fun expectedPaths(project: Project, files: Array<VirtualFile>): Map<String, List<Path>> {
        return ReadAction.compute<Map<String, List<Path>>, RuntimeException> {
            collectExpectedPaths(project, files)
        }
    }

    fun hasGeneratedFiles(buildRootPath: String, expectedPaths: List<Path>): Boolean {
        refreshGeneratedRoot(buildRootPath)
        refreshGeneratedFiles(expectedPaths)
        return expectedPaths.any { expectedPath -> expectedPath.toFile().isFile }
    }

    private fun collectExpectedPaths(project: Project, files: Array<VirtualFile>): Map<String, List<Path>> {
        val ktFiles = files.flatMap { file -> ktFilesOf(project, file) }
        val pathsByRoot = linkedMapOf<String, MutableList<Path>>()
        for (ktFile in ktFiles) {
            val virtualFile = ktFile.virtualFile ?: continue
            val buildRootPath = GradleModuleLocator.buildRootFor(project, virtualFile) ?: continue
            val module = ModuleUtilCore.findModuleForPsiElement(ktFile) ?: continue
            val annotationShortNames = WithPreviewMatcher.annotationShortNames(ktFile)
            val packagePath = ktFile.packageFqName.asString().replace('.', '/')
            val functions = PsiTreeUtil.findChildrenOfType(ktFile, KtNamedFunction::class.java)
            for (function in functions) {
                if (!WithPreviewMatcher.isAnnotated(function, annotationShortNames)) continue
                val functionName = function.name ?: continue
                val relativePath = relativePathOf(packagePath, functionName)
                for (contentRoot in ModuleRootManager.getInstance(module).contentRoots) {
                    val rootPaths = pathsByRoot.getOrPut(buildRootPath) { mutableListOf() }
                    rootPaths.add(Path.of(contentRoot.path, GENERATED_ROOT, relativePath))
                }
            }
        }
        return pathsByRoot.mapValues { (_, paths) -> paths.distinct() }
    }

    private fun ktFilesOf(project: Project, file: VirtualFile): List<KtFile> {
        val psiFile = PsiManager.getInstance(project).findFile(file) ?: return emptyList()
        val directory = psiFile as? PsiDirectory
        return directory?.let { found -> directoryContent(found) } ?: listOfNotNull(psiFile as? KtFile)
    }

    private fun directoryContent(directory: PsiDirectory): List<KtFile> {
        val ktFiles = directory.files.filterIsInstance<KtFile>()
        val nested = directory.subdirectories.flatMap { subdirectory -> directoryContent(subdirectory) }
        return ktFiles + nested
    }

    private fun relativePathOf(packagePath: String, functionName: String): String {
        return if (packagePath.isEmpty()) {
            "$functionName$FILE_SUFFIX"
        } else {
            "$packagePath/$functionName$FILE_SUFFIX"
        }
    }

    private fun refreshGeneratedRoot(buildRootPath: String) {
        val generatedRootPath = Path.of(buildRootPath, GENERATED_ROOT)
        val generatedRoot = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(generatedRootPath) ?: return
        generatedRoot.refresh(false, true)
    }

    private fun refreshGeneratedFiles(expectedPaths: List<Path>) {
        for (expectedPath in expectedPaths) {
            LocalFileSystem.getInstance().refreshAndFindFileByNioFile(expectedPath)
        }
    }
}
