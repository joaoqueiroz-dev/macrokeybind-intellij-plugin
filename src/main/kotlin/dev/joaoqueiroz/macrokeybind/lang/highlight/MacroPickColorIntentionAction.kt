package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.codeInsight.intention.PsiElementBaseIntentionAction
import com.intellij.codeInsight.intention.preview.IntentionPreviewInfo
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile

class MacroPickColorIntentionAction : PsiElementBaseIntentionAction(), DumbAware {

    override fun getFamilyName(): String = "MacroKeybind"

    override fun startInWriteAction(): Boolean = false

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY

    override fun isAvailable(project: Project, editor: Editor, element: PsiElement): Boolean {
        val file = element.containingFile
        if (file !is MacroFile) return false

        val match = MinecraftColorPicker.findColorCodeAtOffset(file, editor.caretModel.offset)
        if (match != null) {
            text = "Change Minecraft color '${match.sigil}${match.code}' (${match.spec.name})..."
            return true
        }

        if (MinecraftColorPicker.isColorContext(element)) {
            text = "Insert Minecraft color code..."
            return true
        }

        return false
    }

    override fun invoke(project: Project, editor: Editor, element: PsiElement) {
        val file = element.containingFile ?: return
        val offset = editor.caretModel.offset
        val match = MinecraftColorPicker.findColorCodeAtOffset(file, offset)
        if (match != null) {
            MinecraftColorPicker.showColorPicker(project, editor, match.range, match.sigil, match.spec)
        } else {
            MinecraftColorPicker.showColorPicker(project, editor, TextRange(offset, offset), '&')
        }
    }
}
