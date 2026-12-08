package dev.joaoqueiroz.macrokeybind.lang

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.highlighter.EditorHighlighterFactory
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiManager
import com.intellij.util.FileContentUtilCore
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import java.util.concurrent.ConcurrentHashMap

class MacroTxtEditorListener : EditorFactoryListener {

    private val disposables = ConcurrentHashMap<Editor, Disposable>()

    override fun editorCreated(event: EditorFactoryEvent) {
        val editor = event.editor
        val project = editor.project ?: return
        val doc = editor.document
        val vFile = FileDocumentManager.getInstance().getFile(doc) ?: return
        if (vFile.isDirectory || !vFile.name.endsWith(".txt", ignoreCase = true)) return

        val shouldBeMacro = MacroTxtFileTypeOverrider.resolveFileType(vFile, doc) == MacroFileType.INSTANCE
        val psiIsMacro = PsiDocumentManager.getInstance(project).getCachedPsiFile(doc) is MacroFile
        val cachedTypeIsMacro = vFile.fileType == MacroFileType.INSTANCE
        if (shouldBeMacro != psiIsMacro || shouldBeMacro != cachedTypeIsMacro) {
            scheduleRefresh(project, vFile)
        }

        val listenerDisposable = Disposer.newDisposable("MacroTxtEditorListener")
        disposables[editor] = listenerDisposable
        doc.addDocumentListener(
            object : DocumentListener {
                override fun documentChanged(e: DocumentEvent) {
                    if (project.isDisposed || !vFile.isValid) return
                    val expectedMacro = MacroTxtFileTypeOverrider.resolveFileType(vFile, doc) == MacroFileType.INSTANCE
                    val currentPsiIsMacro = PsiDocumentManager.getInstance(project).getCachedPsiFile(doc) is MacroFile
                    val currentTypeIsMacro = vFile.fileType == MacroFileType.INSTANCE
                    if (expectedMacro != currentPsiIsMacro || expectedMacro != currentTypeIsMacro) {
                        scheduleRefresh(project, vFile)
                    }
                }
            },
            listenerDisposable
        )
    }

    override fun editorReleased(event: EditorFactoryEvent) {
        disposables.remove(event.editor)?.let { Disposer.dispose(it) }
    }

    companion object {
        private val pendingPaths: MutableSet<String> = ConcurrentHashMap.newKeySet()

        fun scheduleRefresh(project: Project, vFile: VirtualFile) {
            if (project.isDisposed || !vFile.isValid) return
            val key = "${project.locationHash}:${vFile.path}"
            if (!pendingPaths.add(key)) return
            ApplicationManager.getApplication().invokeLater {
                pendingPaths.remove(key)
                refreshTxtFile(project, vFile)
            }
        }

        fun refreshTxtFile(project: Project, vFile: VirtualFile) {
            if (project.isDisposed || !vFile.isValid) return
            FileContentUtilCore.reparseFiles(vFile)

            val doc = FileDocumentManager.getInstance().getCachedDocument(vFile)
            if (doc != null) {
                val highlighterFactory = EditorHighlighterFactory.getInstance()
                for (ed in EditorFactory.getInstance().getEditors(doc, project)) {
                    if (!ed.isDisposed && ed is EditorEx) {
                        ed.highlighter = highlighterFactory.createEditorHighlighter(project, vFile)
                    }
                }
            }

            PsiManager.getInstance(project).findFile(vFile)?.let { psiFile ->
                DaemonCodeAnalyzer.getInstance(project).restart(psiFile, "MacroKeybind .txt file type updated")
            }
        }
    }
}
