package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.codeInsight.intention.IntentionAction
import com.intellij.codeInsight.intention.preview.IntentionPreviewInfo
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.SmartPointerManager
import com.intellij.psi.TokenType
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings

class InsertClosingBlockQuickFix(
    block: PsiElement,
    private val closingKeyword: String
) : IntentionAction, DumbAware {

    private val blockPointer = SmartPointerManager.createPointer(block)

    override fun getText(): String = "Insert '$closingKeyword'"

    override fun getFamilyName(): String = "MacroKeybind"

    override fun isAvailable(project: Project, editor: Editor?, file: PsiFile?): Boolean =
        blockPointer.element?.isValid == true

    override fun startInWriteAction(): Boolean = true

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?) {
        val block = blockPointer.element ?: return
        val targetFile = file ?: block.containingFile ?: return
        val doc = FileDocumentManager.getInstance().getDocument(targetFile.virtualFile ?: return)
            ?: targetFile.viewProvider.document
        if (doc == null) return

        val startOffset = block.textRange.startOffset
        val startLine = doc.getLineNumber(startOffset)
        val lineStartOffset = doc.getLineStartOffset(startLine)
        val indent = doc.charsSequence.subSequence(lineStartOffset, startOffset)
            .takeWhile { it == ' ' || it == '\t' }
            .toString()

        val insertOffset = findLastContentEndOffset(block)
        doc.insertString(insertOffset, "\n$indent$closingKeyword")
    }

    private fun findLastContentEndOffset(block: PsiElement): Int {
        var child = block.lastChild
        while (child != null) {
            val tt = child.node.elementType
            if (tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE && tt != MacroTypes.SCRIPT_CLOSE) {
                return child.textRange.endOffset
            }
            child = child.prevSibling
        }
        return block.textRange.endOffset
    }
}

class ReplaceCommandQuickFix(
    nameElement: PsiElement,
    private val replacement: String
) : IntentionAction, DumbAware {

    private val elementPointer = SmartPointerManager.createPointer(nameElement)

    override fun getText(): String = "Replace with '$replacement'"

    override fun getFamilyName(): String = "MacroKeybind"

    override fun isAvailable(project: Project, editor: Editor?, file: PsiFile?): Boolean =
        elementPointer.element?.isValid == true

    override fun startInWriteAction(): Boolean = true

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?) {
        val elem = elementPointer.element ?: return
        val targetFile = file ?: elem.containingFile ?: return
        val doc = targetFile.viewProvider.document ?: return
        val range = elem.textRange
        doc.replaceString(range.startOffset, range.endOffset, replacement)
    }
}

class SwitchTargetVersionQuickFix(
    private val targetVersion: TargetVersion
) : IntentionAction, DumbAware {

    override fun getText(): String = "Switch target Minecraft version to ${targetVersion.displayName}"

    override fun getFamilyName(): String = "MacroKeybind"

    override fun isAvailable(project: Project, editor: Editor?, file: PsiFile?): Boolean =
        !project.isDisposed && MacroSettings.getInstance(project).targetVersion != targetVersion

    override fun startInWriteAction(): Boolean = false

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?) {
        MacroSettings.getInstance(project).targetVersion = targetVersion
    }
}

class CreateMacroIncludeQuickFix(
    private val includePath: String
) : IntentionAction, DumbAware {

    override fun getText(): String = "Create macro file '$includePath'"

    override fun getFamilyName(): String = "MacroKeybind"

    override fun isAvailable(project: Project, editor: Editor?, file: PsiFile?): Boolean =
        !project.isDisposed && file?.virtualFile?.parent != null && includePath.isNotBlank()

    override fun startInWriteAction(): Boolean = false

    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo =
        IntentionPreviewInfo.EMPTY

    override fun invoke(project: Project, editor: Editor?, file: PsiFile?) {
        val baseDir = file?.virtualFile?.parent ?: return
        val normalized = includePath.trim().replace('\\', '/').trimStart('/')
        if (normalized.isEmpty()) return

        val lastSlash = normalized.lastIndexOf('/')
        val parentRel = if (lastSlash >= 0) normalized.substring(0, lastSlash) else ""
        val fileName = if (lastSlash >= 0) normalized.substring(lastSlash + 1) else normalized
        if (fileName.isEmpty()) return

        WriteCommandAction.runWriteCommandAction(project, text, null, Runnable {
            val targetDir = if (parentRel.isEmpty()) {
                baseDir
            } else {
                VfsUtil.createDirectoryIfMissing(baseDir, parentRel) ?: return@Runnable
            }
            val created = targetDir.findOrCreateChildData(this, fileName)
            VfsUtil.saveText(created, "\$\${\n    \n}\$\$\n")
            OpenFileDescriptor(project, created).navigate(true)
        })
    }
}
