package com.artificyal.adonisjs

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent

class AdonisProjectAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project
        val dialog = AdonisProjectDialog(project)
        if (dialog.showAndGet()) {
            val config = dialog.getConfiguration()
            TerminalRunner.runInitCommand(project, config)
        }
    }
}
