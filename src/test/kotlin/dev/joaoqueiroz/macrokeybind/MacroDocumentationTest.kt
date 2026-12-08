package dev.joaoqueiroz.macrokeybind

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.docs.MacroDocumentationProvider

class MacroDocumentationTest : BasePlatformTestCase() {

    fun `test quick doc for command and env var`() {
        val provider = MacroDocumentationProvider()

        myFixture.configureByText("docs.mkb", "\$\${\nSL<caret>OTCLICK(0, 0, true)\nLOG(%OFFHAND<caret>ITEM%)\n}\$\$")
        val firstOffset = myFixture.editor.caretModel.allCarets[0].offset
        val secondOffset = myFixture.editor.caretModel.allCarets[1].offset

        val cmdElement = myFixture.file.findElementAt(firstOffset)
        val cmdDoc = provider.generateDoc(cmdElement, cmdElement)
        assertNotNull("Expected command doc for SLOTCLICK", cmdDoc)
        assertTrue("Expected SLOTCLICK signature in doc", cmdDoc!!.contains("SLOTCLICK"))
        assertTrue("Expected version info in doc", cmdDoc.contains("1.5.2+"))

        val envElement = myFixture.file.findElementAt(secondOffset)
        val envDoc = provider.generateDoc(envElement, envElement)
        assertNotNull("Expected env doc for OFFHANDITEM", envDoc)
        assertTrue("Expected OFFHANDITEM in doc", envDoc!!.contains("OFFHANDITEM"))
        assertTrue("Expected 1.12.2 version info in doc", envDoc.contains("1.12.2"))
    }
}
