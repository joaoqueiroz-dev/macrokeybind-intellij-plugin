package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.lexer.MacroLexer
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroSyntaxHighlighter : SyntaxHighlighterBase() {

    override fun getHighlightingLexer(): Lexer = MacroLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> = when (tokenType) {
        MacroTypes.SCRIPT_OPEN, MacroTypes.SCRIPT_CLOSE -> SCRIPT_DELIMITER_KEYS
        MacroTypes.CONTROL_KEYWORD -> CONTROL_KEYWORD_KEYS
        MacroTypes.GLOBAL_VAR -> GLOBAL_VAR_KEYS
        MacroTypes.LOCAL_VAR -> LOCAL_VAR_KEYS
        MacroTypes.VAR_EXPANSION -> VAR_EXPANSION_KEYS
        MacroTypes.PARAMETER -> PARAMETER_KEYS
        MacroTypes.FILE_INCLUDE -> FILE_INCLUDE_KEYS
        MacroTypes.STRING_OPEN, MacroTypes.STRING_TEXT, MacroTypes.STRING_CLOSE -> STRING_KEYS
        MacroTypes.STRING_ESCAPE, MacroTypes.COLOR_CODE -> STRING_ESCAPE_KEYS
        MacroTypes.NUMBER -> NUMBER_KEYS
        MacroTypes.DURATION -> DURATION_KEYS
        MacroTypes.BOOLEAN -> BOOLEAN_KEYS
        MacroTypes.OPERATOR -> OPERATOR_KEYS
        MacroTypes.LPAREN, MacroTypes.RPAREN -> PARENTHESES_KEYS
        MacroTypes.LBRACKET, MacroTypes.RBRACKET -> BRACKETS_KEYS
        MacroTypes.COMMA -> COMMA_KEYS
        MacroTypes.SEMICOLON, MacroTypes.PIPE, MacroTypes.COLON -> SEMICOLON_KEYS
        MacroTypes.LINE_COMMENT -> LINE_COMMENT_KEYS
        MacroTypes.BLOCK_COMMENT -> BLOCK_COMMENT_KEYS
        TokenType.BAD_CHARACTER -> BAD_CHAR_KEYS
        else -> EMPTY_KEYS
    }

    companion object {
        @JvmField val SCRIPT_DELIMITER = createTextAttributesKey("MACRO_SCRIPT_DELIMITER", DefaultLanguageHighlighterColors.METADATA)
        @JvmField val CONTROL_KEYWORD = createTextAttributesKey("MACRO_CONTROL_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
        @JvmField val COMMAND = createTextAttributesKey("MACRO_COMMAND", DefaultLanguageHighlighterColors.FUNCTION_CALL)
        @JvmField val GLOBAL_VAR = createTextAttributesKey("MACRO_GLOBAL_VAR", DefaultLanguageHighlighterColors.STATIC_FIELD)
        @JvmField val LOCAL_VAR = createTextAttributesKey("MACRO_LOCAL_VAR", DefaultLanguageHighlighterColors.LOCAL_VARIABLE)
        @JvmField val ENV_VAR = createTextAttributesKey("MACRO_ENV_VAR", DefaultLanguageHighlighterColors.CONSTANT)
        @JvmField val VAR_EXPANSION = createTextAttributesKey("MACRO_VAR_EXPANSION", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE)
        @JvmField val PARAMETER = createTextAttributesKey("MACRO_PARAMETER", DefaultLanguageHighlighterColors.METADATA)
        @JvmField val FILE_INCLUDE = createTextAttributesKey("MACRO_FILE_INCLUDE", DefaultLanguageHighlighterColors.METADATA)
        @JvmField val STRING = createTextAttributesKey("MACRO_STRING", DefaultLanguageHighlighterColors.STRING)
        @JvmField val STRING_ESCAPE = createTextAttributesKey("MACRO_STRING_ESCAPE", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE)
        @JvmField val NUMBER = createTextAttributesKey("MACRO_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
        @JvmField val DURATION = createTextAttributesKey("MACRO_DURATION", DefaultLanguageHighlighterColors.NUMBER)
        @JvmField val BOOLEAN = createTextAttributesKey("MACRO_BOOLEAN", DefaultLanguageHighlighterColors.KEYWORD)
        @JvmField val OPERATOR = createTextAttributesKey("MACRO_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        @JvmField val PARENTHESES = createTextAttributesKey("MACRO_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES)
        @JvmField val BRACKETS = createTextAttributesKey("MACRO_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
        @JvmField val COMMA = createTextAttributesKey("MACRO_COMMA", DefaultLanguageHighlighterColors.COMMA)
        @JvmField val SEMICOLON = createTextAttributesKey("MACRO_SEMICOLON", DefaultLanguageHighlighterColors.SEMICOLON)
        @JvmField val LINE_COMMENT = createTextAttributesKey("MACRO_LINE_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
        @JvmField val BLOCK_COMMENT = createTextAttributesKey("MACRO_BLOCK_COMMENT", DefaultLanguageHighlighterColors.BLOCK_COMMENT)
        @JvmField val BAD_CHARACTER = createTextAttributesKey("MACRO_BAD_CHARACTER", HighlighterColors.BAD_CHARACTER)

        private val SCRIPT_DELIMITER_KEYS = arrayOf(SCRIPT_DELIMITER)
        private val CONTROL_KEYWORD_KEYS = arrayOf(CONTROL_KEYWORD)
        private val GLOBAL_VAR_KEYS = arrayOf(GLOBAL_VAR)
        private val LOCAL_VAR_KEYS = arrayOf(LOCAL_VAR)
        private val VAR_EXPANSION_KEYS = arrayOf(VAR_EXPANSION)
        private val PARAMETER_KEYS = arrayOf(PARAMETER)
        private val FILE_INCLUDE_KEYS = arrayOf(FILE_INCLUDE)
        private val STRING_KEYS = arrayOf(STRING)
        private val STRING_ESCAPE_KEYS = arrayOf(STRING_ESCAPE)
        private val NUMBER_KEYS = arrayOf(NUMBER)
        private val DURATION_KEYS = arrayOf(DURATION)
        private val BOOLEAN_KEYS = arrayOf(BOOLEAN)
        private val OPERATOR_KEYS = arrayOf(OPERATOR)
        private val PARENTHESES_KEYS = arrayOf(PARENTHESES)
        private val BRACKETS_KEYS = arrayOf(BRACKETS)
        private val COMMA_KEYS = arrayOf(COMMA)
        private val SEMICOLON_KEYS = arrayOf(SEMICOLON)
        private val LINE_COMMENT_KEYS = arrayOf(LINE_COMMENT)
        private val BLOCK_COMMENT_KEYS = arrayOf(BLOCK_COMMENT)
        private val BAD_CHAR_KEYS = arrayOf(BAD_CHARACTER)
        private val EMPTY_KEYS = emptyArray<TextAttributesKey>()
    }
}
