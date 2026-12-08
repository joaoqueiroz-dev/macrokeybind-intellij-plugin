package dev.joaoqueiroz.macrokeybind.lang.model

import com.intellij.openapi.util.text.StringUtil
import com.intellij.ui.JBColor
import java.awt.Color

data class MinecraftColorCode(
    val code: Char,
    val name: String,
    val isColor: Boolean,
    val hex: String?,
    val previewColor: Color?,
    val editorColor: Color?
)

object MinecraftColors {

    private fun colorCode(
        code: Char,
        name: String,
        hex: String,
        lightRgb: Int,
        darkRgb: Int
    ): MinecraftColorCode {
        val officialRgb = hex.removePrefix("#").toInt(16)
        return MinecraftColorCode(
            code = code,
            name = name,
            isColor = true,
            hex = hex,
            previewColor = Color(officialRgb),
            editorColor = JBColor(Color(lightRgb), Color(darkRgb))
        )
    }

    private fun formatCode(code: Char, name: String): MinecraftColorCode = MinecraftColorCode(
        code = code,
        name = name,
        isColor = false,
        hex = null,
        previewColor = null,
        editorColor = null
    )

    val allCodes: List<MinecraftColorCode> = listOf(
        colorCode('0', "Black", "#000000", 0x000000, 0x6E6E6E),
        colorCode('1', "Dark Blue", "#0000AA", 0x0000AA, 0x4F7BFF),
        colorCode('2', "Dark Green", "#00AA00", 0x008800, 0x2ECC71),
        colorCode('3', "Dark Aqua", "#00AAAA", 0x008B8B, 0x00B8B8),
        colorCode('4', "Dark Red", "#AA0000", 0xAA0000, 0xE04F5F),
        colorCode('5', "Dark Purple", "#AA00AA", 0x8E24AA, 0xC678DD),
        colorCode('6', "Gold", "#FFAA00", 0xB87300, 0xFFAA00),
        colorCode('7', "Gray", "#AAAAAA", 0x6E6E6E, 0xAAAAAA),
        colorCode('8', "Dark Gray", "#555555", 0x555555, 0x888888),
        colorCode('9', "Blue", "#5555FF", 0x2F49D1, 0x5577FF),
        colorCode('a', "Green", "#55FF55", 0x1E8E3E, 0x55FF55),
        colorCode('b', "Aqua", "#55FFFF", 0x00838F, 0x55FFFF),
        colorCode('c', "Red", "#FF5555", 0xC62828, 0xFF5555),
        colorCode('d', "Light Purple", "#FF55FF", 0xAD1457, 0xFF55FF),
        colorCode('e', "Yellow", "#FFFF55", 0x9E7B00, 0xFFFF55),
        colorCode('f', "White", "#FFFFFF", 0x333333, 0xFFFFFF),
        formatCode('k', "Obfuscated"),
        formatCode('l', "Bold"),
        formatCode('m', "Strikethrough"),
        formatCode('n', "Underline"),
        formatCode('o', "Italic"),
        formatCode('r', "Reset")
    )

    private val codeMap: Map<Char, MinecraftColorCode> = allCodes.associateBy { it.code.lowercaseChar() }

    val COLOR_CODE_REGEX = Regex("""[&§]([0-9a-fk-orA-FK-OR])""")

    val COLOR_TEXT_COMMANDS: Set<String> = setOf(
        "LOG",
        "LOGTO",
        "ECHO",
        "MODIFY",
        "POPUPMESSAGE",
        "TITLE",
        "SETLABEL",
        "ACHIEVEMENTGET",
        "TOAST"
    )

    fun find(code: Char): MinecraftColorCode? = codeMap[code.lowercaseChar()]

    fun containsColorCode(text: CharSequence): Boolean = COLOR_CODE_REGEX.containsMatchIn(text)

    fun renderChatPreviewHtml(rawStringText: String): String {
        var content = rawStringText
        if (content.startsWith("\"")) content = content.substring(1)
        if (content.endsWith("\"") && content.isNotEmpty()) content = content.substring(0, content.length - 1)

        var activeHex = "#FFFFFF"
        var bold = false
        var italic = false
        var underline = false
        var strikethrough = false

        val sb = StringBuilder()
        sb.append("<div style='background-color:#1A1A1A; color:#FFFFFF; padding:6px 10px; font-family:monospace;'>")

        fun appendSegment(seg: String) {
            if (seg.isEmpty()) return
            val escaped = StringUtil.escapeXmlEntities(seg)
            sb.append("<span style='color:").append(activeHex).append(";'>")
            if (bold) sb.append("<b>")
            if (italic) sb.append("<i>")
            if (underline) sb.append("<u>")
            if (strikethrough) sb.append("<s>")
            sb.append(escaped)
            if (strikethrough) sb.append("</s>")
            if (underline) sb.append("</u>")
            if (italic) sb.append("</i>")
            if (bold) sb.append("</b>")
            sb.append("</span>")
        }

        var cursor = 0
        for (match in COLOR_CODE_REGEX.findAll(content)) {
            if (match.range.first > cursor) {
                appendSegment(content.substring(cursor, match.range.first))
            }
            val codeChar = match.groupValues[1][0].lowercaseChar()
            val spec = find(codeChar)
            if (spec != null) {
                if (spec.isColor) {
                    activeHex = spec.hex ?: "#FFFFFF"
                    bold = false
                    italic = false
                    underline = false
                    strikethrough = false
                } else {
                    when (codeChar) {
                        'l' -> bold = true
                        'o' -> italic = true
                        'n' -> underline = true
                        'm' -> strikethrough = true
                        'r' -> {
                            activeHex = "#FFFFFF"
                            bold = false
                            italic = false
                            underline = false
                            strikethrough = false
                        }
                    }
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < content.length) {
            appendSegment(content.substring(cursor))
        }

        sb.append("</div>")
        return sb.toString()
    }
}
