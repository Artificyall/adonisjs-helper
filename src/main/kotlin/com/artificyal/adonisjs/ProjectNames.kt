package com.artificyal.adonisjs

/**
 * The project name ends up in a shell command typed into the IDE terminal (bash, zsh, fish, PowerShell, cmd…).
 * Quoting rules differ between those shells, so instead of escaping we only accept names that need no quoting at all.
 */
object ProjectNames {
    private val VALID = Regex("^[A-Za-z0-9][A-Za-z0-9._-]{0,213}$")

    fun isValid(name: String): Boolean = VALID.matches(name)
}
