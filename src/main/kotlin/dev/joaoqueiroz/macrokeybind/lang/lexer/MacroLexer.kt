package dev.joaoqueiroz.macrokeybind.lang.lexer

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroLexer : LexerBase() {

    private var buffer: CharSequence = ""
    private var endOffset: Int = 0
    private var tokenStart: Int = 0
    private var tokenEnd: Int = 0
    private var state: Int = STATE_INITIAL
    private var tokenType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.tokenStart = startOffset
        this.tokenEnd = startOffset
        this.endOffset = endOffset
        this.state = initialState
        this.tokenType = null
        advance()
    }

    override fun getState(): Int = state
    override fun getTokenType(): IElementType? = tokenType
    override fun getTokenStart(): Int = tokenStart
    override fun getTokenEnd(): Int = tokenEnd
    override fun getBufferSequence(): CharSequence = buffer
    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        tokenStart = tokenEnd
        if (tokenStart >= endOffset) {
            tokenType = null
            return
        }

        if (state == STATE_IN_STRING) {
            advanceInString()
        } else {
            advanceInitial()
        }
    }

    private fun advanceInString() {
        val c = buffer[tokenStart]
        when {
            c == '"' -> {
                tokenEnd = tokenStart + 1
                tokenType = MacroTypes.STRING_CLOSE
                state = STATE_INITIAL
            }
            c == '\r' || c == '\n' -> {
                tokenEnd = consumeNewline(tokenStart)
                tokenType = MacroTypes.NEWLINE
                state = STATE_INITIAL
            }
            c == '\\' && tokenStart + 1 < endOffset && buffer[tokenStart + 1] != '\r' && buffer[tokenStart + 1] != '\n' -> {
                tokenEnd = tokenStart + 2
                tokenType = MacroTypes.STRING_ESCAPE
            }
            c == '%' -> {
                val varEnd = matchVarExpansion(tokenStart)
                if (varEnd > tokenStart) {
                    tokenEnd = varEnd
                    tokenType = MacroTypes.VAR_EXPANSION
                } else {
                    tokenEnd = scanStringText(tokenStart + 1)
                    tokenType = MacroTypes.STRING_TEXT
                }
            }
            else -> {
                tokenEnd = scanStringText(tokenStart)
                tokenType = MacroTypes.STRING_TEXT
            }
        }
    }

    private fun scanStringText(from: Int): Int {
        var i = from
        while (i < endOffset) {
            val ch = buffer[i]
            if (ch == '"' || ch == '\\' || ch == '\r' || ch == '\n') break
            if (ch == '%' && matchVarExpansion(i) > i) break
            i++
        }
        return if (i > tokenStart) i else tokenStart + 1
    }

    private fun advanceInitial() {
        val c = buffer[tokenStart]

        // Horizontal whitespace
        if (c == ' ' || c == '\t' || c == '\u000C') {
            var i = tokenStart + 1
            while (i < endOffset && (buffer[i] == ' ' || buffer[i] == '\t' || buffer[i] == '\u000C')) {
                i++
            }
            tokenEnd = i
            tokenType = TokenType.WHITE_SPACE
            return
        }

        // Newlines
        if (c == '\r' || c == '\n') {
            tokenEnd = consumeNewline(tokenStart)
            tokenType = MacroTypes.NEWLINE
            return
        }

        // Line comment: // ...
        if (c == '/' && peek(1) == '/') {
            var i = tokenStart + 2
            while (i < endOffset && buffer[i] != '\r' && buffer[i] != '\n') {
                i++
            }
            tokenEnd = i
            tokenType = MacroTypes.LINE_COMMENT
            return
        }

        // Block comment: /* ... */
        if (c == '/' && peek(1) == '*') {
            var i = tokenStart + 2
            while (i < endOffset) {
                if (buffer[i] == '*' && i + 1 < endOffset && buffer[i + 1] == '/') {
                    i += 2
                    break
                }
                i++
            }
            tokenEnd = i
            tokenType = MacroTypes.BLOCK_COMMENT
            return
        }

        // Script delimiters: $${ and }$$
        if (c == '$' && peek(1) == '$' && peek(2) == '{') {
            tokenEnd = tokenStart + 3
            tokenType = MacroTypes.SCRIPT_OPEN
            return
        }
        if (c == '}' && peek(1) == '$' && peek(2) == '$') {
            tokenEnd = tokenStart + 3
            tokenType = MacroTypes.SCRIPT_CLOSE
            return
        }

        // File include $$<...> and Parameters $$...
        if (c == '$' && peek(1) == '$') {
            val next = peek(2)
            if (next == '<') {
                var i = tokenStart + 3
                while (i < endOffset && buffer[i] != '>' && buffer[i] != '\r' && buffer[i] != '\n') {
                    i++
                }
                if (i < endOffset && buffer[i] == '>') i++
                tokenEnd = i
                tokenType = MacroTypes.FILE_INCLUDE
                return
            }
            if (next == '[') {
                val isDoubleBracket = peek(3) == '['
                var i = tokenStart + (if (isDoubleBracket) 4 else 3)
                while (i < endOffset && buffer[i] != '\r' && buffer[i] != '\n') {
                    if (isDoubleBracket && buffer[i] == ']' && i + 1 < endOffset && buffer[i + 1] == ']') {
                        i += 2
                        break
                    } else if (!isDoubleBracket && buffer[i] == ']') {
                        i++
                        break
                    }
                    i++
                }
                tokenEnd = i
                tokenType = MacroTypes.PARAMETER
                return
            }
            if ((next == 'i' || next == 'I') && peek(3) == ':' && (peek(4) == 'd' || peek(4) == 'D')) {
                tokenEnd = tokenStart + 5
                tokenType = MacroTypes.PARAMETER
                return
            }
            if (next != null && (next in "?iIuUhHwWtTfFpP!" || next in '0'..'9')) {
                tokenEnd = tokenStart + 3
                tokenType = MacroTypes.PARAMETER
                return
            }
        }

        // String opening
        if (c == '"') {
            tokenEnd = tokenStart + 1
            tokenType = MacroTypes.STRING_OPEN
            state = STATE_IN_STRING
            return
        }

        // Variable expansion %VAR%
        if (c == '%') {
            val varEnd = matchVarExpansion(tokenStart)
            if (varEnd > tokenStart) {
                tokenEnd = varEnd
                tokenType = MacroTypes.VAR_EXPANSION
                return
            }
        }

        // Global variable: @name, @#name, @&name
        if (c == '@') {
            var idx = tokenStart + 1
            if (idx < endOffset && (buffer[idx] == '#' || buffer[idx] == '&')) {
                idx++
            }
            if (idx < endOffset && isIdentStart(buffer[idx])) {
                idx++
                while (idx < endOffset && isIdentPart(buffer[idx])) idx++
                tokenEnd = idx
                tokenType = MacroTypes.GLOBAL_VAR
                return
            }
        }

        // Unquoted Minecraft color/formatting codes: §0-§r or &0-&9
        if ((c == '§' && peek(1)?.let { MinecraftColors.find(it) != null } == true) ||
            (c == '&' && peek(1)?.let { it in '0'..'9' } == true)
        ) {
            tokenEnd = tokenStart + 2
            tokenType = MacroTypes.COLOR_CODE
            return
        }

        // Local prefixed variable: #name, &name
        if ((c == '#' || c == '&') && peek(1)?.let { isIdentStart(it) } == true) {
            var idx = tokenStart + 2
            while (idx < endOffset && isIdentPart(buffer[idx])) idx++
            tokenEnd = idx
            tokenType = MacroTypes.LOCAL_VAR
            return
        }

        // Numbers and Durations (500ms, 10t, 2s)
        if (c in '0'..'9') {
            var i = tokenStart + 1
            while (i < endOffset && buffer[i] in '0'..'9') i++
            if (i < endOffset && buffer[i] == '.' && i + 1 < endOffset && buffer[i + 1] in '0'..'9') {
                i += 2
                while (i < endOffset && buffer[i] in '0'..'9') i++
            }
            if (i + 1 < endOffset && (buffer[i] == 'm' || buffer[i] == 'M') && (buffer[i + 1] == 's' || buffer[i + 1] == 'S') &&
                (i + 2 >= endOffset || !isIdentPart(buffer[i + 2]))
            ) {
                tokenEnd = i + 2
                tokenType = MacroTypes.DURATION
                return
            }
            if (i < endOffset && (buffer[i] == 't' || buffer[i] == 'T' || buffer[i] == 's' || buffer[i] == 'S') &&
                (i + 1 >= endOffset || !isIdentPart(buffer[i + 1]))
            ) {
                tokenEnd = i + 1
                tokenType = MacroTypes.DURATION
                return
            }
            tokenEnd = i
            tokenType = MacroTypes.NUMBER
            return
        }

        // Two-character operators
        val twoChar = if (tokenStart + 1 < endOffset) "${c}${buffer[tokenStart + 1]}" else ""
        if (twoChar in TWO_CHAR_OPERATORS) {
            tokenEnd = tokenStart + 2
            tokenType = MacroTypes.OPERATOR
            return
        }

        // Single-character operators
        if (c in SINGLE_CHAR_OPERATORS) {
            tokenEnd = tokenStart + 1
            tokenType = MacroTypes.OPERATOR
            return
        }

        // Punctuation
        when (c) {
            '(' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.LPAREN; return }
            ')' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.RPAREN; return }
            '[' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.LBRACKET; return }
            ']' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.RBRACKET; return }
            ',' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.COMMA; return }
            ';' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.SEMICOLON; return }
            '|' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.PIPE; return }
            ':' -> { tokenEnd = tokenStart + 1; tokenType = MacroTypes.COLON; return }
        }

        // Identifiers, Control Keywords, Booleans
        if (isIdentStart(c)) {
            var i = tokenStart + 1
            while (i < endOffset && isIdentPart(buffer[i])) i++
            val word = buffer.subSequence(tokenStart, i).toString()
            tokenEnd = i
            tokenType = when {
                MacroRegistry.isControlKeyword(word) -> MacroTypes.CONTROL_KEYWORD
                word.equals("true", ignoreCase = true) || word.equals("false", ignoreCase = true) -> MacroTypes.BOOLEAN
                else -> MacroTypes.IDENTIFIER
            }
            return
        }

        // Fallback single character
        tokenEnd = tokenStart + 1
        tokenType = TokenType.BAD_CHARACTER
    }

    private fun matchVarExpansion(start: Int): Int {
        if (start >= endOffset || buffer[start] != '%') return start
        var i = start + 1
        if (i >= endOffset) return start

        // Optional variable prefixes @, #, &
        if (buffer[i] == '@') i++
        if (i < endOffset && (buffer[i] == '#' || buffer[i] == '&')) i++

        if (i >= endOffset || !isIdentStart(buffer[i])) return start
        i++
        while (i < endOffset && isIdentPart(buffer[i])) i++

        // Optional array subscript [index] allowing nested %...%
        if (i < endOffset && buffer[i] == '[') {
            var depth = 1
            i++
            while (i < endOffset && depth > 0) {
                val ch = buffer[i]
                if (ch == '\r' || ch == '\n' || ch == '"') return start
                if (ch == '[') depth++
                else if (ch == ']') depth--
                i++
            }
            if (depth != 0) return start
        }

        return if (i < endOffset && buffer[i] == '%') i + 1 else start
    }

    private fun consumeNewline(pos: Int): Int {
        return if (buffer[pos] == '\r' && pos + 1 < endOffset && buffer[pos + 1] == '\n') {
            pos + 2
        } else {
            pos + 1
        }
    }

    private fun peek(offset: Int): Char? {
        val idx = tokenStart + offset
        return if (idx < endOffset) buffer[idx] else null
    }

    private fun isIdentStart(c: Char): Boolean = c in 'a'..'z' || c in 'A'..'Z' || c == '_'
    private fun isIdentPart(c: Char): Boolean = isIdentStart(c) || c in '0'..'9'

    companion object {
        const val STATE_INITIAL = 0
        const val STATE_IN_STRING = 1

        private val TWO_CHAR_OPERATORS = setOf(
            "==", "!=", "<=", ">=", "~=", ":=", "+=", "-=", "*=", "/=", "&&", "||"
        )
        private val SINGLE_CHAR_OPERATORS = setOf(
            '+', '-', '*', '/', '<', '>', '=', '!', '%'
        )
    }
}
