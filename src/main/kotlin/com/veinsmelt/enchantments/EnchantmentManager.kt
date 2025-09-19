package com.veinsmelt.enchantments

import com.veinsmelt.constants.Constants
import com.veinsmelt.utils.ItemUtils
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.bukkit.plugin.java.JavaPlugin

/**
 * EnchantmentManager
 *
 * Manages detection of the Rune:VeinSmelt enchantment on items.
 *
 * Important:
 *  - We do NOT register the enchant via Enchantment.registerEnchantment (not supported/unsafe).
 *  - Detection is performed by:
 *     1) checking PDC marker (preferred)
 *     2) checking stored enchantments (EnchantmentStorageMeta) — fallback only for tests
 *
 * Usage:
 *  - Call registerEnchantments(plugin) in plugin.onEnable() if you plan to handle any setup.
 */
object EnchantmentManager {

    val veinSmeltEnchant = VeinSmeltEnchantment(
        NamespacedKey(Constants.PLUGIN_ID, Constants.ENCHANTMENT_VEINSMELT)
    )

    fun registerEnchantments() = Unit

    /**
     * Returns true if the given ItemStack carries the VeinSmelt marker / enchant.
     *
     * @param item the ItemStack to check
     * @param plugin the JavaPlugin instance used to look up the PDC key
     * @return true if the item should be treated as having Rune:VeinSmelt
     */
    fun hasVeinSmeltEnchantment(item: ItemStack, plugin: JavaPlugin): Boolean {
        if (ItemUtils.hasVeinSmeltMark(item, plugin)) return true
        val meta = item.itemMeta
        return if (meta is EnchantmentStorageMeta) {
            meta.hasStoredEnchant(veinSmeltEnchant)
        } else {
            meta?.hasEnchant(veinSmeltEnchant) == true
        }
    }
}