package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroBraceMatcher : PairedBraceMatcher {

    override fun getPairs(): Array<BracePair> = PAIRS

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset

    companion object {
        private val PAIRS = arrayOf(
            BracePair(MacroTypes.SCRIPT_OPEN, MacroTypes.SCRIPT_CLOSE, true),
            BracePair(MacroTypes.LPAREN, MacroTypes.RPAREN, false),
            BracePair(MacroTypes.LBRACKET, MacroTypes.RBRACKET, false)
        )
    }
}
