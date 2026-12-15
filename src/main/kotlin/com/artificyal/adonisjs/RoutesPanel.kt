package com.artificyal.adonisjs

import com.intellij.openapi.project.Project
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.table.JBTable
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.FlowLayout
import javax.swing.*
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.DefaultTableModel

class RoutesPanel(private val project: Project) : JPanel() {

    private val routeService = RouteService(project)
    private val projectService = AdonisProjectService(project)
    private val tableModel = object : DefaultTableModel(arrayOf("Method", "Pattern", "Handler", "Name"), 0) {
        override fun isCellEditable(row: Int, column: Int): Boolean = false
    }
    private val table = JBTable(tableModel)

    private val statusLabel = com.intellij.ui.components.JBLabel()
    private val projectComboBox = com.intellij.openapi.ui.ComboBox<String>()
    private val methodFilterComboBox = com.intellij.openapi.ui.ComboBox<String>(arrayOf("All", "GET", "POST", "PUT", "PATCH", "DELETE"))

    init {
        layout = BorderLayout()
        border = JBUI.Borders.empty(10)

        // Route patterns, handlers and ace's stderr come from the project: never let Swing render them as HTML.
        (table.getDefaultRenderer(Any::class.java) as? JComponent)?.putClientProperty("html.disable", true)
        statusLabel.putClientProperty("html.disable", true)

        table.setAutoCreateRowSorter(true)
        table.setShowGrid(false)
        table.intercellSpacing = java.awt.Dimension(0, 0)
        table.rowHeight = 30
        
        table.columnModel.getColumn(0).cellRenderer = MethodBadgeRenderer()
        table.columnModel.getColumn(0).minWidth = 100

        val toolbar = JPanel(BorderLayout())
        val refreshBtn = JButton("Refresh Routes")
        refreshBtn.addActionListener { refreshRoutes() }
        
        val leftPanel = JPanel(FlowLayout(FlowLayout.LEFT, 5, 0))
        leftPanel.add(refreshBtn)
        
        val roots = projectService.findAdonisRoots()
        if (roots.size > 1) {
            roots.forEach { projectComboBox.addItem(it) }
            projectComboBox.addActionListener { refreshRoutes() }
            leftPanel.add(projectComboBox)
        } else if (roots.isNotEmpty()) {
            projectComboBox.addItem(roots[0])
        }

        methodFilterComboBox.addActionListener { applyFilter() }
        leftPanel.add(JLabel("Method:"))
        leftPanel.add(methodFilterComboBox)

        toolbar.add(leftPanel, BorderLayout.WEST)
        toolbar.add(statusLabel, BorderLayout.CENTER)
        
        add(toolbar, BorderLayout.NORTH)

        add(JBScrollPane(table), BorderLayout.CENTER)
        
        refreshRoutes()
    }

    private fun applyFilter() {
        val selectedMethod = methodFilterComboBox.selectedItem as String
        val sorter = table.rowSorter as? javax.swing.table.TableRowSorter<*> ?: return
        
        if (selectedMethod == "All") {
            sorter.rowFilter = null
        } else {
            sorter.rowFilter = RowFilter.regexFilter("(?i)$selectedMethod", 0)
        }
    }

    private class MethodBadgeRenderer : DefaultTableCellRenderer() {
        override fun getTableCellRendererComponent(
            table: JTable, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, column: Int
        ): Component {
            val panel = JPanel(FlowLayout(FlowLayout.LEFT, 4, 4))
            panel.background = if (isSelected) table.selectionBackground else table.background
            
            val methods = (value as? String)?.split(",") ?: listOf("ANY")
            for (m in methods) {
                val method = m.trim()
                if (method.isEmpty()) continue
                
                val label = JLabel(method)
                label.putClientProperty("html.disable", true)
                label.isOpaque = true
                label.font = label.font.deriveFont(java.awt.Font.BOLD, 10f)
                label.border = JBUI.Borders.empty(2, 6)
                
                val (bg, fg) = when (method.uppercase()) {
                    "GET" -> Color(0x389FD6) to Color.WHITE
                    "POST" -> Color(0x499C54) to Color.WHITE
                    "PUT", "PATCH" -> Color(0xDBA545) to Color.WHITE
                    "DELETE" -> Color(0xE05555) to Color.WHITE
                    else -> Color(0x6E6E6E) to Color.WHITE
                }
                
                label.background = bg
                label.foreground = fg
                panel.add(label)
            }
            
            return panel
        }
    }

    private fun refreshRoutes() {
        val selectedRoot = projectComboBox.selectedItem as? String ?: return
        
        statusLabel.text = "Loading [${java.io.File(selectedRoot).name}]..."
        tableModel.rowCount = 0
        
        com.intellij.openapi.application.ApplicationManager.getApplication().executeOnPooledThread {
            val (json, error) = routeService.fetchRoutes(selectedRoot)
            
            com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                if (error != null) {
                    statusLabel.text = "Error: " + error.take(50)
                    tableModel.addRow(arrayOf<Any?>("Error", error, "", ""))
                } else if (json == null) {
                    statusLabel.text = "No output."
                } else {
                    try {
                        val gson = com.google.gson.Gson()
                        val listType = object : com.google.gson.reflect.TypeToken<List<Map<String, Any>>>() {}.type
                        val domainList: List<Map<String, Any>> = gson.fromJson(json, listType)
                        
                        val allRoutes = mutableListOf<Map<String, Any>>()
                        
                        for (domainItem in domainList) {
                            val domainRoutes = domainItem["routes"] as? List<Map<String, Any>>
                            if (domainRoutes != null) {
                                allRoutes.addAll(domainRoutes)
                            } else {
                                allRoutes.add(domainItem)
                            }
                        }

                        statusLabel.text = "Routes loaded: ${allRoutes.size}"
                        
                        for (route in allRoutes) {
                            val pattern = route["pattern"] as? String ?: ""
                            val name = route["name"] as? String ?: ""
                            
                            val methods = route["methods"]
                            val methodsStr = if (methods is List<*>) {
                                methods.joinToString(", ")
                            } else {
                                "ANY"
                            }
                            
                            val handlerObj = route["handler"]
                            val handlerStr = when (handlerObj) {
                                is Map<*, *> -> handlerObj["name"]?.toString() ?: handlerObj["module"]?.toString() ?: "Closure"
                                else -> handlerObj?.toString() ?: ""
                            }
                            
                            tableModel.addRow(arrayOf<Any?>(methodsStr, pattern, handlerStr, name))
                        }
                    } catch (e: Exception) {
                        statusLabel.text = "Parse Error"
                        tableModel.addRow(arrayOf<Any?>("Parse Error", e.message, json.take(100), ""))
                    }
                }
            }
        }
    }
}
