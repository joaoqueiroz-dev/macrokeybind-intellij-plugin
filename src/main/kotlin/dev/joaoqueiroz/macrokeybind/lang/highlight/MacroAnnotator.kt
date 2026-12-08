package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.markup.EffectType
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroDoBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroIfBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroUnsafeBlock
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings
import java.awt.Color
import java.awt.Font

class MacroAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        val settings = MacroSettings.getInstance(element.project)
        val targetVersion = settings.targetVersion

        when (element) {
            is MacroCommandCall -> {
                val nameElement = element.commandNameElement ?: return
                val name = nameElement.text
                val spec = MacroRegistry.findCommand(name)
                if (spec != null) {
                    if (!spec.isControlFlow) {
                        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                            .range(nameElement)
                            .textAttributes(MacroSyntaxHighlighter.COMMAND)
                            .create()
                    }
                    if (!targetVersion.supports(spec.versions)) {
                        val supported = MacroVersionSets.formatVersions(spec.versions)
                        holder.newAnnotation(
                            HighlightSeverity.WARNING,
                            "Command '${spec.name}' is not available in ${targetVersion.displayName} (supported: $supported)"
                        ).range(nameElement).create()
                    }
                } else if (settings.warnUnknownCommands) {
                    holder.newAnnotation(
                        HighlightSeverity.WEAK_WARNING,
                        "Unknown MacroKeybind command '$name'"
                    ).range(nameElement).create()
                }
            }

            is MacroIfBlock -> {
                if (!hasDirectKeyword(element, "ENDIF")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed IF block: missing ENDIF"
                    ).range(anchor).create()
                }
            }

            is MacroDoBlock -> {
                if (!hasDirectKeyword(element, "LOOP", "WHILE", "UNTIL")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed DO block: missing LOOP, WHILE, or UNTIL"
                    ).range(anchor).create()
                }
            }

            is MacroForBlock -> {
                if (!hasDirectKeyword(element, "NEXT")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed ${element.firstChild?.text?.uppercase() ?: "FOR"} block: missing NEXT"
                    ).range(anchor).create()
                }
            }

            is MacroUnsafeBlock -> {
                if (!hasDirectKeyword(element, "ENDUNSAFE")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed UNSAFE block: missing ENDUNSAFE"
                    ).range(anchor).create()
                }
            }

            is MacroStringLiteral -> {
                if (settings.renderMinecraftColors) {
                    annotateMinecraftColors(element, holder)
                }
            }

            else -> annotateLeaf(element, holder, settings)
        }
    }

    private fun annotateLeaf(element: PsiElement, holder: AnnotationHolder, settings: MacroSettings) {
        val tt = element.node.elementType
        val targetVersion = settings.targetVersion

        when (tt) {
            MacroTypes.IDENTIFIER -> {
                val parent = element.parent
                if (parent is MacroCommandCall && parent.commandNameElement == element) return

                val text = element.text
                if (text == text.uppercase()) {
                    val envSpec = MacroRegistry.findEnvVar(text)
                    if (envSpec != null) {
                        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                            .range(element)
                            .textAttributes(MacroSyntaxHighlighter.ENV_VAR)
                            .create()
                        if (!targetVersion.supports(envSpec.versions)) {
                            val supported = MacroVersionSets.formatVersions(envSpec.versions)
                            holder.newAnnotation(
                                HighlightSeverity.WARNING,
                                "Environment variable '${envSpec.name}' is not available in ${targetVersion.displayName} (supported: $supported)"
                            ).range(element).create()
                        }
                    }
                }
            }

            MacroTypes.VAR_EXPANSION -> {
                val inner = extractExpandedName(element.text)
                if (inner != null && inner == inner.uppercase() && !inner.startsWith("@") && !inner.startsWith("#") && !inner.startsWith("&")) {
                    val envSpec = MacroRegistry.findEnvVar(inner)
                    if (envSpec != null && !targetVersion.supports(envSpec.versions)) {
                        val supported = MacroVersionSets.formatVersions(envSpec.versions)
                        holder.newAnnotation(
                            HighlightSeverity.WARNING,
                            "Environment variable '${envSpec.name}' is not available in ${targetVersion.displayName} (supported: $supported)"
                        ).range(element).create()
                    }
                }
            }

            MacroTypes.CONTROL_KEYWORD -> {
                val kw = element.text.uppercase()
                val cmdSpec = MacroRegistry.findCommand(kw)
                if (cmdSpec != null && !targetVersion.supports(cmdSpec.versions)) {
                    val supported = MacroVersionSets.formatVersions(cmdSpec.versions)
                    holder.newAnnotation(
                        HighlightSeverity.WARNING,
                        "Keyword '${cmdSpec.name}' is not available in ${targetVersion.displayName} (supported: $supported)"
                    ).range(element).create()
                }

                val parent = element.parent
                val isStray = when (kw) {
                    "ENDIF", "ELSE", "ELSEIF" -> parent !is MacroIfBlock
                    "LOOP", "WHILE", "UNTIL" -> parent !is MacroDoBlock
                    "NEXT" -> parent !is MacroForBlock
                    "ENDUNSAFE" -> parent !is MacroUnsafeBlock
                    else -> false
                }
                if (isStray) {
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unexpected '$kw' without matching opening block"
                    ).range(element).create()
                }
            }
        }
    }

    private fun hasDirectKeyword(block: PsiElement, vararg keywords: String): Boolean {
        var child = block.firstChild
        while (child != null) {
            if (child.node.elementType == MacroTypes.CONTROL_KEYWORD) {
                val text = child.text.uppercase()
                if (keywords.any { it == text }) return true
            }
            child = child.nextSibling
        }
        return false
    }

    private fun extractExpandedName(raw: String): String? {
        if (!raw.startsWith("%") || !raw.endsWith("%") || raw.length < 3) return null
        val inner = raw.substring(1, raw.length - 1)
        val bracketIdx = inner.indexOf('[')
        return if (bracketIdx >= 0) inner.substring(0, bracketIdx) else inner
    }

    private fun annotateMinecraftColors(literal: MacroStringLiteral, holder: AnnotationHolder) {
        var activeColor: Color? = null
        var bold = false
        var italic = false
        var underline = false
        var strikethrough = false

        fun currentAttrs(): TextAttributes? =
            buildColorTextAttributes(activeColor, bold, italic, underline, strikethrough)

        var child = literal.firstChild
        while (child != null) {
            if (child.node.elementType == MacroTypes.STRING_TEXT) {
                val text = child.text
                val baseOffset = child.textRange.startOffset
                var cursor = 0

                for (match in MinecraftColors.COLOR_CODE_REGEX.findAll(text)) {
                    if (match.range.first > cursor) {
                        val attrs = currentAttrs()
                        if (attrs != null) {
                            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                                .range(TextRange(baseOffset + cursor, baseOffset + match.range.first))
                                .enforcedTextAttributes(attrs)
                                .create()
                        }
                    }

                    val codeChar = match.groupValues[1][0].lowercaseChar()
                    val spec = MinecraftColors.find(codeChar)
                    if (spec != null) {
                        if (spec.isColor) {
                            activeColor = spec.editorColor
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
                                    activeColor = null
                                    bold = false
                                    italic = false
                                    underline = false
                                    strikethrough = false
                                }
                            }
                        }
                        val codeAttrs = currentAttrs()
                        if (codeAttrs != null) {
                            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                                .range(TextRange(baseOffset + match.range.first, baseOffset + match.range.last + 1))
                                .enforcedTextAttributes(codeAttrs)
                                .create()
                        }
                    }

                    cursor = match.range.last + 1
                }

                if (cursor < text.length) {
                    val attrs = currentAttrs()
                    if (attrs != null) {
                        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                            .range(TextRange(baseOffset + cursor, baseOffset + text.length))
                            .enforcedTextAttributes(attrs)
                            .create()
                    }
                }
            }
            child = child.nextSibling
        }
    }

    private fun buildColorTextAttributes(
        color: Color?,
        bold: Boolean,
        italic: Boolean,
        underline: Boolean,
        strikethrough: Boolean
    ): TextAttributes? {
        if (color == null && !bold && !italic && !underline && !strikethrough) return null
        val fontType = (if (bold) Font.BOLD else Font.PLAIN) or (if (italic) Font.ITALIC else Font.PLAIN)
        val attrs = TextAttributes(color, null, null, null, fontType)
        if (underline) {
            attrs.effectType = EffectType.LINE_UNDERSCORE
            attrs.effectColor = color
        } else if (strikethrough) {
            attrs.effectType = EffectType.STRIKEOUT
            attrs.effectColor = color
        }
        return attrs
    }
}
