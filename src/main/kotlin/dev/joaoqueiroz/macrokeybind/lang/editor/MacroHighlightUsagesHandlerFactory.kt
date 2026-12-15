package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.codeInsight.highlighting.HighlightUsagesHandlerBase
import com.intellij.codeInsight.highlighting.HighlightUsagesHandlerFactoryBase
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.util.Consumer
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile

class MacroHighlightUsagesHandlerFactory : HighlightUsagesHandlerFactoryBase(), DumbAware {

    override fun createHighlightUsagesHandler(
        editor: Editor,
        file: PsiFile,
        target: PsiElement
    ): HighlightUsagesHandlerBase<*>? {
        if (file !is MacroFile) return null
        val occ = MacroVariableSupport.findVariableAtOffset(file, editor.caretModel.offset) ?: return null
        return MacroVariableHighlightUsagesHandler(editor, file, target, occ.name)
    }

    private class MacroVariableHighlightUsagesHandler(
        editor: Editor,
        file: PsiFile,
        private val target: PsiElement,
        private val variableName: String
    ) : HighlightUsagesHandlerBase<PsiElement>(editor, file), DumbAware {

        override fun getTargets(): List<PsiElement> = listOf(target)

        override fun selectTargets(
            targets: List<PsiElement>,
            selectionConsumer: Consumer<in List<PsiElement>>
        ) {
            selectionConsumer.consume(targets)
        }

        override fun computeUsages(targets: List<PsiElement>) {
            val occurrences = MacroVariableSupport.findAllOccurrences(myFile, variableName)
            for (occ in occurrences) {
                if (occ.isWrite) {
                    myWriteUsages.add(occ.range)
                } else {
                    myReadUsages.add(occ.range)
                }
            }
        }
    }
}
