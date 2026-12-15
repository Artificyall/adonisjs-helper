package com.artificyal.adonisjs

import com.intellij.openapi.project.Project
import org.jetbrains.plugins.terminal.TerminalView
import java.io.IOException

object TerminalRunner {

    val KITS = arrayOf("web", "api", "slim", "inertia")
    val DATABASES = arrayOf("sqlite", "postgres", "mysql", "mssql")
    val AUTH_GUARDS = arrayOf("session", "access_tokens", "basic_auth")
    val PACKAGE_MANAGERS = arrayOf("npm", "pnpm", "yarn", "bun")

    fun runInitCommand(project: Project?, config: AdonisProjectConfig) {
        if (project == null) return

        // Every value below is pasted into an interactive shell: only whitelisted values may get there.
        require(ProjectNames.isValid(config.name)) { "Invalid project name" }
        require(config.kit in KITS && config.db in DATABASES && config.authGuard in AUTH_GUARDS) { "Unknown option" }

        val workingDir = config.location
        
        val commandBuilder = StringBuilder()
        
        when (config.packageManager) {
            "pnpm" -> commandBuilder.append("pnpm create adonisjs@latest ${config.name}")
            "yarn" -> commandBuilder.append("yarn create adonisjs ${config.name}")
            "bun" -> commandBuilder.append("bun create adonisjs ${config.name}")
            else -> commandBuilder.append("npm init adonisjs@latest ${config.name} --")
        }
        commandBuilder.append(" --kit=${config.kit}")
        commandBuilder.append(" --db=${config.db}")
        commandBuilder.append(" --auth-guard=${config.authGuard}")
        if (config.gitInit) {
            commandBuilder.append(" --git-init=true")
        } else {
             commandBuilder.append(" --git-init=false")
        }

        val command = commandBuilder.toString()

        try {
            @Suppress("DEPRECATION")
            val terminalView = TerminalView.getInstance(project)
            
            @Suppress("DEPRECATION")
            val widget = terminalView.createLocalShellWidget(workingDir, "Adonis Init")
            
            widget.executeCommand(command)

        } catch (e: IOException) {
            e.printStackTrace()
            com.intellij.openapi.diagnostic.Logger.getInstance(TerminalRunner::class.java).warn("Failed to run terminal command", e)
        }
    }
}
