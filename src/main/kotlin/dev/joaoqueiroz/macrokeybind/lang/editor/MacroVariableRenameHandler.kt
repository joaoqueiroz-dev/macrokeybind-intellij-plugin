package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.InputValidator
import com.intellij.openapi.ui.Messages
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.refactoring.rename.RenameHandler
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile

class MacroVariableRenameHandler : RenameHandler, DumbAware {

    override fun isAvailableOnDataContext(dataContext: DataContext): Boolean {
        val file = dataContext.getData(CommonDataKeys.PSI_FILE) as? MacroFile ?: return false
        val editor = dataContext.getData(CommonDataKeys.EDITOR) ?: return false
        return MacroVariableSupport.findVariableAtOffset(file, editor.caretModel.offset) != null
    }

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?, dataContext: DataContext?) {
        val activeEditor = editor ?: dataContext?.getData(CommonDataKeys.EDITOR) ?: return
        val activeFile = (file ?: dataContext?.getData(CommonDataKeys.PSI_FILE)) as? MacroFile ?: return
        val occ = MacroVariableSupport.findVariableAtOffset(activeFile, activeEditor.caretModel.offset) ?: return

        val validator = object : InputValidator {
            override fun checkInput(inputString: String): Boolean =
                MacroVariableSupport.normalizeNewName(occ.name, inputString) != null

            override fun canClose(inputString: String): Boolean = checkInput(inputString)
        }

        val input = Messages.showInputDialog(
            project,
            "Rename variable '${occ.name}' and all its occurrences in this file:",
            "Rename Macro Variable",
            MacroIcons.FILE,
            occ.name,
            validator
        ) ?: return

        MacroVariableSupport.renameVariable(project, activeEditor.document, activeFile, occ.name, input)
    }

    override fun invoke(project: Project, elements: Array<out PsiElement>, dataContext: DataContext?) {
        val editor = dataContext?.getData(CommonDataKeys.EDITOR)
        val file = dataContext?.getData(CommonDataKeys.PSI_FILE) ?: elements.firstOrNull()?.containingFile
        invoke(project, editor, file, dataContext)
    }
}
