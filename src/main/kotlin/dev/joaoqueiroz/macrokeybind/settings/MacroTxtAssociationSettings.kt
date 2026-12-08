package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(
    name = "MacroKeybindTxtAssociations",
    storages = [Storage("macrokeybind-txt.xml")]
)
class MacroTxtAssociationSettings : PersistentStateComponent<MacroTxtAssociationSettings.State> {

    data class State(
        var autoDetectTxt: Boolean = true,
        var forcedMacroPaths: MutableSet<String> = mutableSetOf(),
        var excludedPaths: MutableSet<String> = mutableSetOf()
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    var autoDetectTxt: Boolean
        get() = myState.autoDetectTxt
        set(value) {
            myState.autoDetectTxt = value
        }

    fun markAsMacro(path: String) {
        val normalized = normalize(path)
        myState.excludedPaths.remove(normalized)
        myState.forcedMacroPaths.add(normalized)
    }

    fun markAsPlainText(path: String) {
        val normalized = normalize(path)
        myState.forcedMacroPaths.remove(normalized)
        myState.excludedPaths.add(normalized)
    }

    fun clearOverride(path: String) {
        val normalized = normalize(path)
        myState.forcedMacroPaths.remove(normalized)
        myState.excludedPaths.remove(normalized)
    }

    fun clearAllOverrides() {
        myState.forcedMacroPaths.clear()
        myState.excludedPaths.clear()
    }

    fun isForcedMacro(path: String): Boolean = normalize(path) in myState.forcedMacroPaths

    fun isExcluded(path: String): Boolean = normalize(path) in myState.excludedPaths

    private fun normalize(path: String): String = path.replace('\\', '/')

    companion object {
        fun getInstance(): MacroTxtAssociationSettings =
            ApplicationManager.getApplication().getService(MacroTxtAssociationSettings::class.java)
    }
}
