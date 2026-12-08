package dev.joaoqueiroz.macrokeybind.lang.parser

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage
import dev.joaoqueiroz.macrokeybind.lang.lexer.MacroLexer
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFile
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroPsiFactory
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroParserDefinition : ParserDefinition {

    override fun createLexer(project: Project): Lexer = MacroLexer()

    override fun createParser(project: Project): PsiParser = MacroParser()

    override fun getFileNodeType(): IFileElementType = FILE

    override fun getCommentTokens(): TokenSet = MacroTypes.COMMENTS

    override fun getWhitespaceTokens(): TokenSet = WHITESPACE_TOKENS

    override fun getStringLiteralElements(): TokenSet = MacroTypes.STRINGS

    override fun createElement(node: ASTNode): PsiElement = MacroPsiFactory.createElement(node)

    override fun createFile(viewProvider: FileViewProvider): PsiFile = MacroFile(viewProvider)

    companion object {
        val FILE = IFileElementType(MacroLanguage)
        val WHITESPACE_TOKENS = TokenSet.create(TokenType.WHITE_SPACE, MacroTypes.NEWLINE)
    }
}
