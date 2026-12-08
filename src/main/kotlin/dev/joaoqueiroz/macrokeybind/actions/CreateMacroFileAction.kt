package dev.joaoqueiroz.macrokeybind.actions

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.actions.CreateFileFromTemplateDialog
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDirectory
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons

class CreateMacroFileAction :
    CreateFileFromTemplateAction(
        "MacroKeybind Script",
        "Create a new Minecraft Macro/Keybind Mod (.mkb) script",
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
            .addKind("Macro script", MacroIcons.FILE, "MacroKeybind Script.mkb")
            .addKind("Toggle loop macro", MacroIcons.FILE, "MacroKeybind Toggle Loop.mkb")
            .addKind("Chat event macro", MacroIcons.FILE, "MacroKeybind Chat Event.mkb")
    }

    override fun getActionName(directory: PsiDirectory?, newName: String, templateName: String?): String =
        "Create MacroKeybind Script $newName"
}
