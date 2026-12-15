package dev.joaoqueiroz.macrokeybind.lang.completion

import com.intellij.codeInsight.AutoPopupController
import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionType
import com.intellij.codeInsight.completion.CompletionUtilCore
import com.intellij.codeInsight.completion.InsertHandler
import com.intellij.codeInsight.completion.PrioritizedLookupElement
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.intellij.util.ui.ColorIcon
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.MacroLanguage
import dev.joaoqueiroz.macrokeybind.lang.model.MacroCommandSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersion
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftColors
import dev.joaoqueiroz.macrokeybind.lang.model.MinecraftItems
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroAssignment
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroIncludeResolver
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroStringLiteral
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes
import dev.joaoqueiroz.macrokeybind.settings.MacroSettings

class MacroCompletionContributor : CompletionContributor() {

    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().withLanguage(MacroLanguage),
            MacroCompletionProvider()
        )
    }

    private class MacroCompletionProvider : CompletionProvider<CompletionParameters>() {

        override fun addCompletions(
            parameters: CompletionParameters,
            context: ProcessingContext,
            result: CompletionResultSet
        ) {
            val position = parameters.position
            val tt = position.node.elementType
            if (tt == MacroTypes.LINE_COMMENT || tt == MacroTypes.BLOCK_COMMENT) return

            val file = position.containingFile
            val project = file.project
            val targetVersion = MacroSettings.getInstance(project).targetVersion
            val offset = parameters.offset
            val docText = parameters.editor.document.charsSequence
            val lineStart = findLineStart(docText, offset)
            val linePrefix = docText.subSequence(lineStart, offset).toString()

            // 1. Inside %...% variable expansion (works both outside and inside strings)
            val varExpMatch = VAR_EXPANSION_PREFIX_REGEX.find(linePrefix)
            if (varExpMatch != null) {
                val prefix = varExpMatch.groupValues[1]
                val expResult = result.withPrefixMatcher(prefix)
                addEnvVarCompletions(expResult, targetVersion, appendClosingPercent = true)
                addUserVarCompletions(expResult, file, appendClosingPercent = true)
                return
            }

            // 1b. File includes $$<file.txt> / $$<file.mkb>
            val includeMatch = FILE_INCLUDE_PREFIX_REGEX.find(linePrefix)
            if (includeMatch != null) {
                val prefix = includeMatch.groupValues[1]
                val incResult = result.withPrefixMatcher(prefix)
                val candidates = MacroIncludeResolver.collectCandidatePaths(file)
                for (path in candidates) {
                    val elem = LookupElementBuilder.create(path)
                        .withIcon(MacroIcons.FILE)
                        .withTypeText("include", true)
                        .withInsertHandler { insertCtx, _ ->
                            val doc = insertCtx.document
                            val tail = insertCtx.tailOffset
                            val nextChar = if (tail < doc.textLength) doc.charsSequence[tail] else null
                            if (nextChar != '>') {
                                doc.insertString(tail, ">")
                            }
                            insertCtx.editor.caretModel.moveToOffset(tail + 1)
                        }
                    incResult.addElement(PrioritizedLookupElement.withPriority(elem, 100.0))
                }
                return
            }

            // 2. Interactive parameters $$...
            val paramMatch = PARAM_PREFIX_REGEX.find(linePrefix)
            if (paramMatch != null) {
                val prefix = paramMatch.groupValues[1]
                val paramResult = result.withPrefixMatcher(prefix)
                for (param in MacroRegistry.parameters) {
                    val elem = LookupElementBuilder.create(param.token)
                        .withPresentableText(param.token)
                        .withTailText("  ${param.summary}", true)
                        .withTypeText(MacroVersionSets.formatVersions(param.versions), true)
                        .withIcon(AllIcons.Nodes.Parameter)
                        .withInsertHandler { insertCtx, _ ->
                            val start = insertCtx.startOffset
                            val tail = insertCtx.tailOffset
                            insertCtx.document.replaceString(start, tail, param.insertText)
                            insertCtx.editor.caretModel.moveToOffset(start + param.insertText.length)
                        }
                    paramResult.addElement(elem)
                }
                return
            }

            // 2b. Minecraft color & formatting codes (&a, §c, &l...) inside strings or text command arguments
            val inString = tt == MacroTypes.STRING_TEXT ||
                tt == MacroTypes.STRING_OPEN ||
                tt == MacroTypes.STRING_ESCAPE ||
                PsiTreeUtil.getParentOfType(position, MacroStringLiteral::class.java, false) != null
            val argListForColor = PsiTreeUtil.getParentOfType(position, MacroArgumentList::class.java)
            val inColorCommandArgs = (argListForColor?.parent as? MacroCommandCall)
                ?.commandName
                ?.uppercase()
                ?.let { it in MinecraftColors.COLOR_TEXT_COMMANDS } == true
            if (inString || inColorCommandArgs) {
                val colorMatch = COLOR_CODE_PREFIX_REGEX.find(linePrefix)
                if (colorMatch != null) {
                    val prefix = colorMatch.groupValues[1]
                    val sigil = prefix[0]
                    val colorResult = result.withPrefixMatcher(prefix)
                    MinecraftColors.allCodes.forEachIndexed { index, spec ->
                        val token = "$sigil${spec.code}"
                        val icon = spec.previewColor?.let { ColorIcon(12, it) } ?: AllIcons.Actions.Edit
                        val elem = LookupElementBuilder.create(token)
                            .withPresentableText(token)
                            .withTailText("  ${spec.name}", true)
                            .withTypeText(spec.hex ?: "format", true)
                            .withIcon(icon)
                        colorResult.addElement(PrioritizedLookupElement.withPriority(elem, 100.0 - index))
                    }
                    return
                }
            }

            val argList = PsiTreeUtil.getParentOfType(position, MacroArgumentList::class.java)
            val argIndex = if (argList != null) argumentIndex(argList, offset) else -1

            // 3. Minecraft items inside PICK, GETSLOT, CRAFT, GETITEMINFO, ACHIEVEMENTGET, TOAST (quoted or unquoted)
            if (argList != null && argIndex >= 0) {
                val parentCall = argList.parent as? MacroCommandCall
                val cmdName = parentCall?.commandName?.uppercase()
                val varPrefixInLine = if (!inString) VAR_PREFIX_REGEX.find(linePrefix) else null
                if (cmdName != null && MinecraftItems.isItemArgument(cmdName, argIndex) && varPrefixInLine == null) {
                    val stringLiteral = PsiTreeUtil.getParentOfType(position, MacroStringLiteral::class.java, false)
                    val itemPrefix = if (inString) {
                        if (stringLiteral != null && stringLiteral.textRange.startOffset < offset) {
                            docText.subSequence(stringLiteral.textRange.startOffset + 1, offset).toString()
                        } else {
                            val openQuote = linePrefix.lastIndexOf('"')
                            if (openQuote >= 0) linePrefix.substring(openQuote + 1) else ""
                        }
                    } else {
                        ITEM_UNQUOTED_PREFIX_REGEX.find(linePrefix)?.groupValues?.get(1) ?: ""
                    }
                    val itemResult = result.withPrefixMatcher(itemPrefix)
                    addMinecraftItemCompletions(itemResult, targetVersion)
                    if (!inString) {
                        addUserVarCompletions(itemResult, file, appendClosingPercent = false)
                    }
                    return
                }
            }

            // Do not suggest commands/keywords inside plain string literal text
            if (tt == MacroTypes.STRING_TEXT || tt == MacroTypes.STRING_OPEN || tt == MacroTypes.STRING_ESCAPE) {
                return
            }

            // 4. Inside FOREACH(<caret>) / KEY(<caret>) first argument -> iterators or control keys
            if (argList != null && argIndex == 0) {
                val parent = argList.parent
                if (parent is MacroForBlock && parent.firstChild?.text?.equals("FOREACH", ignoreCase = true) == true) {
                    for (iter in MacroRegistry.iterators) {
                        val compatible = targetVersion.supports(iter.versions)
                        val elem = LookupElementBuilder.create(iter.name)
                            .withTailText("  ${iter.summary}", true)
                            .withTypeText(MacroVersionSets.formatVersions(iter.versions), true)
                            .withIcon(AllIcons.Nodes.Enum)
                        result.addElement(PrioritizedLookupElement.withPriority(elem, if (compatible) 100.0 else 20.0))
                    }
                    return
                }

                if (parent is MacroCommandCall) {
                    val cmdName = parent.commandName?.uppercase()
                    if (cmdName in CONTROL_KEY_COMMANDS) {
                        for (key in MacroRegistry.controlKeys) {
                            val compatible = targetVersion.supports(key.versions)
                            val elem = LookupElementBuilder.create(key.name)
                                .withTailText("  ${key.summary}", true)
                                .withTypeText(MacroVersionSets.formatVersions(key.versions), true)
                                .withIcon(AllIcons.Actions.Forward)
                            result.addElement(PrioritizedLookupElement.withPriority(elem, if (compatible) 100.0 else 20.0))
                        }
                        return
                    }
                }
            }

            // 4. General context: adjust prefix for @, #, & variables if typed
            val varPrefixMatch = VAR_PREFIX_REGEX.find(linePrefix)
            val activeResult = if (varPrefixMatch != null) {
                result.withPrefixMatcher(varPrefixMatch.groupValues[1])
            } else {
                result
            }

            if (varPrefixMatch == null) {
                addCommandCompletions(activeResult, targetVersion)
                addEnvVarCompletions(activeResult, targetVersion, appendClosingPercent = false)
            }
            addUserVarCompletions(activeResult, file, appendClosingPercent = false)
        }

        private fun addCommandCompletions(result: CompletionResultSet, targetVersion: TargetVersion) {
            for (cmd in MacroRegistry.commands) {
                val compatible = targetVersion.supports(cmd.versions)
                val versionLabel = MacroVersionSets.formatVersions(cmd.versions)
                val builder = LookupElementBuilder.create(cmd.name)
                    .withTailText("  ${cmd.signature}", true)
                    .withTypeText(versionLabel, true)
                    .withIcon(if (cmd.isControlFlow) AllIcons.Nodes.Method else MacroIcons.FILE)
                    .withCaseSensitivity(false)
                    .withInsertHandler(commandInsertHandler(cmd))
                result.addElement(PrioritizedLookupElement.withPriority(builder, if (compatible) 90.0 else 10.0))
            }
        }

        private fun commandInsertHandler(cmd: MacroCommandSpec): InsertHandler<LookupElement> = InsertHandler { ctx, _ ->
            val needsParens = cmd.signature.contains("(")
            if (!needsParens) return@InsertHandler

            val doc = ctx.document
            val tail = ctx.tailOffset
            val nextChar = if (tail < doc.textLength) doc.charsSequence[tail] else null
            if (nextChar != '(') {
                doc.insertString(tail, "()")
                ctx.editor.caretModel.moveToOffset(tail + 1)
            } else {
                ctx.editor.caretModel.moveToOffset(tail + 1)
            }
            if (cmd.takesArguments) {
                AutoPopupController.getInstance(ctx.project).autoPopupParameterInfo(ctx.editor, null)
            }
        }

        private fun addMinecraftItemCompletions(result: CompletionResultSet, targetVersion: TargetVersion) {
            val useLegacyIds = targetVersion == TargetVersion.V1_5_2
            for (item in MinecraftItems.allItems) {
                if (useLegacyIds && MacroVersion.V1_5_2 !in item.versions) continue

                val compatible = targetVersion.supports(item.versions)
                val primary = if (useLegacyIds) item.legacyId else item.qualifiedId
                val altLookup = if (useLegacyIds) item.id else item.legacyId
                val tail = if (useLegacyIds) {
                    "  ${item.displayName} (${item.id})"
                } else {
                    "  ${item.displayName} (#${item.legacyId})"
                }
                val builder = LookupElementBuilder.create(primary)
                    .withLookupString(altLookup)
                    .withLookupString(item.displayName)
                    .withTailText(tail, true)
                    .withTypeText(MacroVersionSets.formatVersions(item.versions), true)
                    .withIcon(AllIcons.Nodes.PpLib)
                    .withCaseSensitivity(false)
                result.addElement(PrioritizedLookupElement.withPriority(builder, if (compatible) 100.0 else 20.0))
            }
        }

        private fun addEnvVarCompletions(
            result: CompletionResultSet,
            targetVersion: TargetVersion,
            appendClosingPercent: Boolean
        ) {
            for (env in MacroRegistry.envVars) {
                val compatible = targetVersion.supports(env.versions)
                val builder = LookupElementBuilder.create(env.name)
                    .withTailText("  (${env.type}) ${env.summary}", true)
                    .withTypeText(MacroVersionSets.formatVersions(env.versions), true)
                    .withIcon(AllIcons.Nodes.Constant)
                    .withInsertHandler { ctx, _ ->
                        if (appendClosingPercent) {
                            ensureClosingPercent(ctx)
                        }
                    }
                result.addElement(PrioritizedLookupElement.withPriority(builder, if (compatible) 70.0 else 5.0))
            }
        }

        private fun addUserVarCompletions(
            result: CompletionResultSet,
            file: PsiFile,
            appendClosingPercent: Boolean
        ) {
            val vars = collectUserVariables(file)
            for (varName in vars) {
                val isGlobal = varName.startsWith("@")
                val builder = LookupElementBuilder.create(varName)
                    .withTypeText(if (isGlobal) "global var" else "local var", true)
                    .withIcon(if (isGlobal) AllIcons.Nodes.Field else AllIcons.Nodes.Variable)
                    .withInsertHandler { ctx, _ ->
                        if (appendClosingPercent) {
                            ensureClosingPercent(ctx)
                        }
                    }
                result.addElement(PrioritizedLookupElement.withPriority(builder, 80.0))
            }
        }

        private fun ensureClosingPercent(ctx: com.intellij.codeInsight.completion.InsertionContext) {
            val doc = ctx.document
            val tail = ctx.tailOffset
            val nextChar = if (tail < doc.textLength) doc.charsSequence[tail] else null
            if (nextChar != '%') {
                doc.insertString(tail, "%")
                ctx.editor.caretModel.moveToOffset(tail + 1)
            } else {
                ctx.editor.caretModel.moveToOffset(tail + 1)
            }
        }

        private fun collectUserVariables(file: PsiFile): Set<String> {
            val result = linkedSetOf<String>()
            val dummy = CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED

            fun visit(el: PsiElement) {
                val tt = el.node.elementType
                val text = el.text
                if (!text.contains(dummy)) {
                    when (tt) {
                        MacroTypes.GLOBAL_VAR, MacroTypes.LOCAL_VAR -> result.add(text)
                        MacroTypes.IDENTIFIER -> {
                            val parent = el.parent
                            if (parent?.node?.elementType == MacroTypes.VARIABLE_REF && parent.parent is MacroAssignment) {
                                result.add(text)
                            }
                        }
                    }
                }
                var child = el.firstChild
                while (child != null) {
                    visit(child)
                    child = child.nextSibling
                }
            }

            visit(file)
            return result
        }

        private fun argumentIndex(argList: MacroArgumentList, offset: Int): Int {
            val start = argList.textRange.startOffset
            if (offset <= start) return -1
            val text = argList.containingFile.text
            val limit = minOf(offset, text.length)
            var count = 0
            var inStr = false
            var escaped = false
            var parenDepth = 0
            for (i in (start + 1) until limit) {
                val c = text[i]
                if (escaped) {
                    escaped = false
                    continue
                }
                if (inStr) {
                    when (c) {
                        '\\' -> escaped = true
                        '"' -> inStr = false
                        '\n', '\r' -> inStr = false
                    }
                    continue
                }
                when (c) {
                    '"' -> inStr = true
                    '(' -> parenDepth++
                    ')' -> if (parenDepth > 0) parenDepth--
                    ',' -> if (parenDepth == 0) count++
                }
            }
            return count
        }

        private fun findLineStart(chars: CharSequence, offset: Int): Int {
            var i = offset - 1
            while (i >= 0 && chars[i] != '\n' && chars[i] != '\r') {
                i--
            }
            return i + 1
        }
    }

    companion object {
        private val VAR_EXPANSION_PREFIX_REGEX = Regex("""%([@#&]?[A-Za-z0-9_]*)$""")
        private val FILE_INCLUDE_PREFIX_REGEX = Regex("""\$\$<([^>\r\n]*)$""")
        private val PARAM_PREFIX_REGEX = Regex("""(\$\$[?a-zA-Z0-9_!:\[\]<]*)$""")
        private val COLOR_CODE_PREFIX_REGEX = Regex("""([&§][0-9a-fk-orA-FK-OR]?)$""")
        private val VAR_PREFIX_REGEX = Regex("""([@#&]+[A-Za-z0-9_]*)$""")
        private val ITEM_UNQUOTED_PREFIX_REGEX = Regex("""([A-Za-z0-9_:]*)$""")
        private val CONTROL_KEY_COMMANDS = setOf("KEY", "KEYDOWN", "KEYUP", "TOGGLEKEY")
    }
}
