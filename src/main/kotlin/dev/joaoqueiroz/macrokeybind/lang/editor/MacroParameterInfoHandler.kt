package dev.joaoqueiroz.macrokeybind.lang.editor

import com.intellij.lang.parameterInfo.CreateParameterInfoContext
import com.intellij.lang.parameterInfo.ParameterInfoHandler
import com.intellij.lang.parameterInfo.ParameterInfoUIContext
import com.intellij.lang.parameterInfo.ParameterInfoUtils
import com.intellij.lang.parameterInfo.UpdateParameterInfoContext
import com.intellij.openapi.project.DumbAware
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import dev.joaoqueiroz.macrokeybind.lang.model.MacroCommandSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroParameterInfoHandler : ParameterInfoHandler<MacroArgumentList, MacroCommandSpec>, DumbAware {

    override fun findElementForParameterInfo(context: CreateParameterInfoContext): MacroArgumentList? {
        val argList = findEnclosingArgumentList(context.file, context.offset) ?: return null
        val spec = resolveCommandSpec(argList) ?: return null
        context.itemsToShow = arrayOf(spec)
        return argList
    }

    override fun showParameterInfo(element: MacroArgumentList, context: CreateParameterInfoContext) {
        context.showHint(element, element.textRange.startOffset, this)
    }

    override fun findElementForUpdatingParameterInfo(context: UpdateParameterInfoContext): MacroArgumentList? {
        return findEnclosingArgumentList(context.file, context.offset)
    }

    override fun updateParameterInfo(parameterOwner: MacroArgumentList, context: UpdateParameterInfoContext) {
        val index = ParameterInfoUtils.getCurrentParameterIndex(parameterOwner.node, context.offset, MacroTypes.COMMA)
        context.setCurrentParameter(index)
    }

    override fun updateUI(p: MacroCommandSpec, context: ParameterInfoUIContext) {
        val params = parseParameters(p.signature)
        if (params.isEmpty()) {
            context.setupUIComponentPresentation(
                "<no parameters>",
                -1,
                -1,
                !context.isUIComponentEnabled,
                false,
                false,
                context.defaultParameterColor
            )
            return
        }

        val text = params.joinToString(", ")
        val rawIndex = context.currentParameterIndex
        val effectiveIndex = if (rawIndex >= params.size && params.last().contains("...")) {
            params.lastIndex
        } else {
            rawIndex
        }
        val (highlightStart, highlightEnd) = computeHighlightRange(params, effectiveIndex)
        context.setupUIComponentPresentation(
            text,
            highlightStart,
            highlightEnd,
            !context.isUIComponentEnabled,
            false,
            false,
            context.defaultParameterColor
        )
    }

    companion object {
        internal fun findEnclosingArgumentList(file: PsiFile, offset: Int): MacroArgumentList? {
            var argList = ParameterInfoUtils.findParentOfType(file, offset, MacroArgumentList::class.java)
            if (argList == null && offset > 0) {
                argList = ParameterInfoUtils.findParentOfType(file, offset - 1, MacroArgumentList::class.java)
            }
            if (argList == null) return null

            val range = argList.textRange
            if (offset <= range.startOffset) return null
            if (argList.lastChild?.node?.elementType == MacroTypes.RPAREN && offset >= range.endOffset) {
                return null
            }
            return argList
        }

        internal fun resolveCommandSpec(argList: MacroArgumentList): MacroCommandSpec? {
            val parent = argList.parent
            if (parent is MacroCommandCall) {
                val cmdName = parent.commandName ?: return null
                return MacroRegistry.findCommand(cmdName)
            }

            var prev = argList.prevSibling
            while (prev != null) {
                val tt = prev.node.elementType
                if (tt != TokenType.WHITE_SPACE && tt != MacroTypes.NEWLINE) {
                    if (tt == MacroTypes.CONTROL_KEYWORD || tt == MacroTypes.IDENTIFIER) {
                        return MacroRegistry.findCommand(prev.text)
                    }
                    return null
                }
                prev = prev.prevSibling
            }
            return null
        }

        internal fun parseParameters(signature: String): List<String> {
            val openIdx = signature.indexOf('(')
            val closeIdx = signature.lastIndexOf(')')
            if (openIdx < 0 || closeIdx <= openIdx) return emptyList()
            val inner = signature.substring(openIdx + 1, closeIdx).trim()
            if (inner.isEmpty()) return emptyList()
            return inner.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        }

        internal fun computeHighlightRange(params: List<String>, index: Int): Pair<Int, Int> {
            if (index < 0 || index >= params.size) return -1 to -1
            var offset = 0
            for (i in params.indices) {
                val param = params[i]
                if (i == index) {
                    return offset to (offset + param.length)
                }
                offset += param.length + 2 // ", "
            }
            return -1 to -1
        }
    }
}
