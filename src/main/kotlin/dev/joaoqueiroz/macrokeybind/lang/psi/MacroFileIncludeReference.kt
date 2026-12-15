package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.openapi.roots.ProjectRootManager
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.PsiManager
import com.intellij.psi.PsiReferenceBase
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType

object MacroIncludeResolver {

    fun findMacrosRoot(file: VirtualFile?): VirtualFile? {
        var dir = file?.parent
        while (dir != null) {
            if (dir.name.equals("macros", ignoreCase = true)) return dir
            dir = dir.parent
        }
        return null
    }

    fun resolveVirtualFile(fromFile: PsiFile, rawPath: String): VirtualFile? {
        val normalized = rawPath.trim().replace('\\', '/').trimStart('/')
        if (normalized.isEmpty()) return null

        val lastSegment = normalized.substringAfterLast('/')
        val candidates = if ('.' in lastSegment) {
            listOf(normalized)
        } else {
            listOf(normalized, "$normalized.txt", "$normalized.mkb")
        }

        val currentVFile = fromFile.virtualFile ?: fromFile.originalFile.virtualFile
        val searchRoots = linkedSetOf<VirtualFile>()
        currentVFile?.parent?.let { searchRoots.add(it) }
        findMacrosRoot(currentVFile)?.let { searchRoots.add(it) }

        val project = fromFile.project
        if (!project.isDisposed) {
            for (contentRoot in ProjectRootManager.getInstance(project).contentRoots) {
                searchRoots.add(contentRoot)
                contentRoot.findChild("macros")?.takeIf { it.isDirectory }?.let { searchRoots.add(it) }
            }
        }

        for (root in searchRoots) {
            for (rel in candidates) {
                val found = root.findFileByRelativePath(rel)
                if (found != null && !found.isDirectory && found.isValid) {
                    return found
                }
            }
        }
        return null
    }

    fun collectCandidatePaths(fromFile: PsiFile): List<String> {
        val currentVFile = fromFile.virtualFile ?: fromFile.originalFile.virtualFile
        val baseDirs = linkedSetOf<VirtualFile>()
        currentVFile?.parent?.let { baseDirs.add(it) }
        findMacrosRoot(currentVFile)?.let { baseDirs.add(it) }

        val paths = linkedSetOf<String>()
        for (base in baseDirs) {
            collectFilesUnder(base, currentVFile, paths)
        }
        return paths.sorted()
    }

    private fun collectFilesUnder(
        baseDir: VirtualFile,
        selfFile: VirtualFile?,
        out: MutableSet<String>
    ) {
        fun walk(dir: VirtualFile, depth: Int) {
            if (depth > 4) return
            for (child in dir.children) {
                if (child.isDirectory) {
                    if (!child.name.startsWith(".")) {
                        walk(child, depth + 1)
                    }
                } else if (child != selfFile && isSupportedMacroExtension(child.name)) {
                    VfsUtilCore.getRelativePath(child, baseDir, '/')?.let { out.add(it) }
                }
            }
        }
        walk(baseDir, 0)
    }

    private fun isSupportedMacroExtension(name: String): Boolean =
        name.endsWith(".txt", ignoreCase = true) || name.endsWith(".mkb", ignoreCase = true)
}

class MacroFileIncludeReference(
    element: MacroFileInclude,
    rangeInElement: TextRange
) : PsiReferenceBase<MacroFileInclude>(element, rangeInElement, false) {

    override fun resolve(): PsiElement? {
        val path = myElement.includePath ?: return null
        val vFile = MacroIncludeResolver.resolveVirtualFile(myElement.containingFile, path) ?: return null
        return PsiManager.getInstance(myElement.project).findFile(vFile)
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        val currentPath = myElement.includePath ?: return myElement
        val normalized = currentPath.replace('\\', '/')
        val slashIdx = normalized.lastIndexOf('/')
        val updatedPath = if (slashIdx >= 0) {
            normalized.substring(0, slashIdx + 1) + newElementName
        } else {
            newElementName
        }

        val dummyFile = PsiFileFactory.getInstance(myElement.project).createFileFromText(
            "rename_include.mkb",
            MacroFileType.INSTANCE,
            "\$\$<$updatedPath>"
        )
        val replacement = dummyFile.firstChild
        if (replacement is MacroFileInclude) {
            return myElement.replace(replacement)
        }
        return myElement
    }
}
