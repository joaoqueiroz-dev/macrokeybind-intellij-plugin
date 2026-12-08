package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.psi.PsiElement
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
        else -> ASTWrapperPsiElement(node)
    }
}
