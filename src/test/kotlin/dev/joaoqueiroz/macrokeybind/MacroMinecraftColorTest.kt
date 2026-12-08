package dev.joaoqueiroz.macrokeybind

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.docs.MacroDocumentationProvider
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings
import java.awt.Font

class MacroMinecraftColorTest : BasePlatformTestCase() {

    fun `test inline color and formatting annotations in strings`() {
        val settings = MacroSettings.getInstance(project)
        settings.renderMinecraftColors = true

        val script = "\$\${\nLOG(\"&aGreen &lBold &cRed %HEALTH% tail &rReset\")\n}\$\$"
        myFixture.configureByText("colors.mkb", script)
        val highlights = myFixture.doHighlighting()

        fun findForced(substring: String) = highlights.firstOrNull { info ->
            info.forcedTextAttributes != null &&
                script.substring(info.startOffset, info.endOffset) == substring
        }?.forcedTextAttributes

        val greenAttrs = findForced("Green ")
        assertNotNull("Expected forced TextAttributes for 'Green '", greenAttrs)
        assertEquals(MinecraftColors.find('a')!!.editorColor, greenAttrs!!.foregroundColor)
        assertEquals(Font.PLAIN, greenAttrs.fontType)

        val boldAttrs = findForced("Bold ")
        assertNotNull("Expected forced TextAttributes for 'Bold '", boldAttrs)
        assertEquals(MinecraftColors.find('a')!!.editorColor, boldAttrs!!.foregroundColor)
        assertEquals(Font.BOLD, boldAttrs.fontType)

        val redAttrs = findForced("Red ")
        assertNotNull("Expected forced TextAttributes for 'Red '", redAttrs)
        assertEquals(MinecraftColors.find('c')!!.editorColor, redAttrs!!.foregroundColor)
        assertEquals(Font.PLAIN, redAttrs.fontType)

        val tailAttrs = findForced(" tail ")
        assertNotNull("Expected forced TextAttributes for ' tail ' after %HEALTH%", tailAttrs)
        assertEquals(MinecraftColors.find('c')!!.editorColor, tailAttrs!!.foregroundColor)

        assertNull("Expected no forced TextAttributes after &rReset", findForced("Reset"))
    }

    fun `test color rendering setting disables annotations`() {
        val settings = MacroSettings.getInstance(project)
        try {
            settings.renderMinecraftColors = false
            myFixture.configureByText("colors_off.mkb", "\$\${\nLOG(\"&aGreen &lBold\")\n}\$\$")
            val forced = myFixture.doHighlighting().filter { it.forcedTextAttributes != null }
            assertTrue("Expected no forced color attributes when disabled, got: $forced", forced.isEmpty())
        } finally {
            settings.renderMinecraftColors = true
        }
    }

    fun `test color code autocomplete inside strings`() {
        myFixture.configureByText("complete_amp.mkb", "\$\${\nLOG(\"&<caret>\")\n}\$\$")
        val ampStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected &a in $ampStrings", "&a" in ampStrings)
        assertTrue("Expected &c in $ampStrings", "&c" in ampStrings)
        assertTrue("Expected &l in $ampStrings", "&l" in ampStrings)
        assertTrue("Expected &r in $ampStrings", "&r" in ampStrings)

        myFixture.configureByText("complete_sec.mkb", "\$\${\nLOG(\"§<caret>\")\n}\$\$")
        val secStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected §a in $secStrings", "§a" in secStrings)
        assertTrue("Expected §l in $secStrings", "§l" in secStrings)

        myFixture.configureByText(
            "complete_var_priority.mkb",
            """
            $${'$'}{
                &my_prefix = "ok"
                &my_other = "yes"
                LOG("%&my_<caret>")
            }${'$'}${'$'}
            """.trimIndent()
        )
        val varStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected &my_prefix in $varStrings", "&my_prefix" in varStrings)
        assertFalse("Did not expect color codes inside %&...%", "&a" in varStrings)
    }

    fun `test hover chat preview documentation for colored strings`() {
        val provider = MacroDocumentationProvider()

        myFixture.configureByText("preview.mkb", "\$\${\nLOG(\"&a&lRea<caret>dy!\")\nLOG(\"Pla<caret>in text\")\n}\$\$")
        val coloredOffset = myFixture.editor.caretModel.allCarets[0].offset
        val plainOffset = myFixture.editor.caretModel.allCarets[1].offset

        val coloredEl = myFixture.file.findElementAt(coloredOffset)
        val coloredDoc = provider.generateDoc(coloredEl, coloredEl)
        assertNotNull("Expected Minecraft Chat Preview doc", coloredDoc)
        assertTrue(coloredDoc!!.contains("#1A1A1A"))
        assertTrue(coloredDoc.contains("#55FF55"))
        assertTrue(coloredDoc.contains("<b>"))
        assertTrue(coloredDoc.contains("Ready!"))

        val plainEl = myFixture.file.findElementAt(plainOffset)
        assertNull("Did not expect chat preview doc for plain string", provider.generateDoc(plainEl, plainEl))
    }

    fun `test unquoted color and formatting annotations in log command`() {
        val settings = MacroSettings.getInstance(project)
        settings.renderMinecraftColors = true

        val script = "\$\${\nLOG(&a[AutoFarm] &6HP: %HEALTH% &lBold &rNormal)\n}\$\$"
        myFixture.configureByText("unquoted_colors.mkb", script)
        val highlights = myFixture.doHighlighting()

        val syntaxErrors = highlights.filter { it.severity == com.intellij.lang.annotation.HighlightSeverity.ERROR }
        assertTrue("Expected no errors in unquoted log colors, got: $syntaxErrors", syntaxErrors.isEmpty())

        fun findForced(substring: String) = highlights.firstOrNull { info ->
            info.forcedTextAttributes != null &&
                script.substring(info.startOffset, info.endOffset) == substring
        }?.forcedTextAttributes

        val prefixAttrs = findForced("[AutoFarm] ")
        assertNotNull("Expected forced TextAttributes for '[AutoFarm] '", prefixAttrs)
        assertEquals(MinecraftColors.find('a')!!.editorColor, prefixAttrs!!.foregroundColor)

        val hpAttrs = findForced("HP: ")
        assertNotNull("Expected forced TextAttributes for 'HP: '", hpAttrs)
        assertEquals(MinecraftColors.find('6')!!.editorColor, hpAttrs!!.foregroundColor)

        val boldAttrs = findForced("Bold ")
        assertNotNull("Expected forced TextAttributes for 'Bold ' after %HEALTH%", boldAttrs)
        assertEquals(MinecraftColors.find('6')!!.editorColor, boldAttrs!!.foregroundColor)
        assertEquals(Font.BOLD, boldAttrs.fontType)

        assertNull("Expected no forced TextAttributes after &rNormal", findForced("Normal"))
    }

    fun `test unquoted color autocomplete inside log`() {
        myFixture.configureByText("unquoted_amp.mkb", "\$\${\nLOG(&<caret>)\n}\$\$")
        val ampStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected &a in $ampStrings", "&a" in ampStrings)
        assertTrue("Expected &6 in $ampStrings", "&6" in ampStrings)
        assertTrue("Expected &l in $ampStrings", "&l" in ampStrings)
        assertTrue("Expected &r in $ampStrings", "&r" in ampStrings)

        myFixture.configureByText("unquoted_sec.mkb", "\$\${\nLOG(§<caret>)\n}\$\$")
        val secStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Expected §a in $secStrings", "§a" in secStrings)
        assertTrue("Expected §l in $secStrings", "§l" in secStrings)
    }

    fun `test hover chat preview for unquoted log command`() {
        val provider = MacroDocumentationProvider()
        myFixture.configureByText("unquoted_preview.mkb", "\$\${\nLOG(&a&lPron<caret>to!)\n}\$\$")
        val el = myFixture.file.findElementAt(myFixture.editor.caretModel.offset)
        val doc = provider.generateDoc(el, el)
        assertNotNull("Expected Minecraft Chat Preview doc for unquoted LOG", doc)
        assertTrue(doc!!.contains("#1A1A1A"))
        assertTrue(doc.contains("#55FF55"))
        assertTrue(doc.contains("<b>"))
        assertTrue(doc.contains("Pronto!"))
    }
}
