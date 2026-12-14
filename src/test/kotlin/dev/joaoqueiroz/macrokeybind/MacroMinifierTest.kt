package dev.joaoqueiroz.macrokeybind

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.actions.CopyOneLineMacroAction
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroMinifier

class MacroMinifierTest : BasePlatformTestCase() {

    fun `test minifies multiline script stripping comments and adding semicolons`() {
        val input = """
            // Auto-Farm helper
            /* Multi-line comment */
            $${'$'}{
                IF(@up)
                    UNSET(@up);
                    LOG(&d[&aMACRO&d] &4Off)
                    STOP()
                ELSE
                    SET(@up, true)
                    LOG("&aStarted   with spaces")
                ENDIF
            }${'$'}${'$'}
        """.trimIndent()

        val minified = MacroMinifier.minify(input)
        assertEquals(
            "\$\${IF(@up);UNSET(@up);LOG(&d[&aMACRO&d] &4Off);STOP();ELSE;SET(@up,true);LOG(\"&aStarted   with spaces\");ENDIF}\$\$",
            minified
        )
    }

    fun `test wraps bare snippet without script delimiters`() {
        val input = """
            SET(@flag)
            WAIT(500ms)
        """.trimIndent()

        assertEquals("\$\${SET(@flag);WAIT(500ms)}\$\$", MacroMinifier.minify(input))
    }

    fun `test blank or comment only input returns empty`() {
        assertEquals("", MacroMinifier.minify("// just a comment\n   \n/* block */"))
    }

    fun `test copy as one-line action is registered`() {
        val action = ActionManager.getInstance().getAction("dev.joaoqueiroz.macrokeybind.actions.CopyOneLineMacroAction")
        assertNotNull("Expected CopyOneLineMacroAction to be registered", action)
        assertTrue(action is CopyOneLineMacroAction)
    }
}
