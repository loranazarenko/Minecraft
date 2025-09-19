package com.veinsmelt.commands

import org.bukkit.command.PluginCommand
import org.bukkit.plugin.java.JavaPlugin

fun PluginCommand.setRuneCommandExecutor(plugin: JavaPlugin) {
    val executor = RuneCommand()
    setExecutor(executor)
    setPermission("rune.give")
    setPermissionMessage("You don't have permission to execute this command!")
}

object CommandManager {
    fun registerCommands(plugin: JavaPlugin) {
        plugin.getCommand("rune")?.setRuneCommandExecutor(plugin)
    }
}