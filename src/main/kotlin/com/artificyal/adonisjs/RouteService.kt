package com.artificyal.adonisjs

import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.util.ExecUtil
import com.intellij.ide.impl.isTrusted

private val LOG = logger<RouteService>()

data class AdonisRoute(
    val methods: List<String>?,
    val pattern: String?,
    val handler: String?,
    val name: String?
)

class RouteService(private val project: Project) {

    fun fetchRoutes(rootPath: String): Pair<String?, String?> {
        // 'node ace' runs code from the opened project: refuse it until the user has trusted the project,
        // like the IDE does for Gradle/npm scripts.
        if (!project.isTrusted()) return null to AdonisBundle.message("routes.untrusted")

        val nodePaths = listOf("node", "/usr/local/bin/node", "/opt/homebrew/bin/node", "/bin/node")
        
        var lastError: String? = null

        for (nodePath in nodePaths) {
            try {
                val commandLine = GeneralCommandLine()
                commandLine.exePath = nodePath
                commandLine.addParameter("ace")
                commandLine.addParameter("list:routes")
                commandLine.addParameter("--json")
                commandLine.setWorkDirectory(rootPath)
                
                commandLine.environment.putAll(System.getenv())

                val output = ExecUtil.execAndGetOutput(commandLine)
                
                if (output.exitCode == 0) {
                    val json = output.stdout
                    if (json.isBlank()) return null to "Empty output from ace"
                    return json to null
                } else {
                    lastError = "Exit Code ${output.exitCode}: ${output.stderr}"
                    LOG.warn("Ace failed ($nodePath): $lastError")
                }
            } catch (e: Exception) {
                 lastError = e.message
                 LOG.warn("Exec failed ($nodePath): $lastError")
            }
        }
        
        return null to "Failed to run 'node ace list:routes'. Last error: $lastError"
    }
}
