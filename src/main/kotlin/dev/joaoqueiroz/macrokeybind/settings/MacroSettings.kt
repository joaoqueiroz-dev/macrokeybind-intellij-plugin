package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project
import com.intellij.util.messages.Topic
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion

interface MacroSettingsListener {
    fun settingsChanged()

    companion object {
        val TOPIC: Topic<MacroSettingsListener> =
            Topic.create("MacroKeybindSettingsChanged", MacroSettingsListener::class.java)
    }
}

@Service(Service.Level.PROJECT)
@State(
    name = "MacroKeybindSettings",
    storages = [Storage("macrokeybind.xml")]
)
class MacroSettings(private val project: Project) : PersistentStateComponent<MacroSettings.State> {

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
            if (myState.targetVersion != value) {
                myState.targetVersion = value
                notifySettingsChanged()
            }
        }

    var warnUnknownCommands: Boolean
        get() = myState.warnUnknownCommands
        set(value) {
            if (myState.warnUnknownCommands != value) {
                myState.warnUnknownCommands = value
                notifySettingsChanged()
            }
        }

    var renderMinecraftColors: Boolean
        get() = myState.renderMinecraftColors
        set(value) {
            if (myState.renderMinecraftColors != value) {
                myState.renderMinecraftColors = value
                notifySettingsChanged()
            }
        }

    private fun notifySettingsChanged() {
        if (project.isDisposed) return
        project.messageBus.syncPublisher(MacroSettingsListener.TOPIC).settingsChanged()
        DaemonCodeAnalyzer.getInstance(project).settingsChanged()
    }

    companion object {
        fun getInstance(project: Project): MacroSettings =
            project.getService(MacroSettings::class.java)
    }
}
