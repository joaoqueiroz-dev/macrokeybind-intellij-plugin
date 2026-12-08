package dev.joaoqueiroz.macrokeybind.lang.model

data class MacroCommandSpec(
    val name: String,
    val signature: String,
    val summary: String,
    val description: String,
    val example: String,
    val versions: Set<MacroVersion>,
    val category: String,
    val takesArguments: Boolean = true,
    val isControlFlow: Boolean = false
)

data class MacroEnvVarSpec(
    val name: String,
    val type: String,
    val summary: String,
    val description: String,
    val example: String,
    val versions: Set<MacroVersion>,
    val category: String
)

data class MacroIteratorSpec(
    val name: String,
    val summary: String,
    val description: String,
    val example: String,
    val versions: Set<MacroVersion>
)

data class MacroControlKeySpec(
    val name: String,
    val summary: String,
    val description: String,
    val example: String,
    val versions: Set<MacroVersion>
)

data class MacroParameterSpec(
    val token: String,
    val insertText: String,
    val summary: String,
    val description: String,
    val example: String,
    val versions: Set<MacroVersion>
)
