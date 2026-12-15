package dev.joaoqueiroz.macrokeybind

import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings
import dev.joaoqueiroz.macrokeybind.settings.MacroVersionStatusBarWidget
import dev.joaoqueiroz.macrokeybind.settings.MacroVersionStatusBarWidgetFactory

class MacroStatusBarWidgetTest : BasePlatformTestCase() {

    override fun tearDown() {
        try {
            MacroSettings.getInstance(project).targetVersion = TargetVersion.ALL
        } finally {
            super.tearDown()
        }
    }

    fun `test widget factory is registered and reflects file type and target version`() {
        val factory = StatusBarWidgetFactory.EP_NAME.extensionList
            .filterIsInstance<MacroVersionStatusBarWidgetFactory>()
            .firstOrNull()
        assertNotNull("Expected MacroVersionStatusBarWidgetFactory to be registered", factory)
        assertEquals(MacroVersionStatusBarWidgetFactory.WIDGET_ID, factory!!.id)

        val widget = factory.createWidget(project) as MacroVersionStatusBarWidget
        try {
            val plainFile = myFixture.configureByText("notes.txt", "plain notes")
            val (plainText, plainVisible) = widget.describeState(plainFile.virtualFile)
            assertFalse("Widget should be hidden for plain .txt", plainVisible)
            assertTrue("Expected empty/null text when hidden, got: '$plainText'", plainText.isNullOrEmpty())

            val mkbFile = myFixture.configureByText("macro.mkb", "\$\${\nLOG(&aOk)\n}\$\$")
            val (textAll, visibleAll) = widget.describeState(mkbFile.virtualFile)
            assertTrue(visibleAll)
            assertEquals("MacroKeybind: All", textAll)

            MacroSettings.getInstance(project).targetVersion = TargetVersion.V1_8
            val (text18, visible18) = widget.describeState(mkbFile.virtualFile)
            assertTrue(visible18)
            assertEquals("MacroKeybind: 1.8", text18)
        } finally {
            Disposer.dispose(widget)
        }
    }
}
