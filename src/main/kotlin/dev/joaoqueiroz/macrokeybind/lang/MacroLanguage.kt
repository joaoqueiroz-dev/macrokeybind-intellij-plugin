package dev.joaoqueiroz.macrokeybind.lang

import com.intellij.lang.Language

object MacroLanguage : Language("MacroKeybind") {
    override fun isCaseSensitive(): Boolean = false
}
