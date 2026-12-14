package dev.joaoqueiroz.macrokeybind

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.impl.TemplateContextTypes
import com.intellij.codeInsight.template.impl.TemplateSettings
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.template.MacroTemplateContextType

class MacroLiveTemplatesTest : BasePlatformTestCase() {

    fun `test MacroTemplateContextType applicability in code vs comment and string`() {
        val contextType = TemplateContextTypes.getByClassOrNull(MacroTemplateContextType::class.java)
        assertNotNull("Expected MacroTemplateContextType extension registered", contextType)
        assertEquals("MACROKEYBIND", contextType!!.contextId)

        myFixture.configureByText(
            "templates.mkb",
            """
            // inside comment
            $${'$'}{
                LOG("inside string")
                <caret>
            }${'$'}${'$'}
            """.trimIndent()
        )
        assertTrue(
            "Expected context active in MacroKeybind code body",
            contextType!!.isInContext(TemplateActionContext.expanding(myFixture.file, myFixture.caretOffset))
        )

        val commentOffset = myFixture.file.text.indexOf("comment")
        assertFalse(
            "Expected context inactive inside comment",
            contextType.isInContext(TemplateActionContext.expanding(myFixture.file, commentOffset))
        )

        val stringOffset = myFixture.file.text.indexOf("string")
        assertFalse(
            "Expected context inactive inside string literal",
            contextType.isInContext(TemplateActionContext.expanding(myFixture.file, stringOffset))
        )

        val plainFile = myFixture.configureByText("plain.txt", "hello")
        assertFalse(
            "Expected context inactive in plain text file",
            contextType.isInContext(TemplateActionContext.expanding(plainFile, 2))
        )
    }

    fun `test all 12 MacroKeybind live templates are loaded with valid template text`() {
        val templates = TemplateSettings.getInstance().getTemplatesAsList().filter { it.groupName == "MacroKeybind" }
        val keys = templates.map { it.key }.toSet()
        val expected = setOf(
            "script",
            "toggle",
            "loop",
            "forinv",
            "foreach",
            "if",
            "ifelse",
            "ifhp",
            "ifdur",
            "chat",
            "unsafe",
            "logc"
        )
        assertTrue("Expected all $expected templates, got $keys", keys.containsAll(expected))

        val script = TemplateSettings.getInstance().getTemplate("script", "MacroKeybind")!!
        assertTrue("Expected $${'$'}{ in script template, got: ${script.templateText}", script.templateText.contains("\$\${"))
        assertTrue("Expected }\$\$ in script template, got: ${script.templateText}", script.templateText.contains("}\$\$"))

        val toggle = TemplateSettings.getInstance().getTemplate("toggle", "MacroKeybind")!!
        assertTrue("Expected $${'$'}{ in toggle template, got: ${toggle.templateText}", toggle.templateText.contains("\$\${"))
        assertTrue("Expected }\$\$ in toggle template, got: ${toggle.templateText}", toggle.templateText.contains("}\$\$"))
        assertTrue("Expected UNSET in toggle template", toggle.templateText.contains("UNSET"))
    }
}
