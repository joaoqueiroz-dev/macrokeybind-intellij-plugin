package dev.joaoqueiroz.macrokeybind

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.util.LexerEditorHighlighter
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.psi.PsiManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.FileContentUtilCore
import com.intellij.util.ui.UIUtil
import dev.joaoqueiroz.macrokeybind.actions.ToggleMacroTxtAction
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import dev.joaoqueiroz.macrokeybind.settings.MacroTxtAssociationSettings

class MacroTxtSupportTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            val txtSettings = MacroTxtAssociationSettings.getInstance()
            txtSettings.autoDetectTxt = true
            txtSettings.clearAllOverrides()
        } finally {
            super.tearDown()
        }
    }

    fun `test txt file with script delimiters is auto-detected as MacroFile`() {
        val file = myFixture.configureByText("script.txt", "\$\${\nLOG(&aOk)\n}\$\$")
        assertTrue("Expected MacroFile for script.txt, got ${file::class.simpleName}", file is MacroFile)
        assertEquals(MacroFileType.INSTANCE, file.virtualFile.fileType)

        val highlights = myFixture.doHighlighting()
        val greenAttrs = highlights.firstOrNull {
            it.forcedTextAttributes != null &&
                file.text.substring(it.startOffset, it.endOffset) == "Ok"
        }?.forcedTextAttributes
        assertNotNull("Expected Minecraft color highlighting in .txt macro", greenAttrs)
        assertEquals(MinecraftColors.find('a')!!.editorColor, greenAttrs!!.foregroundColor)
    }

    fun `test plain txt file stays plain text`() {
        val file = myFixture.configureByText("notes.txt", "Just plain notes\nNothing macro related")
        assertFalse("Plain .txt should not be MacroFile", file is MacroFile)
        assertEquals(PlainTextFileType.INSTANCE, file.virtualFile.fileType)
    }

    fun `test txt file inside macros folder is auto-detected without delimiters`() {
        val psiFile = myFixture.addFileToProject("macros/helper.txt", "LOG(\"&aIncluded\")")
        assertTrue("Expected MacroFile inside macros/ folder, got ${psiFile::class.simpleName}", psiFile is MacroFile)
        assertEquals(MacroFileType.INSTANCE, psiFile.virtualFile.fileType)
    }

    fun `test manual override mark as macro and reset to plain text`() {
        val txtSettings = MacroTxtAssociationSettings.getInstance()
        val psiFile = myFixture.addFileToProject("custom_plain.txt", "ECHO(\"/spawn\")")
        val vFile = psiFile.virtualFile
        assertEquals(PlainTextFileType.INSTANCE, vFile.fileType)

        txtSettings.markAsMacro(vFile.path)
        FileContentUtilCore.reparseFiles(vFile)
        myFixture.configureFromExistingVirtualFile(vFile)
        assertEquals(MacroFileType.INSTANCE, vFile.fileType)
        assertTrue(myFixture.file is MacroFile)

        txtSettings.markAsPlainText(vFile.path)
        FileContentUtilCore.reparseFiles(vFile)
        myFixture.configureFromExistingVirtualFile(vFile)
        assertEquals(PlainTextFileType.INSTANCE, vFile.fileType)
        assertFalse(myFixture.file is MacroFile)
    }

    fun `test disabling autoDetectTxt stops auto detection`() {
        val txtSettings = MacroTxtAssociationSettings.getInstance()
        txtSettings.autoDetectTxt = false
        val psiFile = myFixture.addFileToProject("disabled_check.txt", "\$\${\nECHO(\"hi\")\n}\$\$")
        assertEquals(PlainTextFileType.INSTANCE, psiFile.virtualFile.fileType)
        assertFalse(psiFile is MacroFile)
    }

    fun `test toggle action is registered`() {
        val action = ActionManager.getInstance().getAction("dev.joaoqueiroz.macrokeybind.actions.ToggleMacroTxtAction")
        assertNotNull("ToggleMacroTxtAction should be registered", action)
        assertTrue(action is ToggleMacroTxtAction)
    }

    fun `test pasting script opener into open plain txt switches editor to MacroFile`() {
        val psiFile = myFixture.addFileToProject("live_paste.txt", "")
        val vFile = psiFile.virtualFile
        myFixture.configureFromExistingVirtualFile(vFile)
        assertEquals(PlainTextFileType.INSTANCE, vFile.fileType)

        WriteCommandAction.runWriteCommandAction(project) {
            myFixture.editor.document.setText("\$\${\nLOG(&aOk)\n}\$\$")
        }
        UIUtil.dispatchAllInvocationEvents()

        assertEquals(MacroFileType.INSTANCE, vFile.fileType)
        assertTrue("Expected PsiManager to return MacroFile after paste", PsiManager.getInstance(project).findFile(vFile) is MacroFile)
        val editorEx = myFixture.editor as EditorEx
        assertTrue(
            "Expected LexerEditorHighlighter after live switch, got ${editorEx.highlighter::class.simpleName}",
            editorEx.highlighter is LexerEditorHighlighter
        )
    }
}
