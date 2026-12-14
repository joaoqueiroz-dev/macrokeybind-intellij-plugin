package dev.joaoqueiroz.macrokeybind.lang.template

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.TemplateContextType
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroTemplateContextType : TemplateContextType("MacroKeybind") {

    override fun getPresentableName(): String = "MacroKeybind"

    override fun isInContext(templateActionContext: TemplateActionContext): Boolean {
        val file = templateActionContext.file
        if (file.language != MacroLanguage) return false

        val textLength = file.textLength
        if (textLength == 0) return true

        val offset = templateActionContext.startOffset.coerceIn(0, textLength - 1)
        val leaf = file.findElementAt(offset)
            ?: if (offset > 0) file.findElementAt(offset - 1) else null
        val tt = leaf?.node?.elementType ?: return true

        return tt != MacroTypes.LINE_COMMENT &&
            tt != MacroTypes.BLOCK_COMMENT &&
            tt != MacroTypes.STRING_TEXT &&
            tt != MacroTypes.STRING_OPEN &&
            tt != MacroTypes.STRING_ESCAPE
    }
}
