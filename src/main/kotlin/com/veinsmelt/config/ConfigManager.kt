package com.veinsmelt.config

import com.veinsmelt.constants.Constants
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.plugin.java.JavaPlugin

/**
 * Central access to plugin configuration values (wraps plugin.config).
 *
 * Exposes:
 *  - isAutoSmeltEnabled
 *  - isVeinMineEnabled
 *  - veinMineLimit
 *  - veinSmeltSpawnChance
 *
 * Use ConfigManager.init(plugin) in onEnable and prefer ConfigManager getters to direct config.get* calls.
 */
object ConfigManager {
    private var config: FileConfiguration? = null

    fun loadConfig(plugin: JavaPlugin) {
        plugin.saveDefaultConfig()
        config = plugin.config
    }

    fun getSpawnChance(): Double = config?.getDouble(Constants.CONFIG_SPAWN_CHANCE) ?: 0.05

    fun getSpawnInNetherFortress(): Boolean =
        config?.getBoolean("loot.structures.nether-fortresses") ?: true

    fun getSpawnInDungeons(): Boolean =
        config?.getBoolean("loot.structures.dungeons") ?: true

    fun isVeinMineEnabled(): Boolean = config?.getBoolean(Constants.CONFIG_VEIN_MINE_ENABLED) ?: true

    fun isAutoSmeltEnabled(): Boolean = config?.getBoolean(Constants.CONFIG_AUTO_SMELT_ENABLED) ?: true

    fun getVeinMineLimit(): Int = config?.getInt(Constants.CONFIG_VEIN_MINE_LIMIT) ?: 30
}