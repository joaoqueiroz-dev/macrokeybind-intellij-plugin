package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBCheckBox
import com.intellij.util.ui.FormBuilder
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import javax.swing.JComponent
import javax.swing.JPanel

class MacroSettingsConfigurable(private val project: Project) : Configurable {

    private var versionComboBox: ComboBox<TargetVersion>? = null
    private var warnUnknownCheckBox: JBCheckBox? = null
    private var panel: JPanel? = null

    override fun getDisplayName(): String = "MacroKeybind"

    override fun createComponent(): JComponent {
        val combo = ComboBox(TargetVersion.entries.toTypedArray())
        val checkBox = JBCheckBox("Warn on unknown commands")
        versionComboBox = combo
        warnUnknownCheckBox = checkBox
        reset()

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("Target Minecraft version:", combo, 1, false)
            .addComponent(checkBox, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        return panel!!
    }

    override fun isModified(): Boolean {
        val settings = MacroSettings.getInstance(project)
        val selectedVersion = versionComboBox?.selectedItem as? TargetVersion ?: return false
        val warnUnknown = warnUnknownCheckBox?.isSelected ?: return false
        return selectedVersion != settings.targetVersion || warnUnknown != settings.warnUnknownCommands
    }

    override fun apply() {
        val settings = MacroSettings.getInstance(project)
        val selectedVersion = versionComboBox?.selectedItem as? TargetVersion ?: return
        settings.targetVersion = selectedVersion
        settings.warnUnknownCommands = warnUnknownCheckBox?.isSelected ?: true
    }

    override fun reset() {
        val settings = MacroSettings.getInstance(project)
        versionComboBox?.selectedItem = settings.targetVersion
        warnUnknownCheckBox?.isSelected = settings.warnUnknownCommands
    }

    override fun disposeUIResources() {
        versionComboBox = null
        warnUnknownCheckBox = null
        panel = null
    }
}
