package dev.joaoqueiroz.macrokeybind.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.DumbAware
import com.intellij.util.FileContentUtilCore
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.MacroTxtEditorListener
import dev.joaoqueiroz.macrokeybind.settings.MacroTxtAssociationSettings

class ToggleMacroTxtAction : AnAction(), DumbAware {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        if (file == null || file.isDirectory || !file.name.endsWith(".txt", ignoreCase = true)) {
            e.presentation.isEnabledAndVisible = false
            return
        }
        e.presentation.isEnabledAndVisible = true

        val isCurrentlyMacro = file.fileType == MacroFileType.INSTANCE
        e.presentation.icon = MacroIcons.FILE
        if (isCurrentlyMacro) {
            e.presentation.text = "Reset to Plain Text (.txt)"
            e.presentation.description = "Stop treating this .txt file as a MacroKeybind script"
        } else {
            e.presentation.text = "Treat as MacroKeybind Script"
            e.presentation.description = "Enable MacroKeybind syntax highlighting, autocomplete, and formatting for this .txt file"
        }
    }

    override fun actionPerformed(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        if (file.isDirectory || !file.name.endsWith(".txt", ignoreCase = true)) return

        val settings = MacroTxtAssociationSettings.getInstance()
        if (file.fileType == MacroFileType.INSTANCE) {
            settings.markAsPlainText(file.path)
        } else {
            settings.markAsMacro(file.path)
        }
        val project = e.project
        if (project != null) {
            MacroTxtEditorListener.refreshTxtFile(project, file)
        } else {
            FileContentUtilCore.reparseFiles(file)
        }
    }
}
