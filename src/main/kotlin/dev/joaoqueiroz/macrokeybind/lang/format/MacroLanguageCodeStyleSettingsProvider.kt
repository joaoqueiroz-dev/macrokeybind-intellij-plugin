package dev.joaoqueiroz.macrokeybind.lang.format

import com.intellij.application.options.IndentOptionsEditor
import com.intellij.lang.Language
import com.intellij.psi.codeStyle.CommonCodeStyleSettings
import com.intellij.psi.codeStyle.LanguageCodeStyleSettingsProvider
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage

class MacroLanguageCodeStyleSettingsProvider : LanguageCodeStyleSettingsProvider() {

    override fun getLanguage(): Language = MacroLanguage

    override fun getIndentOptionsEditor(): IndentOptionsEditor = IndentOptionsEditor()

    override fun customizeDefaults(
        commonSettings: CommonCodeStyleSettings,
        indentOptions: CommonCodeStyleSettings.IndentOptions
    ) {
        indentOptions.INDENT_SIZE = 4
        indentOptions.CONTINUATION_INDENT_SIZE = 4
        indentOptions.TAB_SIZE = 4
    }

    override fun getCodeSample(settingsType: SettingsType): String = """
        // Auto-format sample
        $${'$'}{
            IF(HEALTH < 10 && !@paused)
                ECHO("/heal")
                WAIT(500ms)
            ELSE
                LOOK(+90, 0)
            ENDIF

            DO(3)
                SLOTCLICK(%#slot%, 0, true)
            LOOP
        }${'$'}${'$'}
    """.trimIndent()
}
