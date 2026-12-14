package dev.joaoqueiroz.macrokeybind

import com.intellij.lang.parameterInfo.ParameterInfoUIContext
import com.intellij.lang.parameterInfo.ParameterInfoUtils
import com.intellij.psi.PsiElement
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroParameterInfoHandler
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import java.awt.Color

class MacroParameterInfoTest : BasePlatformTestCase() {

    fun `test parseParameters and highlight ranges`() {
        val params = MacroParameterInfoHandler.parseParameters("SLOTCLICK(<slot>, [button], [shift])")
        assertEquals(listOf("<slot>", "[button]", "[shift]"), params)

        val full = params.joinToString(", ")
        assertEquals("SLOTCLICK", MacroRegistry.findCommand("SLOTCLICK")?.name)
        val (s0, e0) = MacroParameterInfoHandler.computeHighlightRange(params, 0)
        assertEquals("<slot>", full.substring(s0, e0))

        val (s1, e1) = MacroParameterInfoHandler.computeHighlightRange(params, 1)
        assertEquals("[button]", full.substring(s1, e1))

        val (s2, e2) = MacroParameterInfoHandler.computeHighlightRange(params, 2)
        assertEquals("[shift]", full.substring(s2, e2))

        assertTrue(MacroParameterInfoHandler.parseParameters("RESPAWN").isEmpty())
    }

    fun `test command parameter resolution and active index`() {
        myFixture.configureByText("test.mkb", "\$\${\nSLOTCLICK(9, <caret>0, true)\n}\$\$")
        val argList = MacroParameterInfoHandler.findEnclosingArgumentList(myFixture.file, myFixture.caretOffset)
        assertNotNull("Expected enclosing MacroArgumentList", argList)

        val spec = MacroParameterInfoHandler.resolveCommandSpec(argList!!)
        assertEquals("SLOTCLICK", spec?.name)

        val index = ParameterInfoUtils.getCurrentParameterIndex(argList.node, myFixture.caretOffset, MacroTypes.COMMA)
        assertEquals(1, index)

        val ctx = RecordingParameterInfoUIContext(argList, index)
        MacroParameterInfoHandler().updateUI(spec!!, ctx)
        assertEquals("<slot>, [button], [shift]", ctx.presentedText)
        assertEquals("[button]", ctx.presentedText!!.substring(ctx.highlightStart, ctx.highlightEnd))
    }

    fun `test control flow header parameter resolution`() {
        myFixture.configureByText("test.mkb", "\$\${\nFOR(#slot, <caret>9, 35)\nNEXT\n}\$\$")
        val argList = MacroParameterInfoHandler.findEnclosingArgumentList(myFixture.file, myFixture.caretOffset)
        assertNotNull("Expected FOR argument list", argList)
        val spec = MacroParameterInfoHandler.resolveCommandSpec(argList!!)
        assertEquals("FOR", spec?.name)

        val index = ParameterInfoUtils.getCurrentParameterIndex(argList.node, myFixture.caretOffset, MacroTypes.COMMA)
        assertEquals(1, index)
    }

    fun `test vararg pick keeps last parameter highlighted`() {
        val spec = MacroRegistry.findCommand("PICK")!!
        myFixture.configureByText("test.mkb", "\$\${\nPICK(\"diamond_sword\", <caret>\"iron_sword\")\n}\$\$")
        val argList = MacroParameterInfoHandler.findEnclosingArgumentList(myFixture.file, myFixture.caretOffset)!!
        val index = ParameterInfoUtils.getCurrentParameterIndex(argList.node, myFixture.caretOffset, MacroTypes.COMMA)
        assertEquals(1, index)

        val ctx = RecordingParameterInfoUIContext(argList, index)
        MacroParameterInfoHandler().updateUI(spec, ctx)
        assertEquals("<itemId...>", ctx.presentedText)
        assertEquals("<itemId...>", ctx.presentedText!!.substring(ctx.highlightStart, ctx.highlightEnd))
    }

    private class RecordingParameterInfoUIContext(
        private val owner: PsiElement,
        private val index: Int
    ) : ParameterInfoUIContext {
        var presentedText: String? = null
        var highlightStart: Int = -1
        var highlightEnd: Int = -1
        private var enabled = true

        override fun setupUIComponentPresentation(
            text: String,
            highlightStartOffset: Int,
            highlightEndOffset: Int,
            isDisabled: Boolean,
            strikeout: Boolean,
            isDisabledBeforeHighlight: Boolean,
            background: Color
        ): String {
            presentedText = text
            highlightStart = highlightStartOffset
            highlightEnd = highlightEndOffset
            return text
        }

        override fun setupRawUIComponentPresentation(htmlText: String) {}
        override fun isUIComponentEnabled(): Boolean = enabled
        override fun setUIComponentEnabled(enabled: Boolean) { this.enabled = enabled }
        override fun getCurrentParameterIndex(): Int = index
        override fun getParameterOwner(): PsiElement = owner
        override fun isSingleOverload(): Boolean = true
        override fun isSingleParameterInfo(): Boolean = false
        override fun getDefaultParameterColor(): Color = Color.DARK_GRAY
    }
}
