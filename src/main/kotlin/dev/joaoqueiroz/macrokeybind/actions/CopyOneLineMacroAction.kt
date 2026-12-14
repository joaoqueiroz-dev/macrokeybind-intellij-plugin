package dev.joaoqueiroz.macrokeybind.actions

import com.intellij.codeInsight.hint.HintManager
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.DumbAware
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroMinifier
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import java.awt.datatransfer.StringSelection

class CopyOneLineMacroAction : AnAction(), DumbAware {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
        val vFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        val isMacro = psiFile is MacroFile || vFile?.fileType == MacroFileType.INSTANCE
        e.presentation.isEnabledAndVisible = editor != null && isMacro
        e.presentation.icon = MacroIcons.FILE
    }

    override fun actionPerformed(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val source = editor.selectionModel.selectedText?.takeIf { it.isNotBlank() } ?: editor.document.text
        val minified = MacroMinifier.minify(source)
        if (minified.isEmpty()) {
            HintManager.getInstance().showErrorHint(editor, "Nothing to copy: macro is empty")
            return
        }
        CopyPasteManager.getInstance().setContents(StringSelection(minified))
        HintManager.getInstance().showInformationHint(editor, "Copied one-line macro (${minified.length} chars)")
    }
}
