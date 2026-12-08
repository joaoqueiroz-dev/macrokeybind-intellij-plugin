package dev.joaoqueiroz.macrokeybind.settings

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBCheckBox
import com.intellij.util.ui.FormBuilder
import dev.joaoqueiroz.macrokeybind.lang.MacroTxtEditorListener
import dev.joaoqueiroz.macrokeybind.lang.model.TargetVersion
import javax.swing.JComponent
import javax.swing.JPanel

class MacroSettingsConfigurable(private val project: Project) : Configurable {

    private var versionComboBox: ComboBox<TargetVersion>? = null
    private var warnUnknownCheckBox: JBCheckBox? = null
    private var renderColorsCheckBox: JBCheckBox? = null
    private var autoDetectTxtCheckBox: JBCheckBox? = null
    private var panel: JPanel? = null

    override fun getDisplayName(): String = "MacroKeybind"

    override fun createComponent(): JComponent {
        val combo = ComboBox(TargetVersion.entries.toTypedArray())
        val warnCheck = JBCheckBox("Warn on unknown commands")
        val colorsCheck = JBCheckBox("Render Minecraft color codes (&0-&f, §0-§f) inside strings")
        val autoTxtCheck = JBCheckBox("Auto-detect .txt files as MacroKeybind scripts (\$\${...} or macros/ folder)")
        versionComboBox = combo
        warnUnknownCheckBox = warnCheck
        renderColorsCheckBox = colorsCheck
        autoDetectTxtCheckBox = autoTxtCheck
        reset()

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("Target Minecraft version:", combo, 1, false)
            .addComponent(warnCheck, 1)
            .addComponent(colorsCheck, 1)
            .addComponent(autoTxtCheck, 1)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        return panel!!
    }

    override fun isModified(): Boolean {
        val settings = MacroSettings.getInstance(project)
        val txtSettings = MacroTxtAssociationSettings.getInstance()
        val selectedVersion = versionComboBox?.selectedItem as? TargetVersion ?: return false
        val warnUnknown = warnUnknownCheckBox?.isSelected ?: return false
        val renderColors = renderColorsCheckBox?.isSelected ?: return false
        val autoDetectTxt = autoDetectTxtCheckBox?.isSelected ?: return false
        return selectedVersion != settings.targetVersion ||
            warnUnknown != settings.warnUnknownCommands ||
            renderColors != settings.renderMinecraftColors ||
            autoDetectTxt != txtSettings.autoDetectTxt
    }

    override fun apply() {
        val settings = MacroSettings.getInstance(project)
        val txtSettings = MacroTxtAssociationSettings.getInstance()
        val selectedVersion = versionComboBox?.selectedItem as? TargetVersion ?: return
        settings.targetVersion = selectedVersion
        settings.warnUnknownCommands = warnUnknownCheckBox?.isSelected ?: true
        settings.renderMinecraftColors = renderColorsCheckBox?.isSelected ?: true

        val newAutoTxt = autoDetectTxtCheckBox?.isSelected ?: true
        val txtChanged = newAutoTxt != txtSettings.autoDetectTxt
        txtSettings.autoDetectTxt = newAutoTxt
        if (txtChanged) {
            val openTxtFiles = FileEditorManager.getInstance(project).openFiles
                .filter { it.name.endsWith(".txt", ignoreCase = true) }
            for (vFile in openTxtFiles) {
                MacroTxtEditorListener.refreshTxtFile(project, vFile)
            }
        }
    }

    override fun reset() {
        val settings = MacroSettings.getInstance(project)
        val txtSettings = MacroTxtAssociationSettings.getInstance()
        versionComboBox?.selectedItem = settings.targetVersion
        warnUnknownCheckBox?.isSelected = settings.warnUnknownCommands
        renderColorsCheckBox?.isSelected = settings.renderMinecraftColors
        autoDetectTxtCheckBox?.isSelected = txtSettings.autoDetectTxt
    }

    override fun disposeUIResources() {
        versionComboBox = null
        warnUnknownCheckBox = null
        renderColorsCheckBox = null
        autoDetectTxtCheckBox = null
        panel = null
    }
}
