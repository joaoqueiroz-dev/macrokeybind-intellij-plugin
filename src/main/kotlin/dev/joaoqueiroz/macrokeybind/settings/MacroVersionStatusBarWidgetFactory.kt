package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.ListPopup
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.StatusBarWidget
import com.intellij.openapi.wm.StatusBarWidgetFactory
import com.intellij.openapi.wm.impl.status.EditorBasedStatusBarPopup
import com.intellij.util.messages.MessageBusConnection
import dev.joaoqueiroz.macrokeybind.lang.MacroFileType
import dev.joaoqueiroz.macrokeybind.lang.MacroIcons
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion

class MacroVersionStatusBarWidgetFactory : StatusBarWidgetFactory, DumbAware {

    override fun getId(): String = WIDGET_ID

    override fun getDisplayName(): String = "MacroKeybind Target Version"

    override fun isAvailable(project: Project): Boolean = true

    override fun createWidget(project: Project): StatusBarWidget = MacroVersionStatusBarWidget(project)

    companion object {
        const val WIDGET_ID = "dev.joaoqueiroz.macrokeybind.versionWidget"
    }
}

class MacroVersionStatusBarWidget(project: Project) : EditorBasedStatusBarPopup(project, false) {

    override fun ID(): String = MacroVersionStatusBarWidgetFactory.WIDGET_ID

    override fun getWidgetState(file: VirtualFile?): WidgetState {
        if (file == null || file.fileType != MacroFileType.INSTANCE) {
            return WidgetState.HIDDEN
        }
        val version = MacroSettings.getInstance(project).targetVersion
        return WidgetState(
            "Target Minecraft version: ${version.displayName} (click to change)",
            "MacroKeybind: ${version.shortLabel}",
            true
        ).apply {
            icon = MacroIcons.FILE
        }
    }

    internal fun describeState(file: VirtualFile?): Pair<String?, Boolean> {
        val state = getWidgetState(file)
        val visible = state !== WidgetState.HIDDEN && state.isActionEnabled
        return state.text to visible
    }

    override fun createPopup(context: DataContext): ListPopup {
        val settings = MacroSettings.getInstance(project)
        val current = settings.targetVersion
        val group = DefaultActionGroup()
        for (version in TargetVersion.entries) {
            val actionIcon = if (version == current) AllIcons.Actions.Checked else null
            group.add(object : DumbAwareAction(version.displayName, "Set target Minecraft version to ${version.displayName}", actionIcon) {
                override fun actionPerformed(e: AnActionEvent) {
                    settings.targetVersion = version
                }
            })
        }
        return JBPopupFactory.getInstance().createActionGroupPopup(
            "MacroKeybind Target Version",
            group,
            context,
            JBPopupFactory.ActionSelectionAid.SPEEDSEARCH,
            false
        )
    }

    override fun registerCustomListeners(connection: MessageBusConnection) {
        connection.subscribe(MacroSettingsListener.TOPIC, object : MacroSettingsListener {
            override fun settingsChanged() {
                update()
            }
        })
    }

    override fun createInstance(project: Project): StatusBarWidget = MacroVersionStatusBarWidget(project)
}
