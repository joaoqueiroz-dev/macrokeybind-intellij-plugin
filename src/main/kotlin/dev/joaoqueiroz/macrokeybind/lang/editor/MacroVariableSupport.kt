package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroAssignment
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

data class VariableOccurrence(
    val range: TextRange,
    val name: String,
    val isWrite: Boolean
)

object MacroVariableSupport {

    fun findVariableAtOffset(file: PsiFile, offset: Int): VariableOccurrence? {
        if (file.textLength == 0) return null
        val candidates = linkedSetOf<PsiElement>()
        val clamped = offset.coerceIn(0, file.textLength - 1)
        file.findElementAt(clamped)?.let { candidates.add(it) }
        if (offset > 0) {
            file.findElementAt((offset - 1).coerceIn(0, file.textLength - 1))?.let { candidates.add(it) }
        }

        for (leaf in candidates) {
            extractOccurrenceFromLeaf(leaf)?.let { return it }
        }
        return null
    }

    fun findAllOccurrences(file: PsiFile, targetName: String): List<VariableOccurrence> {
        val result = mutableListOf<VariableOccurrence>()
        fun visit(el: PsiElement) {
            if (el.firstChild == null) {
                val occ = extractOccurrenceFromLeaf(el)
                if (occ != null && occ.name.equals(targetName, ignoreCase = true)) {
                    result.add(occ)
                }
            } else {
                var child = el.firstChild
                while (child != null) {
                    visit(child)
                    child = child.nextSibling
                }
            }
        }
        visit(file)
        return result
    }

    fun normalizeNewName(oldName: String, rawNewName: String): String? {
        val trimmed = rawNewName.trim()
        if (trimmed.isEmpty()) return null
        if (!VALID_INPUT_REGEX.matches(trimmed)) return null

        val oldPrefix = extractPrefix(oldName)
        val hasPrefix = trimmed.startsWith("@") || trimmed.startsWith("#") || trimmed.startsWith("&")
        val candidate = if (hasPrefix) trimmed else "$oldPrefix$trimmed"
        return if (VALID_FULL_VAR_REGEX.matches(candidate)) candidate else null
    }

    fun renameVariable(
        project: Project,
        document: Document,
        file: PsiFile,
        oldName: String,
        rawNewName: String
    ): Int {
        val normalized = normalizeNewName(oldName, rawNewName) ?: return 0
        val occurrences = findAllOccurrences(file, oldName)
            .sortedByDescending { it.range.startOffset }
        if (occurrences.isEmpty()) return 0

        WriteCommandAction.runWriteCommandAction(project, "Rename Macro Variable '$oldName'", null, Runnable {
            for (occ in occurrences) {
                document.replaceString(occ.range.startOffset, occ.range.endOffset, normalized)
            }
        })
        return occurrences.size
    }

    private fun extractOccurrenceFromLeaf(leaf: PsiElement): VariableOccurrence? {
        val tt = leaf.node.elementType
        return when (tt) {
            MacroTypes.GLOBAL_VAR -> VariableOccurrence(leaf.textRange, leaf.text, isWriteOccurrence(leaf))
            MacroTypes.LOCAL_VAR -> {
                if (isUnquotedColorToken(leaf)) return null
                VariableOccurrence(leaf.textRange, leaf.text, isWriteOccurrence(leaf))
            }
            MacroTypes.VAR_EXPANSION -> {
                val raw = leaf.text
                if (!raw.startsWith("%") || !raw.endsWith("%") || raw.length < 3) return null
                val inner = raw.substring(1, raw.length - 1)
                val bracketIdx = inner.indexOf('[')
                val varName = if (bracketIdx >= 0) inner.substring(0, bracketIdx) else inner
                if (!varName.startsWith("@") && !varName.startsWith("#") && !varName.startsWith("&")) {
                    return null
                }
                val start = leaf.textRange.startOffset + 1
                VariableOccurrence(TextRange(start, start + varName.length), varName, isWrite = false)
            }
            else -> null
        }
    }

    private fun isUnquotedColorToken(leaf: PsiElement): Boolean {
        if (PsiTreeUtil.getParentOfType(leaf, MacroStringLiteral::class.java, false) != null) return false
        val argList = PsiTreeUtil.getParentOfType(leaf, MacroArgumentList::class.java, false) ?: return false
        val call = argList.parent as? MacroCommandCall ?: return false
        val cmdName = call.commandName?.uppercase() ?: return false
        return cmdName in MinecraftColors.COLOR_TEXT_COMMANDS && MinecraftColors.containsColorCode(leaf.text)
    }

    private fun isWriteOccurrence(leaf: PsiElement): Boolean {
        val parent = leaf.parent
        val varHolder = if (parent?.node?.elementType == MacroTypes.VARIABLE_REF) parent else leaf

        val assignment = PsiTreeUtil.getParentOfType(varHolder, MacroAssignment::class.java, false)
        if (assignment != null) {
            var child = assignment.firstChild
            while (child != null) {
                if (child === varHolder || PsiTreeUtil.isAncestor(child, leaf, false)) {
                    return true
                }
                if (child.node.elementType == MacroTypes.OPERATOR) {
                    break
                }
                child = child.nextSibling
            }
        }

        val argList = PsiTreeUtil.getParentOfType(leaf, MacroArgumentList::class.java, false) ?: return false
        val owner = argList.parent
        if (owner is MacroForBlock && owner.firstChild?.text?.equals("FOR", ignoreCase = true) == true) {
            return argumentIndexOf(argList, leaf.textRange.startOffset) == 0
        }
        if (owner is MacroCommandCall) {
            val cmdName = owner.commandName?.uppercase() ?: return false
            val writeIndices = WRITE_COMMAND_ARG_INDICES[cmdName] ?: return false
            return argumentIndexOf(argList, leaf.textRange.startOffset) in writeIndices
        }
        return false
    }

    private fun argumentIndexOf(argList: MacroArgumentList, offset: Int): Int {
        var idx = 0
        var child = argList.firstChild
        while (child != null && child.textRange.startOffset < offset) {
            if (child.node.elementType == MacroTypes.COMMA) {
                idx++
            }
            child = child.nextSibling
        }
        return idx
    }

    private fun extractPrefix(varName: String): String = when {
        varName.startsWith("@#") -> "@#"
        varName.startsWith("@&") -> "@&"
        varName.startsWith("@") -> "@"
        varName.startsWith("#") -> "#"
        varName.startsWith("&") -> "&"
        else -> ""
    }

    private val VALID_INPUT_REGEX = Regex("""^(@[#&]?|[#&])?[A-Za-z_][A-Za-z0-9_]*$""")
    private val VALID_FULL_VAR_REGEX = Regex("""^(@[#&]?|[#&])[A-Za-z_][A-Za-z0-9_]*$""")

    private val WRITE_COMMAND_ARG_INDICES: Map<String, Set<Int>> = mapOf(
        "SET" to setOf(0),
        "UNSET" to setOf(0),
        "TOGGLE" to setOf(0),
        "INC" to setOf(0),
        "DEC" to setOf(0),
        "PUSH" to setOf(0),
        "PUT" to setOf(0),
        "POP" to setOf(0, 1),
        "REPLACE" to setOf(0),
        "REGEXREPLACE" to setOf(0),
        "LCASE" to setOf(0),
        "UCASE" to setOf(0),
        "STRIP" to setOf(0),
        "ARRAYSIZE" to setOf(1),
        "INDEXOF" to setOf(1),
        "SPLIT" to setOf(2),
        "JOIN" to setOf(2),
        "GETSLOT" to setOf(1),
        "GETSLOTITEM" to setOf(1, 2, 3),
        "GETSLOTITEMEXT" to setOf(1, 2, 3, 4),
        "GETITEMINFO" to setOf(1)
    )
}
