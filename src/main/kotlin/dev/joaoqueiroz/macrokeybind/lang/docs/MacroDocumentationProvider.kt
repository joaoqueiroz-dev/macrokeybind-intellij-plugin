package dev.joaoqueiroz.macrokeybind.lang.docs

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.openapi.util.text.StringUtil
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import dev.joaoqueiroz.macrokeybind.lang.model.MacroCommandSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroControlKeySpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroEnvVarSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroIteratorSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroParameterSpec
import dev.joaoqueiroz.macrokeybind.lang.model.MacroRegistry
import dev.joaoqueiroz.macrokeybind.lang.model.MacroVersionSets
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroArgumentList
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroCommandCall
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroForBlock
import dev.joaoqueiroz.macrokeybind.lang.psi.MacroTypes

class MacroDocumentationProvider : AbstractDocumentationProvider() {

    override fun getQuickNavigateInfo(element: PsiElement?, originalElement: PsiElement?): String? {
        val target = originalElement ?: element ?: return null
        return when (val doc = resolveTarget(target)) {
            is DocTarget.Command -> "${doc.spec.signature} â€” ${doc.spec.summary} [${MacroVersionSets.formatVersions(doc.spec.versions)}]"
            is DocTarget.EnvVar -> "${doc.spec.name}: ${doc.spec.type} â€” ${doc.spec.summary} [${MacroVersionSets.formatVersions(doc.spec.versions)}]"
            is DocTarget.Iterator -> "Iterator '${doc.spec.name}' â€” ${doc.spec.summary}"
            is DocTarget.ControlKey -> "Control '${doc.spec.name}' â€” ${doc.spec.summary}"
            is DocTarget.Parameter -> "${doc.spec.token} â€” ${doc.spec.summary}"
            is DocTarget.UserVar -> "${doc.name} (${doc.scope} ${doc.typeName})"
            null -> null
        }
    }

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        val target = originalElement ?: element ?: return null
        return when (val doc = resolveTarget(target)) {
            is DocTarget.Command -> formatCommandDoc(doc.spec)
            is DocTarget.EnvVar -> formatEnvVarDoc(doc.spec)
            is DocTarget.Iterator -> formatIteratorDoc(doc.spec)
            is DocTarget.ControlKey -> formatControlKeyDoc(doc.spec)
            is DocTarget.Parameter -> formatParameterDoc(doc.spec)
            is DocTarget.UserVar -> formatUserVarDoc(doc.name, doc.scope, doc.typeName)
            null -> null
        }
    }

    private fun resolveTarget(element: PsiElement): DocTarget? {
        val tt = element.node.elementType
        val text = element.text

        when (tt) {
            MacroTypes.IDENTIFIER, MacroTypes.CONTROL_KEYWORD -> {
                val argList = PsiTreeUtil.getParentOfType(element, MacroArgumentList::class.java)
                if (argList != null) {
                    val parent = argList.parent
                    if (parent is MacroForBlock && parent.firstChild?.text?.equals("FOREACH", ignoreCase = true) == true) {
                        MacroRegistry.findIterator(text)?.let { return DocTarget.Iterator(it) }
                    }
                    if (parent is MacroCommandCall && parent.commandName?.uppercase() in setOf("KEY", "KEYDOWN", "KEYUP", "TOGGLEKEY")) {
                        MacroRegistry.findControlKey(text)?.let { return DocTarget.ControlKey(it) }
                    }
                }

                val parentCall = element.parent as? MacroCommandCall
                if (parentCall != null && parentCall.commandNameElement == element) {
                    MacroRegistry.findCommand(text)?.let { return DocTarget.Command(it) }
                }
                if (text == text.uppercase()) {
                    MacroRegistry.findEnvVar(text)?.let { return DocTarget.EnvVar(it) }
                }
                MacroRegistry.findCommand(text)?.let { return DocTarget.Command(it) }
            }

            MacroTypes.VAR_EXPANSION -> {
                val inner = extractExpandedName(text) ?: return null
                if (inner.startsWith("@") || inner.startsWith("#") || inner.startsWith("&")) {
                    return describeUserVar(inner)
                }
                MacroRegistry.findEnvVar(inner)?.let { return DocTarget.EnvVar(it) }
            }

            MacroTypes.GLOBAL_VAR, MacroTypes.LOCAL_VAR -> return describeUserVar(text)

            MacroTypes.PARAMETER, MacroTypes.FILE_INCLUDE -> {
                MacroRegistry.findParameter(text)?.let { return DocTarget.Parameter(it) }
            }
        }
        return null
    }

    private fun describeUserVar(name: String): DocTarget.UserVar {
        val scope = if (name.startsWith("@")) "Global (shared across all macros)" else "Local (scoped to this macro)"
        val clean = name.removePrefix("@")
        val typeName = when {
            clean.startsWith("#") -> "Integer"
            clean.startsWith("&") -> "String"
            else -> "Boolean"
        }
        return DocTarget.UserVar(name, scope, typeName)
    }

    private fun extractExpandedName(raw: String): String? {
        if (!raw.startsWith("%") || !raw.endsWith("%") || raw.length < 3) return null
        val inner = raw.substring(1, raw.length - 1)
        val bracketIdx = inner.indexOf('[')
        return if (bracketIdx >= 0) inner.substring(0, bracketIdx) else inner
    }

    private fun formatCommandDoc(spec: MacroCommandSpec): String = buildHtml(
        title = spec.signature,
        subtitle = "${spec.category} &bull; Minecraft ${MacroVersionSets.formatVersions(spec.versions)}",
        description = spec.description,
        example = spec.example
    )

    private fun formatEnvVarDoc(spec: MacroEnvVarSpec): String = buildHtml(
        title = "${spec.name} : ${spec.type}",
        subtitle = "Environment Variable (${spec.category}) &bull; Minecraft ${MacroVersionSets.formatVersions(spec.versions)}",
        description = spec.description,
        example = spec.example
    )

    private fun formatIteratorDoc(spec: MacroIteratorSpec): String = buildHtml(
        title = "FOREACH(${spec.name})",
        subtitle = "Built-in Iterator &bull; Minecraft ${MacroVersionSets.formatVersions(spec.versions)}",
        description = spec.description,
        example = spec.example
    )

    private fun formatControlKeyDoc(spec: MacroControlKeySpec): String = buildHtml(
        title = spec.name,
        subtitle = "Control Binding &bull; Minecraft ${MacroVersionSets.formatVersions(spec.versions)}",
        description = spec.description,
        example = spec.example
    )

    private fun formatParameterDoc(spec: MacroParameterSpec): String = buildHtml(
        title = spec.token,
        subtitle = "Macro Parameter &bull; Minecraft ${MacroVersionSets.formatVersions(spec.versions)}",
        description = spec.description,
        example = spec.example
    )

    private fun formatUserVarDoc(name: String, scope: String, typeName: String): String = buildHtml(
        title = name,
        subtitle = "$typeName Variable &bull; $scope",
        description = "User-defined Macro/Keybind Mod variable. Prefixes: <code>@</code> = global, <code>#</code> = integer, <code>&amp;</code> = string, no type prefix = boolean.",
        example = "SET($name, ...)\nLOG(%$name%)"
    )

    private fun buildHtml(title: String, subtitle: String, description: String, example: String): String = """
        <div class='definition'><pre><b>${escape(title)}</b></pre></div>
        <div class='content'>
            <p><i>$subtitle</i></p>
            <p>${escape(description)}</p>
            <p><b>Example:</b></p>
            <pre>${escape(example)}</pre>
        </div>
    """.trimIndent()

    private fun escape(text: String): String = StringUtil.escapeXmlEntities(text)

    private sealed interface DocTarget {
        data class Command(val spec: MacroCommandSpec) : DocTarget
        data class EnvVar(val spec: MacroEnvVarSpec) : DocTarget
        data class Iterator(val spec: MacroIteratorSpec) : DocTarget
        data class ControlKey(val spec: MacroControlKeySpec) : DocTarget
        data class Parameter(val spec: MacroParameterSpec) : DocTarget
        data class UserVar(val name: String, val scope: String, val typeName: String) : DocTarget
    }
}
