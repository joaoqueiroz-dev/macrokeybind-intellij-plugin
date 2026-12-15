package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.icons.AllIcons
import com.intellij.ide.structureView.StructureViewBuilder
import com.intellij.ide.structureView.StructureViewModel
import com.intellij.ide.structureView.StructureViewModelBase
import com.intellij.ide.structureView.StructureViewTreeElement
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder
import com.intellij.ide.structureView.impl.common.PsiTreeElementBase
import com.intellij.lang.PsiStructureViewFactory
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroAssignment
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroDoBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFileInclude
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroIfBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroScriptBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroUnsafeBlock
import javax.swing.Icon

class MacroStructureViewFactory : PsiStructureViewFactory, DumbAware {

    override fun getStructureViewBuilder(psiFile: PsiFile): StructureViewBuilder {
        return object : TreeBasedStructureViewBuilder() {
            override fun createStructureViewModel(editor: Editor?): StructureViewModel =
                MacroStructureViewModel(psiFile, editor)
        }
    }
}

class MacroStructureViewModel(
    psiFile: PsiFile,
    editor: Editor?
) : StructureViewModelBase(psiFile, editor, MacroStructureViewElement(psiFile)),
    StructureViewModel.ElementInfoProvider {

    init {
        withSuitableClasses(
            MacroScriptBlock::class.java,
            MacroFileInclude::class.java,
            MacroAssignment::class.java,
            MacroIfBlock::class.java,
            MacroDoBlock::class.java,
            MacroForBlock::class.java,
            MacroUnsafeBlock::class.java,
            MacroCommandCall::class.java
        )
    }

    override fun isAlwaysShowsPlus(element: StructureViewTreeElement): Boolean =
        element.value is MacroFile || element.value is MacroScriptBlock

    override fun isAlwaysLeaf(element: StructureViewTreeElement): Boolean =
        when (element.value) {
            is MacroFileInclude, is MacroAssignment, is MacroCommandCall -> true
            else -> false
        }
}

class MacroStructureViewElement(element: PsiElement) : PsiTreeElementBase<PsiElement>(element) {

    override fun getPresentableText(): String? {
        val el = element ?: return null
        return when (el) {
            is MacroFile -> el.name
            is MacroScriptBlock -> "\$\${ ... }\$\$"
            is MacroFileInclude -> el.text.trim()
            is MacroAssignment -> truncate(el.text)
            is MacroCommandCall -> truncate(el.text)
            is MacroIfBlock, is MacroDoBlock, is MacroForBlock, is MacroUnsafeBlock -> formatBlockHeader(el)
            else -> el.text
        }
    }

    override fun getLocationString(): String? {
        val el = element ?: return null
        return when (el) {
            is MacroFileInclude -> "include"
            is MacroAssignment -> if (el.text.trimStart().startsWith("@")) "global" else "local"
            is MacroCommandCall -> {
                val argText = el.argumentList?.text.orEmpty()
                when {
                    argText.contains("@") -> "global"
                    argText.contains("#") || argText.contains("&") -> "local"
                    else -> null
                }
            }
            else -> null
        }
    }

    override fun getIcon(open: Boolean): Icon? {
        val el = element ?: return null
        return when (el) {
            is MacroFile, is MacroScriptBlock, is MacroFileInclude -> MacroIcons.FILE
            is MacroAssignment -> if (el.text.trimStart().startsWith("@")) AllIcons.Nodes.Field else AllIcons.Nodes.Variable
            is MacroCommandCall -> if (el.argumentList?.text?.contains("@") == true) AllIcons.Nodes.Field else AllIcons.Nodes.Variable
            is MacroIfBlock -> AllIcons.Nodes.Method
            is MacroDoBlock, is MacroForBlock -> AllIcons.Actions.Refresh
            is MacroUnsafeBlock -> AllIcons.General.Warning
            else -> null
        }
    }

    override fun getChildrenBase(): Collection<StructureViewTreeElement> {
        val el = element ?: return emptyList()
        if (el is MacroFile) {
            val direct = collectStructureChildren(el)
            if (direct.size == 1 && direct[0].element is MacroScriptBlock) {
                return collectStructureChildren(direct[0].element!!)
            }
            return direct
        }
        return collectStructureChildren(el)
    }

    private fun collectStructureChildren(parent: PsiElement): List<MacroStructureViewElement> {
        val out = mutableListOf<MacroStructureViewElement>()
        var child = parent.firstChild
        while (child != null) {
            when (child) {
                is MacroScriptBlock,
                is MacroFileInclude,
                is MacroAssignment,
                is MacroIfBlock,
                is MacroDoBlock,
                is MacroForBlock,
                is MacroUnsafeBlock -> out.add(MacroStructureViewElement(child))
                is MacroCommandCall -> {
                    if (child.commandName?.uppercase() in VARIABLE_COMMANDS) {
                        out.add(MacroStructureViewElement(child))
                    }
                }
            }
            child = child.nextSibling
        }
        return out
    }

    private fun formatBlockHeader(block: PsiElement): String {
        val sb = StringBuilder()
        var child = block.firstChild
        while (child != null) {
            val tt = child.node.elementType
            if (tt == MacroTypes.CONTROL_KEYWORD) {
                sb.append(child.text.uppercase())
            } else if (child is MacroArgumentList) {
                sb.append(child.text)
                break
            } else if (tt != TokenType.WHITE_SPACE) {
                if (sb.isNotEmpty()) break
            }
            child = child.nextSibling
        }
        return truncate(sb.toString().ifEmpty { block.firstChild?.text ?: "block" })
    }

    private fun truncate(raw: String): String {
        val collapsed = raw.replace(Regex("""\s+"""), " ").trim()
        return if (collapsed.length <= MAX_LABEL_LEN) {
            collapsed
        } else {
            collapsed.substring(0, MAX_LABEL_LEN - 3) + "..."
        }
    }

    companion object {
        private const val MAX_LABEL_LEN = 48
        private val VARIABLE_COMMANDS = setOf("SET", "UNSET", "TOGGLE")
    }
}
