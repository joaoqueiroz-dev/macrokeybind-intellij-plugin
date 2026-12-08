package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion

@Service(Service.Level.PROJECT)
@State(
    name = "MacroKeybindSettings",
    storages = [Storage("macrokeybind.xml")]
)
class MacroSettings : PersistentStateComponent<MacroSettings.State> {

    data class State(
        var targetVersion: TargetVersion = TargetVersion.ALL,
        var warnUnknownCommands: Boolean = true,
        var renderMinecraftColors: Boolean = true
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    var targetVersion: TargetVersion
        get() = myState.targetVersion
        set(value) {
            myState.targetVersion = value
        }

    var warnUnknownCommands: Boolean
        get() = myState.warnUnknownCommands
        set(value) {
            myState.warnUnknownCommands = value
        }

    var renderMinecraftColors: Boolean
        get() = myState.renderMinecraftColors
        set(value) {
            myState.renderMinecraftColors = value
        }

    companion object {
        fun getInstance(project: Project): MacroSettings =
            project.getService(MacroSettings::class.java)
    }
}
