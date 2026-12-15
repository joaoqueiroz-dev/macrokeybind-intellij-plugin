package dev.joaoqueiroz.macrokeybind.lang.parser

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroParser : PsiParser {

    override fun parse(root: IElementType, builder: PsiBuilder): ASTNode {
        val rootMarker = builder.mark()
        while (!builder.eof()) {
            skipSeparators(builder)
            if (builder.eof()) break
            if (builder.tokenType == MacroTypes.SCRIPT_OPEN) {
                parseScriptBlock(builder)
            } else {
                parseStatement(builder)
            }
        }
        rootMarker.done(root)
        return builder.treeBuilt
    }

    private fun parseScriptBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // $${
        while (!builder.eof() && builder.tokenType != MacroTypes.SCRIPT_CLOSE) {
            skipSeparators(builder)
            if (builder.eof() || builder.tokenType == MacroTypes.SCRIPT_CLOSE) break
            parseStatement(builder)
        }
        if (builder.tokenType == MacroTypes.SCRIPT_CLOSE) {
            builder.advanceLexer()
        }
        marker.done(MacroTypes.SCRIPT_BLOCK)
    }

    private fun parseStatement(builder: PsiBuilder) {
        val tt = builder.tokenType ?: return
        when (tt) {
            MacroTypes.CONTROL_KEYWORD -> parseControlStatement(builder)
            MacroTypes.FILE_INCLUDE -> {
                val includeMarker = builder.mark()
                builder.advanceLexer()
                includeMarker.done(MacroTypes.FILE_INCLUDE_DIRECTIVE)
            }
            MacroTypes.GLOBAL_VAR, MacroTypes.LOCAL_VAR -> parseVarStatement(builder)
            MacroTypes.IDENTIFIER -> parseIdentifierStatement(builder)
            MacroTypes.STRING_OPEN -> parseStringLiteral(builder)
            else -> advanceUnexpected(builder)
        }
    }

    private fun parseControlStatement(builder: PsiBuilder) {
        val kw = builder.tokenText?.uppercase() ?: ""
        when (kw) {
            "IF", "IFMATCHES", "IFCONTAINS", "IFBEGINSWITH", "IFENDSWITH" -> parseIfBlock(builder)
            "DO" -> parseDoBlock(builder)
            "FOR", "FOREACH" -> parseForBlock(builder)
            "UNSAFE" -> parseUnsafeBlock(builder)
            "IIF" -> parseCommandCall(builder)
            "BREAK" -> parseCommandCall(builder)
            else -> {
                // Stray closing/middle keyword (ENDIF, ELSE, ELSEIF, LOOP, WHILE, UNTIL, NEXT, ENDUNSAFE)
                builder.advanceLexer()
                if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
                    parseArgumentList(builder)
                }
            }
        }
    }

    private fun parseIfBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // IF*
        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
            parseArgumentList(builder)
        }
        while (!builder.eof() && builder.tokenType != MacroTypes.SCRIPT_CLOSE) {
            skipSeparators(builder)
            if (builder.eof() || builder.tokenType == MacroTypes.SCRIPT_CLOSE) break

            if (builder.tokenType == MacroTypes.CONTROL_KEYWORD) {
                val kw = builder.tokenText?.uppercase() ?: ""
                when (kw) {
                    "ENDIF" -> {
                        builder.advanceLexer()
                        marker.done(MacroTypes.IF_BLOCK)
                        return
                    }
                    "ELSEIF" -> {
                        builder.advanceLexer()
                        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
                            parseArgumentList(builder)
                        }
                        continue
                    }
                    "ELSE" -> {
                        builder.advanceLexer()
                        continue
                    }
                    "LOOP", "WHILE", "UNTIL", "NEXT", "ENDUNSAFE" -> break
                }
            }
            parseStatement(builder)
        }
        marker.done(MacroTypes.IF_BLOCK)
    }

    private fun parseDoBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // DO
        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
            parseArgumentList(builder)
        }
        while (!builder.eof() && builder.tokenType != MacroTypes.SCRIPT_CLOSE) {
            skipSeparators(builder)
            if (builder.eof() || builder.tokenType == MacroTypes.SCRIPT_CLOSE) break

            if (builder.tokenType == MacroTypes.CONTROL_KEYWORD) {
                val kw = builder.tokenText?.uppercase() ?: ""
                when (kw) {
                    "LOOP" -> {
                        builder.advanceLexer()
                        marker.done(MacroTypes.DO_BLOCK)
                        return
                    }
                    "WHILE", "UNTIL" -> {
                        builder.advanceLexer()
                        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
                            parseArgumentList(builder)
                        }
                        marker.done(MacroTypes.DO_BLOCK)
                        return
                    }
                    "ENDIF", "ELSE", "ELSEIF", "NEXT", "ENDUNSAFE" -> break
                }
            }
            parseStatement(builder)
        }
        marker.done(MacroTypes.DO_BLOCK)
    }

    private fun parseForBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // FOR / FOREACH
        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
            parseArgumentList(builder)
        }
        while (!builder.eof() && builder.tokenType != MacroTypes.SCRIPT_CLOSE) {
            skipSeparators(builder)
            if (builder.eof() || builder.tokenType == MacroTypes.SCRIPT_CLOSE) break

            if (builder.tokenType == MacroTypes.CONTROL_KEYWORD) {
                val kw = builder.tokenText?.uppercase() ?: ""
                when (kw) {
                    "NEXT" -> {
                        builder.advanceLexer()
                        marker.done(MacroTypes.FOR_BLOCK)
                        return
                    }
                    "ENDIF", "ELSE", "ELSEIF", "LOOP", "WHILE", "UNTIL", "ENDUNSAFE" -> break
                }
            }
            parseStatement(builder)
        }
        marker.done(MacroTypes.FOR_BLOCK)
    }

    private fun parseUnsafeBlock(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // UNSAFE
        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
            parseArgumentList(builder)
        }
        while (!builder.eof() && builder.tokenType != MacroTypes.SCRIPT_CLOSE) {
            skipSeparators(builder)
            if (builder.eof() || builder.tokenType == MacroTypes.SCRIPT_CLOSE) break

            if (builder.tokenType == MacroTypes.CONTROL_KEYWORD) {
                val kw = builder.tokenText?.uppercase() ?: ""
                when (kw) {
                    "ENDUNSAFE" -> {
                        builder.advanceLexer()
                        marker.done(MacroTypes.UNSAFE_BLOCK)
                        return
                    }
                    "ENDIF", "ELSE", "ELSEIF", "LOOP", "WHILE", "UNTIL", "NEXT" -> break
                }
            }
            parseStatement(builder)
        }
        marker.done(MacroTypes.UNSAFE_BLOCK)
    }

    private fun parseVarStatement(builder: PsiBuilder) {
        val marker = builder.mark()
        parseVariableOrArray(builder)
        if (isAssignmentOperator(builder) && !hasNewlineBefore(builder)) {
            builder.advanceLexer()
            consumeRestOfStatement(builder)
            marker.done(MacroTypes.ASSIGNMENT)
        } else {
            marker.drop()
            consumeRestOfStatement(builder)
        }
    }

    private fun parseIdentifierStatement(builder: PsiBuilder) {
        val text = builder.tokenText ?: ""
        val next = builder.lookAhead(1)
        val nextOnSameLine = !hasNewlineBeforeNextToken(builder)

        if (nextOnSameLine && next == MacroTypes.LPAREN) {
            parseCommandCall(builder)
            return
        }

        if (nextOnSameLine && next == MacroTypes.OPERATOR) {
            // Check assignment (e.g., myflag = true)
            val marker = builder.mark()
            parseVariableOrArray(builder)
            if (isAssignmentOperator(builder) && !hasNewlineBefore(builder)) {
                builder.advanceLexer()
                consumeRestOfStatement(builder)
                marker.done(MacroTypes.ASSIGNMENT)
                return
            }
            marker.drop()
        }

        // Check assignment with lookahead past array brackets
        if (nextOnSameLine && next == MacroTypes.LBRACKET) {
            val marker = builder.mark()
            parseVariableOrArray(builder)
            if (isAssignmentOperator(builder) && !hasNewlineBefore(builder)) {
                builder.advanceLexer()
                consumeRestOfStatement(builder)
                marker.done(MacroTypes.ASSIGNMENT)
                return
            }
            marker.drop()
            consumeRestOfStatement(builder)
            return
        }

        // Bare known command without parentheses (e.g. STOP, CLEARCHAT, FILTER, PASS, SPRINT)
        if (MacroRegistry.findCommand(text) != null) {
            val cmdMarker = builder.mark()
            builder.advanceLexer()
            if (!isStatementEnd(builder)) {
                val argMarker = builder.mark()
                consumeRestOfStatement(builder)
                argMarker.done(MacroTypes.ARGUMENT_LIST)
            }
            cmdMarker.done(MacroTypes.COMMAND_CALL)
            return
        }

        // Otherwise check if it's a bare assignment or expression
        val marker = builder.mark()
        val varMarker = builder.mark()
        builder.advanceLexer()
        varMarker.done(MacroTypes.VARIABLE_REF)
        if (isAssignmentOperator(builder) && !hasNewlineBefore(builder)) {
            builder.advanceLexer()
            consumeRestOfStatement(builder)
            marker.done(MacroTypes.ASSIGNMENT)
        } else {
            marker.drop()
            consumeRestOfStatement(builder)
        }
    }

    private fun parseCommandCall(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // command name
        if (builder.tokenType == MacroTypes.LPAREN && !hasNewlineBefore(builder)) {
            parseArgumentList(builder)
        }
        marker.done(MacroTypes.COMMAND_CALL)
    }

    private fun parseArgumentList(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // (
        var depth = 1
        while (!builder.eof() && depth > 0) {
            val tt = builder.tokenType
            when (tt) {
                MacroTypes.SCRIPT_CLOSE -> break
                MacroTypes.LPAREN -> {
                    depth++
                    builder.advanceLexer()
                }
                MacroTypes.RPAREN -> {
                    depth--
                    builder.advanceLexer()
                }
                MacroTypes.STRING_OPEN -> parseStringLiteral(builder)
                MacroTypes.GLOBAL_VAR, MacroTypes.LOCAL_VAR -> parseVariableOrArray(builder)
                MacroTypes.IDENTIFIER -> {
                    if (builder.lookAhead(1) == MacroTypes.LPAREN) {
                        parseCommandCall(builder)
                    } else if (builder.lookAhead(1) == MacroTypes.LBRACKET) {
                        parseVariableOrArray(builder)
                    } else {
                        builder.advanceLexer()
                    }
                }
                else -> builder.advanceLexer()
            }
        }
        marker.done(MacroTypes.ARGUMENT_LIST)
    }

    private fun parseVariableOrArray(builder: PsiBuilder) {
        val varMarker = builder.mark()
        builder.advanceLexer()
        varMarker.done(MacroTypes.VARIABLE_REF)
        if (builder.tokenType == MacroTypes.LBRACKET && !hasNewlineBefore(builder)) {
            val arrMarker = builder.mark()
            builder.advanceLexer() // [
            var depth = 1
            while (!builder.eof() && depth > 0 && builder.tokenType != MacroTypes.SCRIPT_CLOSE && !hasNewlineBefore(builder)) {
                when (builder.tokenType) {
                    MacroTypes.LBRACKET -> { depth++; builder.advanceLexer() }
                    MacroTypes.RBRACKET -> { depth--; builder.advanceLexer() }
                    MacroTypes.STRING_OPEN -> parseStringLiteral(builder)
                    else -> builder.advanceLexer()
                }
            }
            arrMarker.done(MacroTypes.ARRAY_ACCESS)
        }
    }

    private fun parseStringLiteral(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer() // "
        while (!builder.eof()) {
            if (hasNewlineBefore(builder)) break
            val tt = builder.tokenType
            if (tt == MacroTypes.STRING_CLOSE) {
                builder.advanceLexer()
                break
            }
            if (tt == MacroTypes.SCRIPT_CLOSE) {
                break
            }
            builder.advanceLexer()
        }
        marker.done(MacroTypes.STRING_LITERAL)
    }

    private fun consumeRestOfStatement(builder: PsiBuilder) {
        while (!builder.eof() && !isStatementEnd(builder)) {
            when (builder.tokenType) {
                MacroTypes.STRING_OPEN -> parseStringLiteral(builder)
                MacroTypes.GLOBAL_VAR, MacroTypes.LOCAL_VAR -> parseVariableOrArray(builder)
                MacroTypes.LPAREN -> parseArgumentList(builder)
                else -> builder.advanceLexer()
            }
        }
    }

    private fun skipSeparators(builder: PsiBuilder) {
        while (!builder.eof()) {
            val tt = builder.tokenType
            if (tt == MacroTypes.SEMICOLON || tt == MacroTypes.PIPE) {
                builder.advanceLexer()
            } else {
                break
            }
        }
    }

    private fun isStatementEnd(builder: PsiBuilder): Boolean {
        if (builder.eof()) return true
        if (hasNewlineBefore(builder)) return true
        val tt = builder.tokenType ?: return true
        return tt == MacroTypes.SEMICOLON ||
            tt == MacroTypes.PIPE ||
            tt == MacroTypes.SCRIPT_CLOSE
    }

    private fun hasNewlineBefore(builder: PsiBuilder): Boolean {
        var step = -1
        while (true) {
            val raw = builder.rawLookup(step) ?: return false
            if (raw == MacroTypes.NEWLINE) return true
            if (raw == TokenType.WHITE_SPACE || raw == MacroTypes.LINE_COMMENT || raw == MacroTypes.BLOCK_COMMENT) {
                step--
            } else {
                return false
            }
        }
    }

    private fun hasNewlineBeforeNextToken(builder: PsiBuilder): Boolean {
        var step = 1
        while (true) {
            val raw = builder.rawLookup(step) ?: return false
            if (raw == MacroTypes.NEWLINE) return true
            if (raw == TokenType.WHITE_SPACE || raw == MacroTypes.LINE_COMMENT || raw == MacroTypes.BLOCK_COMMENT) {
                step++
            } else {
                return false
            }
        }
    }

    private fun isAssignmentOperator(builder: PsiBuilder): Boolean {
        if (builder.tokenType != MacroTypes.OPERATOR) return false
        return builder.tokenText in ASSIGNMENT_OPS
    }

    private fun advanceUnexpected(builder: PsiBuilder) {
        if (!builder.eof()) {
            builder.advanceLexer()
        }
    }

    companion object {
        private val ASSIGNMENT_OPS = setOf("=", ":=", "+=", "-=", "*=", "/=")
    }
}
