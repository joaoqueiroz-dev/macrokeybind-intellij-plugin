package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.codeInsight.daemon.GutterIconNavigationHandler
import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.util.text.StringUtil
import com.intellij.psi.PsiElement
import com.intellij.psi.TokenType
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.ui.awt.RelativePoint
import com.intellij.util.ui.ColorIcon
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColorCode
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings
import java.util.function.Supplier

class MacroColorLineMarkerProvider : LineMarkerProvider, DumbAware {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        if (element.firstChild != null) return null
        if (!MacroSettings.getInstance(element.project).renderMinecraftColors) return null

        val tt = element.node.elementType
        if (tt == MacroTypes.VAR_EXPANSION || tt == MacroTypes.LINE_COMMENT || tt == MacroTypes.BLOCK_COMMENT) {
            return null
        }

        val stringLiteral = PsiTreeUtil.getParentOfType(element, MacroStringLiteral::class.java, false)
        if (stringLiteral != null) {
            if (tt != MacroTypes.STRING_TEXT) return null
            val firstColor = findFirstColorInString(stringLiteral) ?: return null
            if (firstColor.leaf !== element) return null
            return createMarker(element, firstColor, stringLiteral.text)
        }

        val argList = PsiTreeUtil.getParentOfType(element, MacroArgumentList::class.java, false) ?: return null
        val call = argList.parent as? MacroCommandCall ?: return null
        val cmdName = call.commandName?.uppercase() ?: return null
        if (cmdName !in MinecraftColors.COLOR_TEXT_COMMANDS) return null

        val slice = findUnquotedSliceContaining(argList, element) ?: return null
        val firstColor = findFirstColorInSlice(slice) ?: return null
        if (firstColor.leaf !== element) return null
        return createMarker(element, firstColor, buildSlicePreviewText(slice))
    }

    private fun createMarker(
        leaf: PsiElement,
        hit: ColorHit,
        previewSource: String
    ): LineMarkerInfo<PsiElement> {
        val spec = hit.spec
        val previewHtml = MinecraftColors.renderChatPreviewHtml(previewSource)
        val escapedName = StringUtil.escapeXmlEntities(spec.name)
        val escapedCode = StringUtil.escapeXmlEntities("${hit.sigil}${hit.code}")
        val tooltip = "<html>Minecraft color <b>$escapedCode</b> ($escapedName) — click to pick color<br>$previewHtml</html>"

        val navHandler = GutterIconNavigationHandler<PsiElement> { mouseEvent, elt ->
            val project = elt.project
            val vFile = elt.containingFile?.virtualFile ?: return@GutterIconNavigationHandler
            val doc = FileDocumentManager.getInstance().getDocument(vFile) ?: return@GutterIconNavigationHandler
            val editor = FileEditorManager.getInstance(project).selectedTextEditor?.takeIf {
                it.document == doc && !it.isDisposed
            } ?: return@GutterIconNavigationHandler

            MinecraftColorPicker.showColorPicker(
                project = project,
                editor = editor,
                targetRange = hit.range,
                sigil = hit.sigil,
                initialSpec = spec,
                point = RelativePoint(mouseEvent)
            )
        }

        return LineMarkerInfo(
            leaf,
            hit.range,
            ColorIcon(12, spec.previewColor!!),
            { tooltip },
            navHandler,
            GutterIconRenderer.Alignment.LEFT,
            Supplier { "Minecraft color ${spec.name}" }
        )
    }

    private fun findFirstColorInString(literal: MacroStringLiteral): ColorHit? {
        var child = literal.firstChild
        while (child != null) {
            if (child.node.elementType == MacroTypes.STRING_TEXT) {
                val hit = findFirstColorInLeaf(child)
                if (hit != null) return hit
            }
            child = child.nextSibling
        }
        return null
    }

    private fun findUnquotedSliceContaining(argList: MacroArgumentList, targetLeaf: PsiElement): List<PsiElement>? {
        val children = mutableListOf<PsiElement>()
        var child = argList.firstChild
        while (child != null) {
            children.add(child)
            child = child.nextSibling
        }
        if (children.isEmpty()) return null

        var startIdx = 0
        var endIdx = children.size
        if (children.first().node.elementType == MacroTypes.LPAREN) startIdx++
        if (endIdx > startIdx && children[endIdx - 1].node.elementType == MacroTypes.RPAREN) endIdx--

        var current = mutableListOf<PsiElement>()
        for (i in startIdx until endIdx) {
            val elem = children[i]
            if (elem.node.elementType == MacroTypes.COMMA) {
                if (containsLeaf(current, targetLeaf)) return current
                current = mutableListOf()
            } else {
                current.add(elem)
            }
        }
        return if (containsLeaf(current, targetLeaf)) current else null
    }

    private fun containsLeaf(elements: List<PsiElement>, targetLeaf: PsiElement): Boolean {
        val targetRange = targetLeaf.textRange
        return elements.any { it.textRange.contains(targetRange) }
    }

    private fun findFirstColorInSlice(slice: List<PsiElement>): ColorHit? {
        val leaves = mutableListOf<PsiElement>()
        for (elem in slice) {
            collectLeavesOutsideStrings(elem, leaves)
        }
        for (leaf in leaves) {
            val tt = leaf.node.elementType
            if (tt == MacroTypes.VAR_EXPANSION || tt == MacroTypes.LINE_COMMENT || tt == MacroTypes.BLOCK_COMMENT) {
                continue
            }
            val hit = findFirstColorInLeaf(leaf)
            if (hit != null) return hit
        }
        return null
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

    private fun findFirstColorInLeaf(leaf: PsiElement): ColorHit? {
        val base = leaf.textRange.startOffset
        for (match in MinecraftColors.COLOR_CODE_REGEX.findAll(leaf.text)) {
            val sigil = match.value[0]
            val codeChar = match.groupValues[1][0].lowercaseChar()
            val spec = MinecraftColors.find(codeChar) ?: continue
            if (spec.isColor && spec.previewColor != null) {
                val range = TextRange(base + match.range.first, base + match.range.last + 1)
                return ColorHit(leaf, range, sigil, codeChar, spec)
            }
        }
        return null
    }

    private fun buildSlicePreviewText(slice: List<PsiElement>): String {
        val nonWs = slice.filter {
            val tt = it.node.elementType
            tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE
        }
        if (nonWs.isEmpty()) return ""
        val first = nonWs.first()
        val last = nonWs.last()
        val fileText = first.containingFile.text
        return fileText.substring(first.textRange.startOffset, last.textRange.endOffset)
    }

    private data class ColorHit(
        val leaf: PsiElement,
        val range: TextRange,
        val sigil: Char,
        val code: Char,
        val spec: MinecraftColorCode
    )
}
