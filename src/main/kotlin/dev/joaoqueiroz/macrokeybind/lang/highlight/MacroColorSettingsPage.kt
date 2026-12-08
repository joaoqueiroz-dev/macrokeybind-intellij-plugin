package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import javax.swing.Icon

class MacroColorSettingsPage : ColorSettingsPage {

    override fun getIcon(): Icon = MacroIcons.FILE

    override fun getHighlighter(): SyntaxHighlighter = MacroSyntaxHighlighter()

    override fun getDemoText(): String = """
        // Auto-heal and inventory helper macro
        /* Supports 1.5.2, 1.8 and 1.12.2 */
        $${'$'}{
            ${'$'}${'$'}<helper.mkb>
            @active = true
            #threshold = 10
            &prefix = "&a[Macro]&f"

            IF(<env>HEALTH</env> < #threshold)
                <cmd>ECHO</cmd>("/heal")
                <cmd>LOG</cmd>("%&prefix% Healed at %HEALTH% HP\nNext check soon!")
                <cmd>WAIT</cmd>(500ms)
            ELSE
                <cmd>PICK</cmd>(${'$'}${'$'}i)
            ENDIF

            DO(3)
                <cmd>KEY</cmd>(attack)
                <cmd>WAIT</cmd>(2t)
            LOOP
        }${'$'}${'$'}
    """.trimIndent()

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey> = mapOf(
        "cmd" to MacroSyntaxHighlighter.COMMAND,
        "env" to MacroSyntaxHighlighter.ENV_VAR
    )

    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = DESCRIPTORS

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getDisplayName(): String = "MacroKeybind"

    companion object {
        private val DESCRIPTORS = arrayOf(
            AttributesDescriptor("Script delimiters (\$${'$'}{, }\$\$)", MacroSyntaxHighlighter.SCRIPT_DELIMITER),
            AttributesDescriptor("Control keywords (IF, DO, FOR)", MacroSyntaxHighlighter.CONTROL_KEYWORD),
            AttributesDescriptor("Built-in commands", MacroSyntaxHighlighter.COMMAND),
            AttributesDescriptor("Environment variables", MacroSyntaxHighlighter.ENV_VAR),
            AttributesDescriptor("Global variables (@var, @#num, @&str)", MacroSyntaxHighlighter.GLOBAL_VAR),
            AttributesDescriptor("Local variables (#num, &str)", MacroSyntaxHighlighter.LOCAL_VAR),
            AttributesDescriptor("Variable expansions (%VAR%)", MacroSyntaxHighlighter.VAR_EXPANSION),
            AttributesDescriptor("Interactive parameters (\$\$?, \$\$i, \$\$[...])", MacroSyntaxHighlighter.PARAMETER),
            AttributesDescriptor("File includes (\$\$<file>)", MacroSyntaxHighlighter.FILE_INCLUDE),
            AttributesDescriptor("Strings", MacroSyntaxHighlighter.STRING),
            AttributesDescriptor("String escape sequences", MacroSyntaxHighlighter.STRING_ESCAPE),
            AttributesDescriptor("Numbers", MacroSyntaxHighlighter.NUMBER),
            AttributesDescriptor("Durations (500ms, 2t)", MacroSyntaxHighlighter.DURATION),
            AttributesDescriptor("Booleans", MacroSyntaxHighlighter.BOOLEAN),
            AttributesDescriptor("Operators", MacroSyntaxHighlighter.OPERATOR),
            AttributesDescriptor("Parentheses", MacroSyntaxHighlighter.PARENTHESES),
            AttributesDescriptor("Brackets", MacroSyntaxHighlighter.BRACKETS),
            AttributesDescriptor("Commas", MacroSyntaxHighlighter.COMMA),
            AttributesDescriptor("Semicolons and separators", MacroSyntaxHighlighter.SEMICOLON),
            AttributesDescriptor("Line comments", MacroSyntaxHighlighter.LINE_COMMENT),
            AttributesDescriptor("Block comments", MacroSyntaxHighlighter.BLOCK_COMMENT),
            AttributesDescriptor("Bad character", MacroSyntaxHighlighter.BAD_CHARACTER)
        )
    }
}
