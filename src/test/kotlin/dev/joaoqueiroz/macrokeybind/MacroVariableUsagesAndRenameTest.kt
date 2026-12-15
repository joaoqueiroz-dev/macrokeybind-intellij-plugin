package dev.joaoqueiroz.macrokeybind

import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroHighlightUsagesHandlerFactory
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroVariableRenameHandler
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroVariableSupport

class MacroVariableUsagesAndRenameTest : BasePlatformTestCase() {

    fun `test finds read and write occurrences and ignores unquoted color codes`() {
        myFixture.configureByText(
            "vars.mkb",
            """
            $${'$'}{
                #cycles = 0
                INC(#cycles, 1)
                LOG(&cStopped after %#cycles%)
            }${'$'}${'$'}
            """.trimIndent()
        )

        val occurrences = MacroVariableSupport.findAllOccurrences(myFixture.file, "#cycles")
        assertEquals("Expected 3 occurrences of #cycles, got $occurrences", 3, occurrences.size)
        assertEquals(2, occurrences.count { it.isWrite })
        assertEquals(1, occurrences.count { !it.isWrite })

        val colorOffset = myFixture.file.text.indexOf("&cStopped")
        assertNull(
            "Did not expect unquoted color token &cStopped to resolve as variable",
            MacroVariableSupport.findVariableAtOffset(myFixture.file, colorOffset)
        )
    }

    fun `test highlight usages handler populates read and write ranges`() {
        myFixture.configureByText(
            "highlight_vars.mkb",
            """
            $${'$'}{
                #cycles = 0
                INC(#cycles, 1)
                LOG("Done: %#cyc<caret>les%")
            }${'$'}${'$'}
            """.trimIndent()
        )

        val target = myFixture.file.findElementAt(myFixture.caretOffset)!!
        val handler = MacroHighlightUsagesHandlerFactory().createHighlightUsagesHandler(myFixture.editor, myFixture.file, target)
        assertNotNull("Expected highlight usages handler on variable", handler)

        handler!!.highlightUsages()
        assertEquals(2, handler.writeUsages.size)
        assertEquals(1, handler.readUsages.size)
    }

    fun `test rename variable preserves prefix and updates all occurrences`() {
        myFixture.configureByText(
            "rename_vars.mkb",
            """
            $${'$'}{
                #cyc<caret>les = 0
                INC(#cycles, 1)
                LOG("Cycles: %#cycles%")
            }${'$'}${'$'}
            """.trimIndent()
        )

        val renameHandler = MacroVariableRenameHandler()
        val varCtx = SimpleDataContext.builder()
            .add(CommonDataKeys.PSI_FILE, myFixture.file)
            .add(CommonDataKeys.EDITOR, myFixture.editor)
            .build()
        assertTrue(renameHandler.isAvailableOnDataContext(varCtx))

        val count = MacroVariableSupport.renameVariable(project, myFixture.editor.document, myFixture.file, "#cycles", "iterations")
        assertEquals(3, count)
        assertEquals(
            """
            $${'$'}{
                #iterations = 0
                INC(#iterations, 1)
                LOG("Cycles: %#iterations%")
            }${'$'}${'$'}
            """.trimIndent(),
            myFixture.editor.document.text
        )

        val logOffset = myFixture.file.text.indexOf("LOG")
        myFixture.editor.caretModel.moveToOffset(logOffset)
        assertFalse(renameHandler.isAvailableOnDataContext(varCtx))
    }
}
