package com.artificyal.adonisjs

import com.intellij.openapi.project.Project
import java.io.File

class AdonisProjectService(private val project: Project) {

    fun isAdonisProject(): Boolean = findAdonisRoots().isNotEmpty()

    fun findAdonisRoots(): List<String> {
        val basePath = project.basePath ?: return emptyList()
        val baseDir = File(basePath)
        val roots = mutableListOf<String>()
        
        scanForAce(baseDir, roots, 0)
        return roots
    }
    
    private fun scanForAce(dir: File, roots: MutableList<String>, depth: Int) {
        if (depth > 3 || !dir.isDirectory || dir.name.startsWith(".") || dir.name == "node_modules") {
            return
        }
        
        val hasAce = File(dir, "ace").exists() || File(dir, "ace.js").exists()
        val hasRc = dir.listFiles()?.any { 
            it.name == ".adonisrc" || it.name == ".adonisrc.json" || it.name.startsWith("adonisrc.") 
        } ?: false
        
        if (hasAce && hasRc) {
            roots.add(dir.absolutePath)
        }
        
        dir.listFiles()?.filter { it.isDirectory }?.forEach { 
            scanForAce(it, roots, depth + 1)
        }
    }
}
