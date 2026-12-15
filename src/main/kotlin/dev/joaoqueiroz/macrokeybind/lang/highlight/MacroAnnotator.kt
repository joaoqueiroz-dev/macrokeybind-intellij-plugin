package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.markup.EffectType
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.TokenType
import dev.joaoqueiroz.macrokeybind.lang.editor.MacroParameterInfoHandler
import dev.joaoqueiroz.macrokeybind.lang.model.MacroCommandSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersion
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroDoBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroFileInclude
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroIfBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroUnsafeBlock
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings
import java.awt.Color
import java.awt.Font

class MacroAnnotator : Annotator, DumbAware {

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
                        val builder = holder.newAnnotation(
                            HighlightSeverity.WARNING,
                            "Command '${spec.name}' is not available in ${targetVersion.displayName} (supported: $supported)"
                        ).range(nameElement)
                        findReplacementCommand(spec.name, targetVersion)?.let { replacement ->
                            builder.withFix(ReplaceCommandQuickFix(nameElement, replacement))
                        }
                        builder.withFix(SwitchTargetVersionQuickFix(suggestTargetVersion(spec.versions)))
                        builder.create()
                    }
                    checkArgumentArity(element, nameElement, spec, holder)
                } else if (settings.warnUnknownCommands) {
                    holder.newAnnotation(
                        HighlightSeverity.WEAK_WARNING,
                        "Unknown MacroKeybind command '$name'"
                    ).range(nameElement).create()
                }
                if (settings.renderMinecraftColors && name.uppercase() in MinecraftColors.COLOR_TEXT_COMMANDS) {
                    annotateUnquotedColorArguments(element.argumentList, holder)
                }
            }

            is MacroIfBlock -> {
                if (!hasDirectKeyword(element, "ENDIF")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed IF block: missing ENDIF"
                    ).range(anchor)
                        .withFix(InsertClosingBlockQuickFix(element, "ENDIF"))
                        .create()
                }
            }

            is MacroDoBlock -> {
                if (!hasDirectKeyword(element, "LOOP", "WHILE", "UNTIL")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed DO block: missing LOOP, WHILE, or UNTIL"
                    ).range(anchor)
                        .withFix(InsertClosingBlockQuickFix(element, "LOOP"))
                        .create()
                }
            }

            is MacroForBlock -> {
                if (!hasDirectKeyword(element, "NEXT")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed ${element.firstChild?.text?.uppercase() ?: "FOR"} block: missing NEXT"
                    ).range(anchor)
                        .withFix(InsertClosingBlockQuickFix(element, "NEXT"))
                        .create()
                }
            }

            is MacroUnsafeBlock -> {
                if (!hasDirectKeyword(element, "ENDUNSAFE")) {
                    val anchor = element.firstChild ?: element
                    holder.newAnnotation(
                        HighlightSeverity.ERROR,
                        "Unclosed UNSAFE block: missing ENDUNSAFE"
                    ).range(anchor)
                        .withFix(InsertClosingBlockQuickFix(element, "ENDUNSAFE"))
                        .create()
                }
            }

            is MacroFileInclude -> {
                val path = element.includePath
                val relRange = element.pathRangeInElement
                if (path != null && relRange != null && element.reference?.resolve() == null) {
                    val docRange = TextRange(
                        element.textRange.startOffset + relRange.startOffset,
                        element.textRange.startOffset + relRange.endOffset
                    )
                    holder.newAnnotation(
                        HighlightSeverity.WARNING,
                        "Unresolved macro include '$path'"
                    ).range(docRange)
                        .withFix(CreateMacroIncludeQuickFix(path))
                        .create()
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
                            ).range(element)
                                .withFix(SwitchTargetVersionQuickFix(suggestTargetVersion(envSpec.versions)))
                                .create()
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
                        ).range(element)
                            .withFix(SwitchTargetVersionQuickFix(suggestTargetVersion(envSpec.versions)))
                            .create()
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
                    ).range(element)
                        .withFix(SwitchTargetVersionQuickFix(suggestTargetVersion(cmdSpec.versions)))
                        .create()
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
        val state = ColorState()
        var child = literal.firstChild
        while (child != null) {
            if (child.node.elementType == MacroTypes.STRING_TEXT) {
                annotateColorRun(child.text, child.textRange.startOffset, state, holder)
            }
            child = child.nextSibling
        }
    }

    private fun annotateUnquotedColorArguments(argList: MacroArgumentList?, holder: AnnotationHolder) {
        if (argList == null) return
        val children = mutableListOf<PsiElement>()
        var child = argList.firstChild
        while (child != null) {
            children.add(child)
            child = child.nextSibling
        }
        if (children.isEmpty()) return

        var startIdx = 0
        var endIdx = children.size
        if (children.first().node.elementType == MacroTypes.LPAREN) startIdx++
        if (endIdx > startIdx && children[endIdx - 1].node.elementType == MacroTypes.RPAREN) endIdx--

        val slices = mutableListOf<List<PsiElement>>()
        var currentSlice = mutableListOf<PsiElement>()
        for (i in startIdx until endIdx) {
            val elem = children[i]
            if (elem.node.elementType == MacroTypes.COMMA) {
                slices.add(currentSlice)
                currentSlice = mutableListOf()
            } else {
                currentSlice.add(elem)
            }
        }
        slices.add(currentSlice)

        val fileText = argList.containingFile.text
        for (slice in slices) {
            val nonWs = slice.filter {
                val tt = it.node.elementType
                tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE
            }
            if (nonWs.isEmpty()) continue
            if (nonWs.all { it is MacroStringLiteral }) continue

            val leaves = mutableListOf<PsiElement>()
            for (elem in slice) {
                collectLeavesOutsideStrings(elem, leaves)
            }
            if (leaves.isEmpty()) continue

            val hasColorCode = leaves.any { leaf ->
                leaf.node.elementType != MacroTypes.VAR_EXPANSION &&
                    MinecraftColors.containsColorCode(leaf.text)
            }
            if (!hasColorCode) continue

            val state = ColorState()
            var runStart = -1
            var runEnd = -1

            fun flushRun() {
                if (runStart >= 0 && runEnd > runStart) {
                    annotateColorRun(fileText.substring(runStart, runEnd), runStart, state, holder)
                }
                runStart = -1
                runEnd = -1
            }

            for (leaf in leaves) {
                val tt = leaf.node.elementType
                if (tt == MacroTypes.VAR_EXPANSION || tt == MacroTypes.LINE_COMMENT || tt == MacroTypes.BLOCK_COMMENT) {
                    flushRun()
                } else if (tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE) {
                    val range = leaf.textRange
                    if (runStart < 0) {
                        runStart = range.startOffset
                    }
                    runEnd = range.endOffset
                } else if (runStart >= 0) {
                    runEnd = leaf.textRange.endOffset
                }
            }
            flushRun()
        }
    }

    private fun collectLeavesOutsideStrings(element: PsiElement, out: MutableList<PsiElement>) {
        if (element is MacroStringLiteral) return
        val firstChild = element.firstChild
        if (firstChild == null) {
            out.add(element)
            return
        }
        var child: PsiElement? = firstChild
        while (child != null) {
            collectLeavesOutsideStrings(child, out)
            child = child.nextSibling
        }
    }

    private fun annotateColorRun(
        text: String,
        baseOffset: Int,
        state: ColorState,
        holder: AnnotationHolder
    ) {
        var cursor = 0
        for (match in MinecraftColors.COLOR_CODE_REGEX.findAll(text)) {
            if (match.range.first > cursor) {
                state.currentAttrs()?.let { attrs ->
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .range(TextRange(baseOffset + cursor, baseOffset + match.range.first))
                        .enforcedTextAttributes(attrs)
                        .create()
                }
            }

            val codeChar = match.groupValues[1][0].lowercaseChar()
            val spec = MinecraftColors.find(codeChar)
            if (spec != null) {
                state.applyCode(codeChar, spec.isColor, spec.editorColor)
                state.currentAttrs()?.let { codeAttrs ->
                    holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                        .range(TextRange(baseOffset + match.range.first, baseOffset + match.range.last + 1))
                        .enforcedTextAttributes(codeAttrs)
                        .create()
                }
            }

            cursor = match.range.last + 1
        }

        if (cursor < text.length) {
            state.currentAttrs()?.let { attrs ->
                holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                    .range(TextRange(baseOffset + cursor, baseOffset + text.length))
                    .enforcedTextAttributes(attrs)
                    .create()
            }
        }
    }

    private fun checkArgumentArity(
        call: MacroCommandCall,
        nameElement: PsiElement,
        spec: MacroCommandSpec,
        holder: AnnotationHolder
    ) {
        val params = MacroParameterInfoHandler.parseParameters(spec.signature)
        val minArgs = if (spec.name == "LOG" || !spec.takesArguments) {
            0
        } else {
            params.count { it.startsWith("<") }
        }
        val maxArgs = if (params.any { it.contains("...") } || spec.name in FREE_TEXT_COMMANDS) {
            Int.MAX_VALUE
        } else {
            params.size
        }

        val argList = call.argumentList
        val argCount = countArguments(argList)
        val target = argList ?: nameElement

        if (argCount < minArgs) {
            holder.newAnnotation(
                HighlightSeverity.WARNING,
                "Command '${spec.name}' expects at least $minArgs argument(s): ${spec.signature}"
            ).range(target).create()
        } else if (argCount > maxArgs) {
            holder.newAnnotation(
                HighlightSeverity.WARNING,
                "Too many arguments for '${spec.name}' (expected at most $maxArgs): ${spec.signature}"
            ).range(target).create()
        }
    }

    private fun countArguments(argList: MacroArgumentList?): Int {
        if (argList == null) return 0
        var hasContent = false
        var commaCount = 0
        var child = argList.firstChild
        while (child != null) {
            val tt = child.node.elementType
            if (tt == MacroTypes.COMMA) {
                commaCount++
                hasContent = true
            } else if (tt != MacroTypes.LPAREN &&
                tt != MacroTypes.RPAREN &&
                tt != TokenType.WHITE_SPACE &&
                tt != MacroTypes.NEWLINE
            ) {
                hasContent = true
            }
            child = child.nextSibling
        }
        return if (!hasContent) 0 else commaCount + 1
    }

    private fun findReplacementCommand(commandName: String, targetVersion: TargetVersion): String? {
        return when (targetVersion) {
            TargetVersion.V1_12_2 -> when (commandName.uppercase()) {
                "TEXTUREPACK" -> "RESOURCEPACKS"
                "ACHIEVEMENTGET" -> "TOAST"
                else -> null
            }
            TargetVersion.V1_5_2 -> when (commandName.uppercase()) {
                "RESOURCEPACKS" -> "TEXTUREPACK"
                "TOAST" -> "ACHIEVEMENTGET"
                else -> null
            }
            TargetVersion.V1_8 -> when (commandName.uppercase()) {
                "TOAST" -> "ACHIEVEMENTGET"
                else -> null
            }
            TargetVersion.ALL -> null
        }
    }

    private fun suggestTargetVersion(supported: Set<MacroVersion>): TargetVersion {
        return if (supported.size == 1) {
            when (supported.first()) {
                MacroVersion.V1_5_2 -> TargetVersion.V1_5_2
                MacroVersion.V1_8 -> TargetVersion.V1_8
                MacroVersion.V1_12_2 -> TargetVersion.V1_12_2
            }
        } else {
            TargetVersion.ALL
        }
    }

    companion object {
        private val FREE_TEXT_COMMANDS = setOf(
            "LOG", "LOGTO", "ECHO", "MODIFY", "POPUPMESSAGE", "EXEC", "RUN", "BIND", "PROMPT", "TITLE", "TYPE"
        )
    }

    private class ColorState {
        private var activeColor: Color? = null
        private var bold = false
        private var italic = false
        private var underline = false
        private var strikethrough = false

        fun applyCode(codeChar: Char, isColor: Boolean, editorColor: Color?) {
            if (isColor) {
                activeColor = editorColor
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
        }

        fun currentAttrs(): TextAttributes? {
            if (activeColor == null && !bold && !italic && !underline && !strikethrough) return null
            val fontType = (if (bold) Font.BOLD else Font.PLAIN) or (if (italic) Font.ITALIC else Font.PLAIN)
            val attrs = TextAttributes(activeColor, null, null, null, fontType)
            if (underline) {
                attrs.effectType = EffectType.LINE_UNDERSCORE
                attrs.effectColor = activeColor
            } else if (strikethrough) {
                attrs.effectType = EffectType.STRIKEOUT
                attrs.effectColor = activeColor
            }
            return attrs
        }
    }
}
