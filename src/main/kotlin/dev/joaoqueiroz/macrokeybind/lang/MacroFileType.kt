package dev.joaoqueiroz.macrokeybind.lang

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class MacroFileType private constructor() : LanguageFileType(MacroLanguage) {
    override fun getName(): String = "MacroKeybind"
    override fun getDescription(): String = "Minecraft Macro/Keybind Mod script"
    override fun getDefaultExtension(): String = "mkb"
    override fun getIcon(): Icon = MacroIcons.FILE

    companion object {
        @JvmField
        val INSTANCE = MacroFileType()
    }
}
