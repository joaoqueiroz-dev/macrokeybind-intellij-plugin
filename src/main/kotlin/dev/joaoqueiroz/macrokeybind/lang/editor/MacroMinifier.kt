package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.lexer.MacroLexer
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

object MacroMinifier {

    fun minify(source: String): String {
        if (source.isBlank()) return ""

        val lexer = MacroLexer()
        lexer.start(source, 0, source.length, MacroLexer.STATE_INITIAL)

        val sb = StringBuilder(source.length)
        var inString = false
        var parenDepth = 0
        var bracketDepth = 0
        var sawScriptOpen = false
        var sawScriptClose = false
        var pendingStatementSeparator = false
        var pendingSpace = false
        var lastEmittedType: IElementType? = null

        while (lexer.tokenType != null) {
            val tt = lexer.tokenType!!
            val text = source.substring(lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()

            if (inString) {
                sb.append(text)
                if (tt == MacroTypes.STRING_CLOSE || tt == MacroTypes.NEWLINE) {
                    inString = false
                }
                lastEmittedType = tt
                continue
            }

            when (tt) {
                MacroTypes.LINE_COMMENT, MacroTypes.BLOCK_COMMENT -> {
                    // Strip comments from minified one-line macro
                }

                TokenType.WHITE_SPACE -> {
                    if (lastEmittedType != null) {
                        pendingSpace = true
                    }
                }

                MacroTypes.NEWLINE -> {
                    if (parenDepth == 0 && bracketDepth == 0) {
                        if (lastEmittedType != null &&
                            lastEmittedType != MacroTypes.SCRIPT_OPEN &&
                            lastEmittedType != MacroTypes.SEMICOLON &&
                            lastEmittedType != MacroTypes.PIPE
                        ) {
                            pendingStatementSeparator = true
                        }
                    } else if (lastEmittedType != null) {
                        pendingSpace = true
                    }
                }

                MacroTypes.SEMICOLON, MacroTypes.PIPE -> {
                    pendingStatementSeparator = false
                    pendingSpace = false
                    if (lastEmittedType != null &&
                        lastEmittedType != MacroTypes.SCRIPT_OPEN &&
                        lastEmittedType != MacroTypes.SEMICOLON &&
                        lastEmittedType != MacroTypes.PIPE
                    ) {
                        sb.append(text)
                        lastEmittedType = tt
                    }
                }

                MacroTypes.SCRIPT_OPEN -> {
                    sawScriptOpen = true
                    pendingStatementSeparator = false
                    pendingSpace = false
                    sb.append(text)
                    lastEmittedType = tt
                }

                MacroTypes.SCRIPT_CLOSE -> {
                    sawScriptClose = true
                    pendingStatementSeparator = false
                    pendingSpace = false
                    if (lastEmittedType == MacroTypes.SEMICOLON && sb.isNotEmpty() && sb[sb.length - 1] == ';') {
                        sb.deleteCharAt(sb.length - 1)
                    }
                    sb.append(text)
                    lastEmittedType = tt
                }

                else -> {
                    if (pendingStatementSeparator) {
                        if (lastEmittedType != null &&
                            lastEmittedType != MacroTypes.SCRIPT_OPEN &&
                            lastEmittedType != MacroTypes.SEMICOLON &&
                            lastEmittedType != MacroTypes.PIPE
                        ) {
                            sb.append(';')
                            lastEmittedType = MacroTypes.SEMICOLON
                        }
                        pendingStatementSeparator = false
                        pendingSpace = false
                    } else if (pendingSpace) {
                        if (shouldKeepSpace(lastEmittedType, tt)) {
                            sb.append(' ')
                        }
                        pendingSpace = false
                    }

                    if (tt == MacroTypes.STRING_OPEN) {
                        inString = true
                    } else if (tt == MacroTypes.LPAREN) {
                        parenDepth++
                    } else if (tt == MacroTypes.RPAREN && parenDepth > 0) {
                        parenDepth--
                    } else if (tt == MacroTypes.LBRACKET) {
                        bracketDepth++
                    } else if (tt == MacroTypes.RBRACKET && bracketDepth > 0) {
                        bracketDepth--
                    }

                    sb.append(text)
                    lastEmittedType = tt
                }
            }
        }

        val result = sb.toString().trim()
        if (result.isEmpty()) return ""
        return if (!sawScriptOpen && !sawScriptClose) {
            "\$\${$result}\$\$"
        } else {
            result
        }
    }

    private fun shouldKeepSpace(prev: IElementType?, next: IElementType): Boolean {
        if (prev == null) return false
        if (prev in NO_SPACE_AFTER) return false
        if (next in NO_SPACE_BEFORE) return false
        return true
    }

    private val NO_SPACE_AFTER = setOf(
        MacroTypes.SCRIPT_OPEN,
        MacroTypes.SEMICOLON,
        MacroTypes.PIPE,
        MacroTypes.LPAREN,
        MacroTypes.LBRACKET,
        MacroTypes.COMMA
    )

    private val NO_SPACE_BEFORE = setOf(
        MacroTypes.SCRIPT_CLOSE,
        MacroTypes.SEMICOLON,
        MacroTypes.PIPE,
        MacroTypes.RPAREN,
        MacroTypes.LPAREN,
        MacroTypes.LBRACKET,
        MacroTypes.COMMA
    )
}
