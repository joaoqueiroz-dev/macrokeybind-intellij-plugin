package dev.joaoqueiroz.macrokeybind.lang.format

import com.intellij.application.options.CodeStyleAbstractConfigurable
import com.intellij.application.options.CodeStyleAbstractPanel
import com.intellij.application.options.TabbedLanguageCodeStylePanel
import com.intellij.lang.Language
import com.intellij.psi.codeStyle.CodeStyleConfigurable
import com.intellij.psi.codeStyle.CodeStyleSettings
import com.intellij.psi.codeStyle.CodeStyleSettingsProvider
import com.intellij.psi.codeStyle.CustomCodeStyleSettings
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage

class MacroCodeStyleSettingsProvider : CodeStyleSettingsProvider() {

    override fun createCustomSettings(settings: CodeStyleSettings): CustomCodeStyleSettings =
        MacroCodeStyleSettings(settings)

    override fun getLanguage(): Language = MacroLanguage

    override fun getConfigurableDisplayName(): String = "MacroKeybind"

    override fun createConfigurable(
        settings: CodeStyleSettings,
        modelSettings: CodeStyleSettings
    ): CodeStyleConfigurable = object : CodeStyleAbstractConfigurable(settings, modelSettings, configurableDisplayName) {
        override fun createPanel(settings: CodeStyleSettings): CodeStyleAbstractPanel =
            object : TabbedLanguageCodeStylePanel(MacroLanguage, currentSettings, settings) {}
    }
}
