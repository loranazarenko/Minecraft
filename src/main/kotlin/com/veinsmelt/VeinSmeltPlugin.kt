package com.veinsmelt

import com.veinsmelt.commands.CommandManager
import com.veinsmelt.config.ConfigManager
import com.veinsmelt.enchantments.EnchantmentManager
import com.veinsmelt.listeners.BlockBreakListener
import com.veinsmelt.listeners.ChestSpawnListener
import com.veinsmelt.listeners.InventoryListener
import org.bukkit.plugin.java.JavaPlugin

open class VeinSmeltPlugin : JavaPlugin() {
    override fun onEnable() {
        try {
            ConfigManager.loadConfig(this)
            EnchantmentManager.registerEnchantments()

            server.pluginManager.registerEvents(BlockBreakListener(this), this)
            server.pluginManager.registerEvents(InventoryListener(this), this)
            server.pluginManager.registerEvents(ChestSpawnListener(this), this)

            CommandManager.registerCommands(this)
            logger.info("VeinSmeltPlugin turn on!")

        } catch (e: Exception) {
            logger.severe("Error initialisation of plugin: ${e.message}")
            server.pluginManager.disablePlugin(this)
        }
    }

    override fun onDisable() {
        logger.info("VeinSmeltPlugin turn off!")
    }
}
