package dev.joaoqueiroz.macrokeybind

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings

class MacroQuickFixesAndArityTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            MacroSettings.getInstance(project).targetVersion = TargetVersion.ALL
        } finally {
            super.tearDown()
        }
    }

    fun `test insert closing ENDIF quick fix closes unclosed IF block`() {
        myFixture.configureByText(
            "unclosed.mkb",
            """
            $${'$'}{
                IF(HEALTH < 10)
                    ECHO("/heal")
            }${'$'}${'$'}
            """.trimIndent()
        )
        val errorsBefore = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.ERROR }
        assertEquals(1, errorsBefore.size)

        val fix = myFixture.getAllQuickFixes().firstOrNull { it.text == "Insert 'ENDIF'" }
        assertNotNull("Expected Insert 'ENDIF' quick fix", fix)
        myFixture.launchAction(fix!!)

        assertTrue("Expected ENDIF in document:\n${myFixture.editor.document.text}", "ENDIF" in myFixture.editor.document.text)
        val errorsAfter = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.ERROR }
        assertTrue("Expected no errors after inserting ENDIF, got: $errorsAfter", errorsAfter.isEmpty())
    }

    fun `test command argument arity validation`() {
        myFixture.configureByText(
            "arity.mkb",
            """
            $${'$'}{
                SLOTCLICK()
                WAIT()
                SLOTCLICK(1, 2, 3, 4)
                LOG()
                LOOK(, 71)
                SLOTCLICK(9, 0, true)
            }${'$'}${'$'}
            """.trimIndent()
        )
        val warnings = myFixture.doHighlighting()
            .filter { it.severity == HighlightSeverity.WARNING }
            .mapNotNull { it.description }

        assertTrue("Expected missing-arg warning for SLOTCLICK(): $warnings", warnings.any { "SLOTCLICK" in it && "at least 1" in it })
        assertTrue("Expected missing-arg warning for WAIT(): $warnings", warnings.any { "WAIT" in it && "at least 1" in it })
        assertTrue("Expected too-many-args warning for SLOTCLICK(1,2,3,4): $warnings", warnings.any { "Too many arguments for 'SLOTCLICK'" in it })
        assertEquals("Expected exactly 3 arity warnings, got: $warnings", 3, warnings.size)
    }

    fun `test version mismatch offers command replacement quick fix`() {
        MacroSettings.getInstance(project).targetVersion = TargetVersion.V1_12_2
        myFixture.configureByText("replace_cmd.mkb", "\$\${\nTEXTUREPACK(\"Faithful\")\n}\$\$")

        val warningsBefore = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.WARNING }
        assertEquals(1, warningsBefore.size)

        val fixes = myFixture.getAllQuickFixes()
        assertTrue("Expected switch version fix", fixes.any { it.text.startsWith("Switch target Minecraft version") })
        val replaceFix = fixes.firstOrNull { it.text == "Replace with 'RESOURCEPACKS'" }
        assertNotNull("Expected Replace with 'RESOURCEPACKS' quick fix", replaceFix)
        myFixture.launchAction(replaceFix!!)

        assertEquals("\$\${\nRESOURCEPACKS(\"Faithful\")\n}\$\$", myFixture.editor.document.text)
        val warningsAfter = myFixture.doHighlighting().filter { it.severity == HighlightSeverity.WARNING }
        assertTrue("Expected no warnings after replacing command, got: $warningsAfter", warningsAfter.isEmpty())
    }
}
