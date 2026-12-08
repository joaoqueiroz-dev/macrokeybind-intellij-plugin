package dev.joaoqueiroz.macrokeybind.lang.format

import com.intellij.formatting.ASTBlock
import com.intellij.formatting.Alignment
import com.intellij.formatting.Block
import com.intellij.formatting.ChildAttributes
import com.intellij.formatting.Indent
import com.intellij.formatting.Spacing
import com.intellij.formatting.Wrap
import com.intellij.lang.ASTNode
import com.intellij.psi.TokenType
import com.intellij.psi.codeStyle.CodeStyleSettings
import com.intellij.psi.formatter.common.AbstractBlock
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroFormattingBlock(
    node: ASTNode,
    wrap: Wrap?,
    alignment: Alignment?,
    private val settings: CodeStyleSettings
) : AbstractBlock(node, wrap, alignment) {

    override fun buildChildren(): List<Block> {
        if (isLeaf) return emptyList()
        val blocks = mutableListOf<Block>()
        var child = myNode.firstChildNode
        while (child != null) {
            val tt = child.elementType
            if (tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE && child.textLength > 0) {
                blocks.add(MacroFormattingBlock(child, null, null, settings))
            }
            child = child.treeNext
        }
        return blocks
    }

    override fun isLeaf(): Boolean =
        myNode.firstChildNode == null || myNode.elementType == MacroTypes.STRING_LITERAL

    override fun getIndent(): Indent {
        val parentType = myNode.treeParent?.elementType ?: return Indent.getNoneIndent()
        val myType = myNode.elementType

        return when (parentType) {
            MacroTypes.SCRIPT_BLOCK -> {
                if (myType == MacroTypes.SCRIPT_OPEN || myType == MacroTypes.SCRIPT_CLOSE) {
                    Indent.getNoneIndent()
                } else {
                    Indent.getNormalIndent()
                }
            }
            MacroTypes.IF_BLOCK,
            MacroTypes.DO_BLOCK,
            MacroTypes.FOR_BLOCK,
            MacroTypes.UNSAFE_BLOCK -> {
                if (myType == MacroTypes.CONTROL_KEYWORD || myType == MacroTypes.ARGUMENT_LIST) {
                    Indent.getNoneIndent()
                } else {
                    Indent.getNormalIndent()
                }
            }
            MacroTypes.ARGUMENT_LIST -> {
                if (myType == MacroTypes.LPAREN || myType == MacroTypes.RPAREN) {
                    Indent.getNoneIndent()
                } else {
                    Indent.getContinuationWithoutFirstIndent()
                }
            }
            MacroTypes.ARRAY_ACCESS -> {
                if (myType == MacroTypes.LBRACKET || myType == MacroTypes.RBRACKET) {
                    Indent.getNoneIndent()
                } else {
                    Indent.getContinuationWithoutFirstIndent()
                }
            }
            else -> Indent.getNoneIndent()
        }
    }

    override fun getChildAttributes(newChildIndex: Int): ChildAttributes = when (myNode.elementType) {
        MacroTypes.SCRIPT_BLOCK,
        MacroTypes.IF_BLOCK,
        MacroTypes.DO_BLOCK,
        MacroTypes.FOR_BLOCK,
        MacroTypes.UNSAFE_BLOCK -> ChildAttributes(Indent.getNormalIndent(), null)
        MacroTypes.ARGUMENT_LIST,
        MacroTypes.ARRAY_ACCESS -> ChildAttributes(Indent.getContinuationWithoutFirstIndent(), null)
        else -> ChildAttributes(Indent.getNoneIndent(), null)
    }

    override fun getSpacing(child1: Block?, child2: Block): Spacing? {
        if (child1 !is ASTBlock || child2 !is ASTBlock) return null
        val n1 = child1.node ?: return null
        val n2 = child2.node ?: return null
        val t1 = n1.elementType
        val t2 = n2.elementType

        if (t1 == MacroTypes.LINE_COMMENT || t1 == MacroTypes.BLOCK_COMMENT ||
            t2 == MacroTypes.LINE_COMMENT || t2 == MacroTypes.BLOCK_COMMENT
        ) {
            return null
        }

        // Command/keyword followed by argument list: ECHO(...), IF(...)
        if ((t1 == MacroTypes.IDENTIFIER || t1 == MacroTypes.CONTROL_KEYWORD) && t2 == MacroTypes.ARGUMENT_LIST) {
            return Spacing.createSpacing(0, 0, 0, false, 0)
        }

        // Parentheses spacing
        if (t1 == MacroTypes.LPAREN) {
            return Spacing.createSpacing(0, 0, 0, true, 1)
        }
        if (t2 == MacroTypes.RPAREN) {
            return Spacing.createSpacing(0, 0, 0, true, 0)
        }

        // Array bracket spacing
        if (t2 == MacroTypes.ARRAY_ACCESS || t2 == MacroTypes.LBRACKET ||
            t1 == MacroTypes.LBRACKET || t2 == MacroTypes.RBRACKET
        ) {
            return Spacing.createSpacing(0, 0, 0, false, 0)
        }

        // Comma and semicolon spacing
        if (t2 == MacroTypes.COMMA || t2 == MacroTypes.SEMICOLON) {
            return Spacing.createSpacing(0, 0, 0, false, 0)
        }
        if (t1 == MacroTypes.COMMA || t1 == MacroTypes.SEMICOLON) {
            return Spacing.createSpacing(1, 1, 0, true, 0)
        }

        // Operators (unary-aware)
        if (t1 == MacroTypes.OPERATOR) {
            return if (isUnaryOperator(n1)) {
                Spacing.createSpacing(0, 0, 0, false, 0)
            } else {
                Spacing.createSpacing(1, 1, 0, true, 0)
            }
        }
        if (t2 == MacroTypes.OPERATOR) {
            return if (isUnaryOperator(n2)) {
                null
            } else {
                Spacing.createSpacing(1, 1, 0, true, 0)
            }
        }

        return null
    }

    private fun isUnaryOperator(node: ASTNode): Boolean {
        val text = node.text
        if (text == "!") return true
        if (text != "+" && text != "-") return false

        var prev = node.treePrev
        while (prev != null && (prev.elementType == TokenType.WHITE_SPACE || prev.elementType == MacroTypes.NEWLINE)) {
            prev = prev.treePrev
        }
        if (prev == null) return true
        return prev.elementType in UNARY_PREDECESSORS
    }

    companion object {
        private val UNARY_PREDECESSORS: Set<IElementType> = setOf(
            MacroTypes.LPAREN,
            MacroTypes.COMMA,
            MacroTypes.LBRACKET,
            MacroTypes.OPERATOR,
            MacroTypes.COLON
        )
    }
}
