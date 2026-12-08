package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroDoBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroIfBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroScriptBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroUnsafeBlock

class MacroFoldingBuilder : FoldingBuilderEx(), DumbAware {

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val descriptors = mutableListOf<FoldingDescriptor>()
        val blocks = PsiTreeUtil.findChildrenOfAnyType(
            root,
            MacroScriptBlock::class.java,
            MacroIfBlock::class.java,
            MacroDoBlock::class.java,
            MacroForBlock::class.java,
            MacroUnsafeBlock::class.java
        )
        for (block in blocks) {
            val range = block.textRange
            if (range.length > 0 && document.getLineNumber(range.startOffset) < document.getLineNumber(range.endOffset)) {
                descriptors.add(FoldingDescriptor(block.node, range))
            }
        }
        return descriptors.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String = when (node.psi) {
        is MacroScriptBlock -> "\$\${ ... }\$\$"
        is MacroIfBlock -> "IF ... ENDIF"
        is MacroDoBlock -> "DO ... LOOP"
        is MacroForBlock -> "${node.firstChildNode?.text?.uppercase() ?: "FOR"} ... NEXT"
        is MacroUnsafeBlock -> "UNSAFE ... ENDUNSAFE"
        else -> "..."
    }

    override fun isCollapsedByDefault(node: ASTNode): Boolean = false
}
