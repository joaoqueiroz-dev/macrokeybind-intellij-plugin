package dev.joaoqueiroz.macrokeybind.lang.highlight

import com.intellij.icons.AllIcons
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.ui.ColoredListCellRenderer
import com.intellij.ui.SimpleTextAttributes
import com.intellij.ui.awt.RelativePoint
import com.intellij.util.ui.ColorIcon
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColorCode
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import javax.swing.JList

data class ColorCodeMatch(
    val range: TextRange,
    val sigil: Char,
    val code: Char,
    val spec: MinecraftColorCode
)

object MinecraftColorPicker {

    fun isColorContext(element: PsiElement): Boolean {
        if (PsiTreeUtil.getParentOfType(element, MacroStringLiteral::class.java, false) != null) {
            return true
        }
        val argList = PsiTreeUtil.getParentOfType(element, MacroArgumentList::class.java, false) ?: return false
        val call = argList.parent as? MacroCommandCall ?: return false
        val cmdName = call.commandName?.uppercase() ?: return false
        return cmdName in MinecraftColors.COLOR_TEXT_COMMANDS
    }

    fun findColorCodeAtOffset(file: PsiFile, offset: Int): ColorCodeMatch? {
        if (file.textLength == 0) return null
        val candidates = linkedSetOf<PsiElement>()
        val clamped = offset.coerceIn(0, file.textLength - 1)
        file.findElementAt(clamped)?.let { candidates.add(it) }
        if (offset > 0) {
            file.findElementAt((offset - 1).coerceIn(0, file.textLength - 1))?.let { candidates.add(it) }
        }

        for (leaf in candidates) {
            val tt = leaf.node.elementType
            if (tt == MacroTypes.VAR_EXPANSION || tt == MacroTypes.LINE_COMMENT || tt == MacroTypes.BLOCK_COMMENT) {
                continue
            }
            if (!isColorContext(leaf)) continue

            val base = leaf.textRange.startOffset
            for (match in MinecraftColors.COLOR_CODE_REGEX.findAll(leaf.text)) {
                val start = base + match.range.first
                val end = base + match.range.last + 1
                if (offset in start..end) {
                    val raw = match.value
                    val sigil = raw[0]
                    val codeChar = match.groupValues[1][0].lowercaseChar()
                    val spec = MinecraftColors.find(codeChar) ?: continue
                    return ColorCodeMatch(TextRange(start, end), sigil, codeChar, spec)
                }
            }
        }
        return null
    }

    fun applyColorSelection(
        project: Project,
        document: Document,
        range: TextRange,
        sigil: Char,
        chosen: MinecraftColorCode
    ) {
        val replacement = "$sigil${chosen.code}"
        WriteCommandAction.runWriteCommandAction(project, "Pick Minecraft Color", null, Runnable {
            document.replaceString(range.startOffset, range.endOffset, replacement)
        })
    }

    fun showColorPicker(
        project: Project,
        editor: Editor,
        targetRange: TextRange,
        sigil: Char,
        initialSpec: MinecraftColorCode? = null,
        point: RelativePoint? = null
    ) {
        val builder = JBPopupFactory.getInstance()
            .createPopupChooserBuilder(MinecraftColors.allCodes)
            .setTitle("Minecraft Color & Formatting")
            .setNamerForFiltering { "$sigil${it.code} ${it.name} ${it.hex ?: ""}" }
            .setRenderer(object : ColoredListCellRenderer<MinecraftColorCode>() {
                override fun customizeCellRenderer(
                    list: JList<out MinecraftColorCode>,
                    value: MinecraftColorCode?,
                    index: Int,
                    selected: Boolean,
                    hasFocus: Boolean
                ) {
                    if (value == null) return
                    icon = value.previewColor?.let { ColorIcon(14, it) } ?: AllIcons.Actions.Edit
                    append("$sigil${value.code}  ", SimpleTextAttributes.REGULAR_BOLD_ATTRIBUTES)
                    append(value.name, SimpleTextAttributes.REGULAR_ATTRIBUTES)
                    if (value.hex != null) {
                        append("  ${value.hex}", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                    } else {
                        append("  format", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                    }
                }
            })
            .setItemChosenCallback { chosen ->
                applyColorSelection(project, editor.document, targetRange, sigil, chosen)
            }

        if (initialSpec != null) {
            builder.setSelectedValue(initialSpec, true)
        }

        val popup = builder.createPopup()
        if (point != null) {
            popup.show(point)
        } else {
            popup.showInBestPositionFor(editor)
        }
    }
}
