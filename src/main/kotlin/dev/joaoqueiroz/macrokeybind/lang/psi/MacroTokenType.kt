package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage

class MacroTokenType(debugName: String) : IElementType(debugName, MacroLanguage) {
    override fun toString(): String = "MacroTokenType.${super.toString()}"
}
