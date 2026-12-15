package dev.joaoqueiroz.macrokeybind.lang.psi

import com.intellij.psi.tree.TokenSet

object MacroTypes {
    // Script delimiters
    @JvmField val SCRIPT_OPEN = MacroTokenType("SCRIPT_OPEN")
    @JvmField val SCRIPT_CLOSE = MacroTokenType("SCRIPT_CLOSE")

    // Comments
    @JvmField val LINE_COMMENT = MacroTokenType("LINE_COMMENT")
    @JvmField val BLOCK_COMMENT = MacroTokenType("BLOCK_COMMENT")

    // Preprocessor & interactive parameters
    @JvmField val FILE_INCLUDE = MacroTokenType("FILE_INCLUDE")
    @JvmField val PARAMETER = MacroTokenType("PARAMETER")

    // Strings & interpolation
    @JvmField val STRING_OPEN = MacroTokenType("STRING_OPEN")
    @JvmField val STRING_TEXT = MacroTokenType("STRING_TEXT")
    @JvmField val STRING_ESCAPE = MacroTokenType("STRING_ESCAPE")
    @JvmField val STRING_CLOSE = MacroTokenType("STRING_CLOSE")
    @JvmField val VAR_EXPANSION = MacroTokenType("VAR_EXPANSION")
    @JvmField val COLOR_CODE = MacroTokenType("COLOR_CODE")

    // Literals
    @JvmField val NUMBER = MacroTokenType("NUMBER")
    @JvmField val DURATION = MacroTokenType("DURATION")
    @JvmField val BOOLEAN = MacroTokenType("BOOLEAN")

    // Keywords & Identifiers & Variables
    @JvmField val CONTROL_KEYWORD = MacroTokenType("CONTROL_KEYWORD")
    @JvmField val GLOBAL_VAR = MacroTokenType("GLOBAL_VAR")
    @JvmField val LOCAL_VAR = MacroTokenType("LOCAL_VAR")
    @JvmField val IDENTIFIER = MacroTokenType("IDENTIFIER")

    // Operators
    @JvmField val OPERATOR = MacroTokenType("OPERATOR")

    // Punctuation
    @JvmField val LPAREN = MacroTokenType("LPAREN")
    @JvmField val RPAREN = MacroTokenType("RPAREN")
    @JvmField val LBRACKET = MacroTokenType("LBRACKET")
    @JvmField val RBRACKET = MacroTokenType("RBRACKET")
    @JvmField val COMMA = MacroTokenType("COMMA")
    @JvmField val SEMICOLON = MacroTokenType("SEMICOLON")
    @JvmField val PIPE = MacroTokenType("PIPE")
    @JvmField val COLON = MacroTokenType("COLON")

    // Line break
    @JvmField val NEWLINE = MacroTokenType("NEWLINE")

    // Composite PSI elements
    @JvmField val SCRIPT_BLOCK = MacroElementType("SCRIPT_BLOCK")
    @JvmField val IF_BLOCK = MacroElementType("IF_BLOCK")
    @JvmField val DO_BLOCK = MacroElementType("DO_BLOCK")
    @JvmField val FOR_BLOCK = MacroElementType("FOR_BLOCK")
    @JvmField val UNSAFE_BLOCK = MacroElementType("UNSAFE_BLOCK")
    @JvmField val COMMAND_CALL = MacroElementType("COMMAND_CALL")
    @JvmField val ARGUMENT_LIST = MacroElementType("ARGUMENT_LIST")
    @JvmField val ASSIGNMENT = MacroElementType("ASSIGNMENT")
    @JvmField val STRING_LITERAL = MacroElementType("STRING_LITERAL")
    @JvmField val VARIABLE_REF = MacroElementType("VARIABLE_REF")
    @JvmField val ARRAY_ACCESS = MacroElementType("ARRAY_ACCESS")
    @JvmField val FILE_INCLUDE_DIRECTIVE = MacroElementType("FILE_INCLUDE_DIRECTIVE")

    @JvmField
    val COMMENTS = TokenSet.create(LINE_COMMENT, BLOCK_COMMENT)

    @JvmField
    val STRINGS = TokenSet.create(STRING_TEXT, STRING_ESCAPE)
}
