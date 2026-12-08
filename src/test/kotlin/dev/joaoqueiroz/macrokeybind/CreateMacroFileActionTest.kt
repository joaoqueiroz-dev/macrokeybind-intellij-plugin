package dev.joaoqueiroz.macrokeybind

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.fileTemplates.FileTemplateManager
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.FileContentUtilCore
import dev.joaoqueiroz.macrokeybind.actions.CreateMacroFileAction
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile

class CreateMacroFileActionTest : BasePlatformTestCase() {

    fun `test action is registered in NewGroup`() {
        val actionManager = ActionManager.getInstance()
        val action = actionManager.getAction("dev.joaoqueiroz.macrokeybind.actions.CreateMacroFileAction")
        assertNotNull("CreateMacroFileAction should be registered", action)
        assertTrue(action is CreateMacroFileAction)

        val newGroup = actionManager.getAction("NewGroup") as? DefaultActionGroup
        assertNotNull("NewGroup should exist", newGroup)
        assertTrue(
            "CreateMacroFileAction should be part of NewGroup",
            newGroup!!.getChildren(actionManager).any { it === action }
        )
    }

    fun `test creates valid mkb files from all internal templates`() {
        val vDir = myFixture.tempDirFixture.findOrCreateDir("macros")
        val psiDir: PsiDirectory = PsiManager.getInstance(project).findDirectory(vDir)!!
        val templateManager = FileTemplateManager.getInstance(project)

        val basic = createFromTemplate(psiDir, "basic", templateManager.getInternalTemplate("MacroKeybind Script.mkb"))
        assertTrue(basic is MacroFile)
        assertEquals("basic.mkb", basic.name)
        assertTrue(basic.text.contains("\$\${"))
        assertTrue(basic.text.contains("}\$\$"))
        assertNoHighlightErrors(basic)

        val toggle = createFromTemplate(psiDir, "AutoFarm", templateManager.getInternalTemplate("MacroKeybind Toggle Loop.mkb"))
        assertTrue(toggle is MacroFile)
        assertEquals("AutoFarm.mkb", toggle.name)
        assertTrue("Expected sanitized @autofarm in:\n${toggle.text}", toggle.text.contains("TOGGLE(@autofarm)"))
        assertTrue(toggle.text.contains("WHILE(@autofarm)"))
        assertNoHighlightErrors(toggle)

        val chat = createFromTemplate(psiDir, "chat_watcher", templateManager.getInternalTemplate("MacroKeybind Chat Event.mkb"))
        assertTrue(chat is MacroFile)
        assertEquals("chat_watcher.mkb", chat.name)
        assertTrue(chat.text.contains("IFMATCHES(%CHATCLEAN%"))
        assertNoHighlightErrors(chat)
    }

    fun `test creates valid txt files from all internal templates`() {
        val vDir = myFixture.tempDirFixture.findOrCreateDir("scripts")
        val psiDir: PsiDirectory = PsiManager.getInstance(project).findDirectory(vDir)!!
        val templateManager = FileTemplateManager.getInstance(project)

        val basic = createFromTemplate(psiDir, "basic_txt", templateManager.getInternalTemplate("MacroKeybind Script.txt"))
        assertTrue(
            "Expected MacroFile for ${basic.name}, got ${basic::class.simpleName}, fileType=${basic.virtualFile.fileType}, text=${basic.text}",
            basic is MacroFile
        )
        assertEquals("basic_txt.txt", basic.name)
        assertTrue(basic.text.contains("\$\${"))
        assertTrue(basic.text.contains("}\$\$"))
        assertNoHighlightErrors(basic)

        val toggle = createFromTemplate(psiDir, "AutoFarm", templateManager.getInternalTemplate("MacroKeybind Toggle Loop.txt"))
        assertTrue(toggle is MacroFile)
        assertEquals("AutoFarm.txt", toggle.name)
        assertTrue(toggle.text.contains("TOGGLE(@autofarm)"))
        assertTrue(toggle.text.contains("WHILE(@autofarm)"))
        assertNoHighlightErrors(toggle)

        val chat = createFromTemplate(psiDir, "chat_watcher_txt", templateManager.getInternalTemplate("MacroKeybind Chat Event.txt"))
        assertTrue(chat is MacroFile)
        assertEquals("chat_watcher_txt.txt", chat.name)
        assertTrue(chat.text.contains("IFMATCHES(%CHATCLEAN%"))
        assertNoHighlightErrors(chat)
    }

    private fun createFromTemplate(
        dir: PsiDirectory,
        name: String,
        template: com.intellij.ide.fileTemplates.FileTemplate
    ): PsiFile {
        var created: PsiFile? = null
        WriteCommandAction.runWriteCommandAction(project) {
            created = CreateFileFromTemplateAction.createFileFromTemplate(name, template, dir, null, false)
        }
        assertNotNull("Failed to create file $name from template ${template.name}", created)
        val vFile = created!!.virtualFile
        if (vFile.name.endsWith(".txt", ignoreCase = true)) {
            FileContentUtilCore.reparseFiles(vFile)
            return PsiManager.getInstance(project).findFile(vFile)!!
        }
        return created!!
    }

    private fun assertNoHighlightErrors(file: PsiFile) {
        myFixture.configureFromExistingVirtualFile(file.virtualFile)
        val errors = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.ERROR }
        assertTrue("Expected no errors in ${file.name}, got: $errors", errors.isEmpty())
    }
}
