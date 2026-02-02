package com.artificyal.adonisjs

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.Box
import javax.swing.BoxLayout
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.util.IconLoader
import com.intellij.util.IconUtil

class AdonisToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val projectService = AdonisProjectService(project)
        val contentFactory = ContentFactory.getInstance()

        val contentPanel = if (projectService.isAdonisProject()) {
            RoutesPanel(project)
        } else {
            AdonisToolWindow(toolWindow).getContent()
        }

        val content = contentFactory.createContent(contentPanel, "", false)
        toolWindow.contentManager.addContent(content)
    }

    class AdonisToolWindow(toolWindow: ToolWindow) {

        private val contentPanel = JPanel()

        init {
            contentPanel.layout = BorderLayout()
            contentPanel.border = JBUI.Borders.empty(10)

            val headerPanel = JPanel(BorderLayout())
            
            try {
                val originalIcon = IconLoader.getIcon("/icons/logo.svg", AdonisToolWindowFactory::class.java)
                
                val scaledIcon = IconUtil.scale(originalIcon, null, 32f / originalIcon.iconWidth)
                
                val logoLabel = JBLabel(scaledIcon)
                logoLabel.border = JBUI.Borders.emptyRight(10)
                headerPanel.add(logoLabel, BorderLayout.WEST)
            } catch (e: Exception) {
                com.intellij.openapi.diagnostic.Logger.getInstance(AdonisToolWindowFactory::class.java).warn("Failed to load toolwindow icon", e)
            }
            
            val titleLabel = JBLabel("<html><span style='font-size:14px;'><b>${AdonisBundle.message("toolwindow.title")}</b></span></html>")
            headerPanel.add(titleLabel, BorderLayout.CENTER)
            
            contentPanel.add(headerPanel, BorderLayout.NORTH)

            val controlsPanel = JPanel()
            controlsPanel.layout = BoxLayout(controlsPanel, BoxLayout.Y_AXIS)
            controlsPanel.border = JBUI.Borders.emptyTop(20)

            val createBtn = JButton(AdonisBundle.message("button.newProject"))
            createBtn.addActionListener {
                val dialog = AdonisProjectDialog(toolWindow.project)
                if (dialog.showAndGet()) {
                   val config = dialog.getConfiguration()
                   TerminalRunner.runInitCommand(toolWindow.project, config)
                }
            }
            createBtn.alignmentX = java.awt.Component.LEFT_ALIGNMENT
            controlsPanel.add(createBtn)
            
            controlsPanel.add(Box.createVerticalStrut(10))

            val docsBtn = JButton(AdonisBundle.message("button.documentation"))
            docsBtn.addActionListener {
                BrowserUtil.browse("https://docs.adonisjs.com")
            }
            docsBtn.alignmentX = java.awt.Component.LEFT_ALIGNMENT
            controlsPanel.add(docsBtn)

            contentPanel.add(controlsPanel, BorderLayout.CENTER)
        }

        fun getContent(): JPanel = contentPanel
    }
}