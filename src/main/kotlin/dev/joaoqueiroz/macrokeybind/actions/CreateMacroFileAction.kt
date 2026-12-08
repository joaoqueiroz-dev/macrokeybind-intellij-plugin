package dev.joaoqueiroz.macrokeybind.actions

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.actions.CreateFileFromTemplateDialog
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFile
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.MacroTxtEditorListener
import dev.joaoqueiroz.macrokeybind.lang.MacroTxtFileTypeOverrider

class CreateMacroFileAction :
    CreateFileFromTemplateAction(
        "MacroKeybind Script",
        "Create a new Minecraft Macro/Keybind Mod (.txt / .mkb) script",
        MacroIcons.FILE
    ),
    DumbAware {

    override fun buildDialog(
        project: Project,
        directory: PsiDirectory,
        builder: CreateFileFromTemplateDialog.Builder
    ) {
        builder
            .setTitle("New MacroKeybind Script")
            .addKind("Macro script (.txt)", MacroIcons.FILE, "MacroKeybind Script.txt")
            .addKind("Toggle loop macro (.txt)", MacroIcons.FILE, "MacroKeybind Toggle Loop.txt")
            .addKind("Chat event macro (.txt)", MacroIcons.FILE, "MacroKeybind Chat Event.txt")
            .addKind("Macro script (.mkb)", MacroIcons.FILE, "MacroKeybind Script.mkb")
    }

    override fun createFile(name: String, templateName: String, dir: PsiDirectory): PsiFile? {
        if (!templateName.endsWith(".txt", ignoreCase = true)) {
            return super.createFile(name, templateName, dir)
        }
        val fileName = if (name.endsWith(".txt", ignoreCase = true)) name else "$name.txt"
        val targetPath = "${dir.virtualFile.path.replace('\\', '/')}/$fileName"
        MacroTxtFileTypeOverrider.creatingPaths.add(targetPath)
        return try {
            super.createFile(name, templateName, dir)
        } finally {
            MacroTxtFileTypeOverrider.creatingPaths.remove(targetPath)
        }
    }

    override fun postProcess(createdElement: PsiFile, templateName: String?, customProperties: Map<String, String>?) {
        super.postProcess(createdElement, templateName, customProperties)
        val vFile = createdElement.virtualFile ?: return
        if (vFile.name.endsWith(".txt", ignoreCase = true)) {
            MacroTxtEditorListener.refreshTxtFile(createdElement.project, vFile)
        }
    }

    override fun getActionName(directory: PsiDirectory?, newName: String, templateName: String?): String =
        "Create MacroKeybind Script $newName"
}
