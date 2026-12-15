package dev.joaoqueiroz.macrokeybind.lang.model

enum class MacroVersion(val label: String) {
    V1_5_2("1.5.2"),
    V1_8("1.8"),
    V1_12_2("1.12.2")
}

enum class TargetVersion(val displayName: String, val version: MacroVersion?, val shortLabel: String) {
    ALL("All (1.5.2 - 1.12.2)", null, "All"),
    V1_5_2("Minecraft 1.5.2", MacroVersion.V1_5_2, "1.5.2"),
    V1_8("Minecraft 1.8", MacroVersion.V1_8, "1.8"),
    V1_12_2("Minecraft 1.12.2", MacroVersion.V1_12_2, "1.12.2");

    fun supports(versions: Set<MacroVersion>): Boolean =
        version == null || version in versions

    override fun toString(): String = displayName
}

object MacroVersionSets {
    val ALL_VERSIONS: Set<MacroVersion> = setOf(MacroVersion.V1_5_2, MacroVersion.V1_8, MacroVersion.V1_12_2)
    val V1_8_PLUS: Set<MacroVersion> = setOf(MacroVersion.V1_8, MacroVersion.V1_12_2)
    val V1_12_2_ONLY: Set<MacroVersion> = setOf(MacroVersion.V1_12_2)
    val V1_5_2_TO_1_8: Set<MacroVersion> = setOf(MacroVersion.V1_5_2, MacroVersion.V1_8)
    val V1_5_2_ONLY: Set<MacroVersion> = setOf(MacroVersion.V1_5_2)

    fun formatVersions(versions: Set<MacroVersion>): String = when (versions) {
        ALL_VERSIONS -> "1.5.2+"
        V1_8_PLUS -> "1.8+"
        V1_12_2_ONLY -> "1.12.2"
        V1_5_2_TO_1_8 -> "1.5.2 - 1.8"
        V1_5_2_ONLY -> "1.5.2"
        else -> versions.sortedBy { it.ordinal }.joinToString(", ") { it.label }
    }
}
