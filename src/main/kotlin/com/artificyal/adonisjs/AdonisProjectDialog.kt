package com.artificyal.adonisjs

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.io.File
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JComboBox
import java.awt.BorderLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Component
import javax.swing.Box
import javax.swing.BoxLayout
import java.awt.Dimension
import javax.swing.ImageIcon
import com.intellij.util.ui.JBUI
import com.intellij.openapi.util.IconLoader
import com.intellij.util.IconUtil

data class AdonisProjectConfig(
    val name: String,
    val location: String,
    val kit: String,
    val db: String,
    val authGuard: String,
    val packageManager: String,
    val gitInit: Boolean
)

class AdonisProjectDialog(project: Project?) : DialogWrapper(project) {

    private val nameField = JBTextField("my-adonis-app")
    private val locationField = TextFieldWithBrowseButton().apply {
        addBrowseFolderListener(
            "Select Parent Directory",
            null,
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
        )
        textField.text = System.getProperty("user.home")
    }

    private val kitComboBox = JComboBox(TerminalRunner.KITS)
    private val dbComboBox = JComboBox(TerminalRunner.DATABASES)
    private val authGuardComboBox = JComboBox(TerminalRunner.AUTH_GUARDS)
    private val packageManagerComboBox = JComboBox(TerminalRunner.PACKAGE_MANAGERS)
    private val gitInitCheckBox = javax.swing.JCheckBox(AdonisBundle.message("checkbox.gitInit"))

    init {
        title = AdonisBundle.message("dialog.title")
        init()
    }

    override fun createCenterPanel(): JComponent {
        val mainPanel = JPanel(BorderLayout())

        val headerPanel = JPanel(GridBagLayout())
        headerPanel.border = JBUI.Borders.empty(10, 0, 10, 0)
        
        val gbc = GridBagConstraints()
        gbc.gridx = 0
        gbc.gridy = 0
        gbc.weightx = 1.0
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.anchor = GridBagConstraints.CENTER
        
        try {
            val originalIcon = IconLoader.getIcon("/icons/logo.svg", AdonisProjectDialog::class.java)
            val scaledIcon = IconUtil.scale(originalIcon, null, 64f / originalIcon.iconWidth)
            val logoLabel = JBLabel(scaledIcon)
            logoLabel.horizontalAlignment = javax.swing.SwingConstants.CENTER
            headerPanel.add(logoLabel, gbc)
        } catch (e: Exception) {
            com.intellij.openapi.diagnostic.Logger.getInstance(AdonisProjectDialog::class.java).warn("Failed to load logo", e)
        }

        gbc.gridy = 1
        gbc.insets = JBUI.insets(10, 10, 5, 0)
        gbc.anchor = GridBagConstraints.WEST
        val titleLabel = JBLabel("<html><h2>${AdonisBundle.message("dialog.header.title")}</h2><p>${AdonisBundle.message("dialog.header.description")}</p></html>")
        headerPanel.add(titleLabel, gbc)

        gbc.gridy = 2
        gbc.insets = JBUI.insetsTop(5)
        gbc.fill = GridBagConstraints.HORIZONTAL
        headerPanel.add(javax.swing.JSeparator(), gbc)

        mainPanel.add(headerPanel, BorderLayout.NORTH)

        val formPanel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.projectName")), nameField)
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.location")), locationField)
            .addSeparator()
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.starterKit")), kitComboBox)
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.database")), dbComboBox)
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.authGuard")), authGuardComboBox)
            .addLabeledComponent(JBLabel(AdonisBundle.message("field.packageManager")), packageManagerComboBox)
            .addComponent(gitInitCheckBox)
            .panel

        formPanel.border = JBUI.Borders.empty(0, 10)
        mainPanel.add(formPanel, BorderLayout.CENTER)

        mainPanel.preferredSize = Dimension(500, 350)

        return mainPanel
    }

    override fun doValidate(): ValidationInfo? {
        if (!ProjectNames.isValid(nameField.text)) {
            return ValidationInfo(AdonisBundle.message("validation.projectName"), nameField)
        }
        val parent = File(locationField.text)
        if (!parent.isDirectory) {
            return ValidationInfo(AdonisBundle.message("validation.location"), locationField.textField)
        }
        if (File(parent, nameField.text).exists()) {
            return ValidationInfo(AdonisBundle.message("validation.exists"), nameField)
        }
        return null
    }

    fun getConfiguration(): AdonisProjectConfig {
        return AdonisProjectConfig(
            name = nameField.text,
            location = locationField.text,
            kit = kitComboBox.selectedItem as String,
            db = dbComboBox.selectedItem as String,
            authGuard = authGuardComboBox.selectedItem as String,
            packageManager = packageManagerComboBox.selectedItem as String,
            gitInit = gitInitCheckBox.isSelected
        )
    }
}
