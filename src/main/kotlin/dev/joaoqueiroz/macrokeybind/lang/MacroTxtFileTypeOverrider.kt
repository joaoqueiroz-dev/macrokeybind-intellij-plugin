package dev.joaoqueiroz.macrokeybind.lang

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Document
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.impl.FileTypeOverrider
import com.intellij.openapi.vfs.VirtualFile
import dev.joaoqueiroz.macrokeybind.settings.MacroTxtAssociationSettings
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

class MacroTxtFileTypeOverrider : FileTypeOverrider {

    override fun getOverriddenFileType(file: VirtualFile): FileType? {
        if (inProgress.get()) return null

        inProgress.set(true)
        try {
            return resolveFileType(file, FileDocumentManager.getInstance().getCachedDocument(file))
        } finally {
            inProgress.set(false)
        }
    }

    companion object {
        private const val SCRIPT_OPENER = "\$\${"
        private const val SNIFF_LIMIT_BYTES = 4096
        private val inProgress: ThreadLocal<Boolean> = ThreadLocal.withInitial { false }
        val creatingPaths: MutableSet<String> = ConcurrentHashMap.newKeySet()

        fun resolveFileType(file: VirtualFile, cachedDoc: Document? = null): FileType? {
            if (file.isDirectory || !file.name.endsWith(".txt", ignoreCase = true)) {
                return null
            }
            val app = ApplicationManager.getApplication() ?: return null
            if (app.isDisposed) return null
            val settings = MacroTxtAssociationSettings.getInstance()
            val path = file.path.replace('\\', '/')

            if (settings.isExcluded(path)) return null
            if (path in creatingPaths) return MacroFileType.INSTANCE
            if (settings.isForcedMacro(path)) return MacroFileType.INSTANCE
            if (!settings.autoDetectTxt) return null

            if (isInsideMacrosFolder(path)) {
                return MacroFileType.INSTANCE
            }
            if (containsScriptOpener(file, cachedDoc)) {
                return MacroFileType.INSTANCE
            }
            return null
        }

        private fun isInsideMacrosFolder(normalizedPath: String): Boolean {
            val lastSlash = normalizedPath.lastIndexOf('/')
            if (lastSlash <= 0) return false
            val parentPath = normalizedPath.substring(0, lastSlash)
            return parentPath.split('/').any { it.equals("macros", ignoreCase = true) }
        }

        private fun containsScriptOpener(file: VirtualFile, cachedDoc: Document?): Boolean {
            if (cachedDoc != null) {
                val limit = minOf(SNIFF_LIMIT_BYTES, cachedDoc.textLength)
                return cachedDoc.charsSequence.subSequence(0, limit).contains(SCRIPT_OPENER)
            }
            if (!file.isValid) return false
            return try {
                val bytes = file.inputStream.use { stream ->
                    val buf = ByteArray(SNIFF_LIMIT_BYTES)
                    val read = stream.read(buf)
                    if (read <= 0) return false
                    buf.copyOf(read)
                }
                for (b in bytes) {
                    if (b.toInt() == 0) return false
                }
                String(bytes, StandardCharsets.UTF_8).contains(SCRIPT_OPENER)
            } catch (_: Exception) {
                false
            }
        }
    }
}
