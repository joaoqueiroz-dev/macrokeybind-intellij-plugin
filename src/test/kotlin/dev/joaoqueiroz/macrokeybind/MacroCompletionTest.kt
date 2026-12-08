package dev.joaoqueiroz.macrokeybind

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class MacroCompletionTest : BasePlatformTestCase() {

    fun `test command completion`() {
        myFixture.configureByText("test.mkb", "\$\${\nSLOT<caret>\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items.map { it.lookupString }
        assertTrue("Expected SLOT in $strings", "SLOT" in strings)
        assertTrue("Expected SLOTCLICK in $strings", "SLOTCLICK" in strings)
    }

    fun `test env var completion inside percent expansion`() {
        myFixture.configureByText("test.mkb", "\$\${\nLOG(\"%HEA<caret>%\")\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items.map { it.lookupString }
        assertTrue("Expected HEALTH in $strings", "HEALTH" in strings)
    }

    fun `test env var completion inside string without closing percent`() {
        myFixture.configureByText("test.mkb", "\$\${\nLOG(\"HP: %HEA<caret>\")\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items.map { it.lookupString }
        assertTrue("Expected HEALTH in $strings", "HEALTH" in strings)
    }

    fun `test user variable completion`() {
        myFixture.configureByText(
            "test.mkb",
            """
            $${'$'}{
                #my_counter = 1
                #my_cooldown = 5
                LOG("%#my_<caret>")
            }${'$'}${'$'}
            """.trimIndent()
        )
        val items = myFixture.completeBasic()
        assertNotNull("Expected completion popup with multiple #my_ matches", items)
        val strings = items!!.map { it.lookupString }
        assertTrue("Expected #my_counter in $strings", "#my_counter" in strings)
        assertTrue("Expected #my_cooldown in $strings", "#my_cooldown" in strings)
    }

    fun `test single user variable auto-completes with closing percent`() {
        myFixture.configureByText(
            "test.mkb",
            """
            $${'$'}{
                #unique_var = 42
                LOG("%#unique_<caret>")
            }${'$'}${'$'}
            """.trimIndent()
        )
        myFixture.completeBasic()
        assertTrue(
            "Expected auto-inserted %#unique_var%, got:\n${myFixture.editor.document.text}",
            myFixture.editor.document.text.contains("\"%#unique_var%\"")
        )
    }

    fun `test foreach iterator completion`() {
        myFixture.configureByText("test.mkb", "\$\${\nFOREACH(<caret>)\nNEXT\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items.map { it.lookupString }
        assertTrue("Expected players in $strings", "players" in strings)
        assertTrue("Expected effects in $strings", "effects" in strings)
    }

    fun `test keydown control key completion`() {
        myFixture.configureByText("test.mkb", "\$\${\nKEYDOWN(<caret>)\n}\$\$")
        val items = myFixture.completeBasic()
        val strings = items.map { it.lookupString }
        assertTrue("Expected forward in $strings", "forward" in strings)
        assertTrue("Expected swapHands in $strings", "swapHands" in strings)
    }
}
