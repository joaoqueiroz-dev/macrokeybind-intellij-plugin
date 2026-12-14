package dev.joaoqueiroz.macrokeybind

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.ui.ColorIcon
import dev.joaoqueiroz.macrokeybind.lang.highlight.MacroColorLineMarkerProvider
import dev.joaoqueiroz.macrokeybind.lang.highlight.MacroPickColorIntentionAction
import dev.joaoqueiroz.macrokeybind.lang.highlight.MinecraftColorPicker
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors

class MacroColorPickerTest : BasePlatformTestCase() {

    fun `test gutter line markers for quoted string and unquoted LOG without duplicates`() {
        myFixture.configureByText(
            "colors.mkb",
            """
            $${'$'}{
                &prefix = "&a[Macro]&f"
                LOG(&8[&aAutoFarm&8] &cStopped)
                LOG("&bQuoted Log")
            }${'$'}${'$'}
            """.trimIndent()
        )

        val provider = MacroColorLineMarkerProvider()
        val markers = PsiTreeUtil.collectElements(myFixture.file) { true }
            .mapNotNull { provider.getLineMarkerInfo(it) }

        assertEquals("Expected exactly 3 color gutter markers, got ${markers.map { it.lineMarkerTooltip }}", 3, markers.size)
        markers.forEach { marker ->
            assertTrue("Expected ColorIcon", marker.icon is ColorIcon)
            val tip = marker.lineMarkerTooltip ?: ""
            assertTrue("Expected chat preview HTML in tooltip: $tip", tip.contains("background-color:#1A1A1A"))
        }
    }

    fun `test findColorCodeAtOffset and applyColorSelection`() {
        myFixture.configureByText("edit_color.mkb", "\$\${\nLOG(\"&aHello\")\n}\$\$")
        val offset = myFixture.file.text.indexOf("&a")
        val match = MinecraftColorPicker.findColorCodeAtOffset(myFixture.file, offset)
        assertNotNull("Expected color match at &a", match)
        assertEquals('&', match!!.sigil)
        assertEquals('a', match.code)

        val gold = MinecraftColors.find('6')!!
        MinecraftColorPicker.applyColorSelection(project, myFixture.editor.document, match.range, match.sigil, gold)
        assertEquals("\$\${\nLOG(\"&6Hello\")\n}\$\$", myFixture.editor.document.text)
    }

    fun `test pick color intention availability across contexts`() {
        myFixture.configureByText("intention.mkb", "\$\${\nLOG(\"Hello §cWorld\")\nWAIT(10t)\n}\$\$")
        val intention = MacroPickColorIntentionAction()

        val colorOffset = myFixture.file.text.indexOf("§c")
        myFixture.editor.caretModel.moveToOffset(colorOffset)
        val colorElem = myFixture.file.findElementAt(colorOffset)!!
        assertTrue(intention.isAvailable(project, myFixture.editor, colorElem))
        assertTrue("Unexpected intention text: ${intention.text}", intention.text.contains("Change Minecraft color '§c'"))

        val plainStringOffset = myFixture.file.text.indexOf("Hello")
        myFixture.editor.caretModel.moveToOffset(plainStringOffset)
        val plainElem = myFixture.file.findElementAt(plainStringOffset)!!
        assertTrue(intention.isAvailable(project, myFixture.editor, plainElem))
        assertEquals("Insert Minecraft color code...", intention.text)

        val outsideOffset = myFixture.file.text.indexOf("10t")
        myFixture.editor.caretModel.moveToOffset(outsideOffset)
        val outsideElem = myFixture.file.findElementAt(outsideOffset)!!
        assertFalse(intention.isAvailable(project, myFixture.editor, outsideElem))
    }
}
