package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiReference
import com.intellij.psi.util.PsiTreeUtil

sealed class MacroPsiElement(node: ASTNode) : ASTWrapperPsiElement(node)

class MacroScriptBlock(node: ASTNode) : MacroPsiElement(node)
class MacroIfBlock(node: ASTNode) : MacroPsiElement(node)
class MacroDoBlock(node: ASTNode) : MacroPsiElement(node)
class MacroForBlock(node: ASTNode) : MacroPsiElement(node)
class MacroUnsafeBlock(node: ASTNode) : MacroPsiElement(node)

class MacroCommandCall(node: ASTNode) : MacroPsiElement(node) {
    val commandNameElement: PsiElement?
        get() = firstChild?.takeIf {
            val type = it.node.elementType
            type == MacroTypes.IDENTIFIER || type == MacroTypes.CONTROL_KEYWORD
        }

    val commandName: String?
        get() = commandNameElement?.text

    val argumentList: MacroArgumentList?
        get() = PsiTreeUtil.getChildOfType(this, MacroArgumentList::class.java)
}

class MacroArgumentList(node: ASTNode) : MacroPsiElement(node)
class MacroAssignment(node: ASTNode) : MacroPsiElement(node)
class MacroStringLiteral(node: ASTNode) : MacroPsiElement(node)
class MacroVariableRef(node: ASTNode) : MacroPsiElement(node)
class MacroArrayAccess(node: ASTNode) : MacroPsiElement(node)

class MacroFileInclude(node: ASTNode) : MacroPsiElement(node) {
    val includePath: String?
        get() {
            val raw = text
            if (!raw.startsWith("\$\$<")) return null
            val innerStart = 3
            val innerEnd = if (raw.endsWith(">")) raw.length - 1 else raw.length
            if (innerEnd <= innerStart) return null
            return raw.substring(innerStart, innerEnd).trim().takeIf { it.isNotEmpty() }
        }

    val pathRangeInElement: TextRange?
        get() {
            val raw = text
            if (!raw.startsWith("\$\$<")) return null
            val innerStart = 3
            val innerEnd = if (raw.endsWith(">")) raw.length - 1 else raw.length
            if (innerEnd <= innerStart) return null
            return TextRange(innerStart, innerEnd)
        }

    override fun getReference(): PsiReference? {
        val range = pathRangeInElement ?: return null
        return MacroFileIncludeReference(this, range)
    }

    override fun getReferences(): Array<PsiReference> {
        val ref = reference ?: return PsiReference.EMPTY_ARRAY
        return arrayOf(ref)
    }
}

object MacroPsiFactory {
    fun createElement(node: ASTNode): PsiElement = when (node.elementType) {
        MacroTypes.SCRIPT_BLOCK -> MacroScriptBlock(node)
        MacroTypes.IF_BLOCK -> MacroIfBlock(node)
        MacroTypes.DO_BLOCK -> MacroDoBlock(node)
        MacroTypes.FOR_BLOCK -> MacroForBlock(node)
        MacroTypes.UNSAFE_BLOCK -> MacroUnsafeBlock(node)
        MacroTypes.COMMAND_CALL -> MacroCommandCall(node)
        MacroTypes.ARGUMENT_LIST -> MacroArgumentList(node)
        MacroTypes.ASSIGNMENT -> MacroAssignment(node)
        MacroTypes.STRING_LITERAL -> MacroStringLiteral(node)
        MacroTypes.VARIABLE_REF -> MacroVariableRef(node)
        MacroTypes.ARRAY_ACCESS -> MacroArrayAccess(node)
        MacroTypes.FILE_INCLUDE_DIRECTIVE -> MacroFileInclude(node)
        else -> ASTWrapperPsiElement(node)
    }
}
