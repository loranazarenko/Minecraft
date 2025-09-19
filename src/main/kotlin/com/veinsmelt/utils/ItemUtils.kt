package com.veinsmelt.utils

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import com.veinsmelt.enchantments.EnchantmentManager
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin

/**
 * Utility functions for item creation and detection used by the Rune: VeinSmelt plugin.
 *
 * Responsibilities:
 *  - Create the rune enchanted book with proper displayName and lore.
 *  - Provide mapping from ore types to smelted items and raw drops.
 *  - Provide helpers to check whether an ItemStack is a VeinSmelt book or a pickaxe.
 *
 * Notes:
 *  - Uses PersistentDataContainer (PDC) marker to identify rune books and marked tools.
 *  - getDropItem(...) returns null for unknown materials so that callers may fall back to block.getDrops().
 */
object ItemUtils {
    private const val PDC_KEY_NAME = "veinsmelt_mark"

    fun isVeinSmeltBook(item: ItemStack): Boolean {
        if (item.type != Material.ENCHANTED_BOOK) return false
        val meta = item.itemMeta as? EnchantmentStorageMeta ?: return false
        EnchantmentManager.veinSmeltEnchant.let { enchant ->
            if (meta.hasStoredEnchant(enchant)) return true
        }
        val display = meta.displayName()
        return display != null &&
                display.contains(Component.text("Rune: VeinSmelt")) &&
                meta.lore()?.any { it.contains(Component.text("Rune")) } == true
    }

    fun createVeinSmeltBook(plugin: JavaPlugin): ItemStack {
        val enchant = EnchantmentManager.veinSmeltEnchant
        val book = ItemStack(Material.ENCHANTED_BOOK)
        val meta = book.itemMeta as EnchantmentStorageMeta
        meta.addStoredEnchant(enchant, 1, true)

        meta.displayName(
            Component.text("Rune: VeinSmelt")
                .color(NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
        )

        meta.lore(
            listOf(
                Component.text("Ancient Rune infused with smelting power...")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, true),
                Component.empty(),
                Component.text("• Auto-smelts iron and gold ores")
                    .color(NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false),
                Component.text("• Mines connected ore veins")
                    .color(NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false),
                Component.text("• Only works on pickaxes")
                    .color(NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false)
            )
        )
        markVeinSmelt(book, plugin)
        book.itemMeta = meta
        return book
    }

    /**
     * Returns an ItemStack that represents the smelted result for a given ore material,
     * or `null` if the material does not have a predefined smelted result.
     *
     * Examples:
     *  - IRON_ORE -> IRON_INGOT
     *  - ANCIENT_DEBRIS -> NETHERITE_SCRAP
     *
     * @param material the ore material to get the smelted result for
     * @return ItemStack of the smelted item, or null if not applicable
     */
    fun getSmeltedItem(material: Material): ItemStack? {
        return when (material) {
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE -> ItemStack(Material.IRON_INGOT, 1)
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, Material.NETHER_GOLD_ORE -> ItemStack(
                Material.GOLD_INGOT,
                1
            )

            Material.ANCIENT_DEBRIS -> ItemStack(Material.NETHERITE_SCRAP, 1)
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE -> ItemStack(Material.COPPER_INGOT, 1)
            else -> null
        }
    }

    fun getDropItem(material: Material): ItemStack? {
        return when (material) {
            Material.COAL_ORE -> {
                println("Returning COAL")
                ItemStack(Material.COAL)
            }

            Material.DEEPSLATE_COAL_ORE -> {
                println("Returning COAL")
                ItemStack(Material.COAL, 1)
            }

            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE -> ItemStack(Material.REDSTONE, 4)
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE -> ItemStack(Material.EMERALD, 1)
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE -> ItemStack(Material.LAPIS_LAZULI, 6)
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE -> ItemStack(Material.DIAMOND, 1)
            Material.NETHER_QUARTZ_ORE -> ItemStack(Material.QUARTZ, 1)
            else -> {
                println("No drop for ${material}")
                ItemStack(material)
            }
        }
    }

    fun isOre(material: Material): Boolean {
        return material in setOf(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
            Material.NETHER_QUARTZ_ORE,
            Material.NETHER_GOLD_ORE,
            Material.ANCIENT_DEBRIS
        )
    }

    fun isPickaxe(material: Material): Boolean {
        return material == Material.WOODEN_PICKAXE ||
                material == Material.STONE_PICKAXE ||
                material == Material.IRON_PICKAXE ||
                material == Material.GOLDEN_PICKAXE ||
                material == Material.DIAMOND_PICKAXE ||
                material == Material.NETHERITE_PICKAXE
    }

    fun markVeinSmelt(item: ItemStack, plugin: JavaPlugin) {
        val meta = item.itemMeta ?: return
        val key = NamespacedKey(plugin, PDC_KEY_NAME)
        meta.persistentDataContainer.set(key, PersistentDataType.BYTE, 1.toByte())
        item.itemMeta = meta
    }

    fun hasVeinSmeltMark(item: ItemStack, plugin: JavaPlugin): Boolean {
        val meta = item.itemMeta ?: return false
        val key = NamespacedKey(plugin, PDC_KEY_NAME)
        return meta.persistentDataContainer.has(key, PersistentDataType.BYTE)
    }
}
