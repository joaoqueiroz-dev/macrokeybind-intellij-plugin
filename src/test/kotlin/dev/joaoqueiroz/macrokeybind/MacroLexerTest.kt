package dev.joaoqueiroz.macrokeybind

import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import dev.joaoqueiroz.macrokeybind.lang.lexer.MacroLexer
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MacroLexerTest {

    private fun tokenize(input: String): List<Pair<IElementType, String>> {
        val lexer = MacroLexer()
        lexer.start(input)
        val tokens = mutableListOf<Pair<IElementType, String>>()
        while (lexer.tokenType != null) {
            val tt = lexer.tokenType!!
            val text = input.substring(lexer.tokenStart, lexer.tokenEnd)
            assertTrue("Lexer did not advance at offset ${lexer.tokenStart}", lexer.tokenEnd > lexer.tokenStart)
            tokens.add(tt to text)
            lexer.advance()
        }
        return tokens
    }

    @Test
    fun `lexes script delimiters includes and parameters`() {
        val tokens = tokenize("\$\${ \$\$<helper.mkb> PICK(\$\$i:d) ECHO(\$\$?) \$\$[reason] }\$\$")
            .filter { it.first != TokenType.WHITE_SPACE }

        assertEquals(MacroTypes.SCRIPT_OPEN to "\$\${", tokens[0])
        assertEquals(MacroTypes.FILE_INCLUDE to "\$\$<helper.mkb>", tokens[1])
        assertEquals(MacroTypes.IDENTIFIER to "PICK", tokens[2])
        assertEquals(MacroTypes.LPAREN to "(", tokens[3])
        assertEquals(MacroTypes.PARAMETER to "\$\$i:d", tokens[4])
        assertEquals(MacroTypes.RPAREN to ")", tokens[5])
        assertEquals(MacroTypes.IDENTIFIER to "ECHO", tokens[6])
        assertEquals(MacroTypes.LPAREN to "(", tokens[7])
        assertEquals(MacroTypes.PARAMETER to "\$\$?", tokens[8])
        assertEquals(MacroTypes.RPAREN to ")", tokens[9])
        assertEquals(MacroTypes.PARAMETER to "\$\$[reason]", tokens[10])
        assertEquals(MacroTypes.SCRIPT_CLOSE to "}\$\$", tokens[11])
    }

    @Test
    fun `lexes strings with escapes and variable expansions`() {
        val tokens = tokenize("LOG(\"HP: %HEALTH%\\nCount: %#count%\")")
        assertEquals(
            listOf(
                MacroTypes.IDENTIFIER to "LOG",
                MacroTypes.LPAREN to "(",
                MacroTypes.STRING_OPEN to "\"",
                MacroTypes.STRING_TEXT to "HP: ",
                MacroTypes.VAR_EXPANSION to "%HEALTH%",
                MacroTypes.STRING_ESCAPE to "\\n",
                MacroTypes.STRING_TEXT to "Count: ",
                MacroTypes.VAR_EXPANSION to "%#count%",
                MacroTypes.STRING_CLOSE to "\"",
                MacroTypes.RPAREN to ")"
            ),
            tokens
        )
    }

    @Test
    fun `lexes variables durations comments and operators`() {
        val input = """
            // line comment
            /* block comment */
            @flag = true
            @#globalNum += 10
            &msg := "hi"
            WAIT(500ms)
            WAIT(2t)
        """.trimIndent()
        val tokens = tokenize(input).filter { it.first != TokenType.WHITE_SPACE && it.first != MacroTypes.NEWLINE }

        assertTrue(tokens.contains(MacroTypes.LINE_COMMENT to "// line comment"))
        assertTrue(tokens.contains(MacroTypes.BLOCK_COMMENT to "/* block comment */"))
        assertTrue(tokens.contains(MacroTypes.GLOBAL_VAR to "@flag"))
        assertTrue(tokens.contains(MacroTypes.BOOLEAN to "true"))
        assertTrue(tokens.contains(MacroTypes.GLOBAL_VAR to "@#globalNum"))
        assertTrue(tokens.contains(MacroTypes.OPERATOR to "+="))
        assertTrue(tokens.contains(MacroTypes.NUMBER to "10"))
        assertTrue(tokens.contains(MacroTypes.LOCAL_VAR to "&msg"))
        assertTrue(tokens.contains(MacroTypes.OPERATOR to ":="))
        assertTrue(tokens.contains(MacroTypes.DURATION to "500ms"))
        assertTrue(tokens.contains(MacroTypes.DURATION to "2t"))
    }
}
