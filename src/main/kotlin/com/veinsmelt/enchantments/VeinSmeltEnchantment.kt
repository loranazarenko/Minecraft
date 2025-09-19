package com.veinsmelt.enchantments

import io.papermc.paper.registry.set.RegistryKeySet
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.enchantments.EnchantmentTarget
import org.bukkit.entity.EntityCategory
import org.bukkit.entity.EntityType
import org.bukkit.inventory.EquipmentSlotGroup
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
class VeinSmeltEnchantment(private val enchantmentKey: NamespacedKey) : Enchantment() {

    override fun getKey(): NamespacedKey = enchantmentKey
    @Suppress("Removal")
    override fun getName(): String = "veinsmelt"
    override fun getMaxLevel(): Int = 1
    override fun getStartLevel(): Int = 1
    @Suppress("Removal")
    override fun getItemTarget(): EnchantmentTarget = EnchantmentTarget.BREAKABLE
    @Suppress("DEPRECATION")
    override fun isTreasure(): Boolean = false
    override fun isCursed(): Boolean = false
    override fun conflictsWith(other: Enchantment): Boolean = false
    override fun canEnchantItem(item: ItemStack): Boolean {
        return item.type.name.endsWith("_PICKAXE")
    }
    override fun displayName(level: Int): Component =
        Component.text("Rune: VeinSmelt").color(NamedTextColor.DARK_PURPLE)
    override fun isTradeable(): Boolean = false
    override fun isDiscoverable(): Boolean = false
    override fun getMinModifiedCost(level: Int): Int = 1
    override fun getMaxModifiedCost(level: Int): Int = 1
    override fun getAnvilCost(): Int = 1
    @Suppress("Removal")
    override fun getRarity() = TODO("TODO in future")
    @Suppress("Removal")
    override fun getDamageIncrease(level: Int, entityCategory: EntityCategory): Float = 0f
    @Suppress("Removal")
    override fun getDamageIncrease(level: Int, entityType: EntityType): Float = 0f
    override fun getActiveSlotGroups(): Set<EquipmentSlotGroup> = setOf(EquipmentSlotGroup.ANY)
    override fun description(): Component = Component.text("VeinSmelt Rune")
    override fun getSupportedItems(): RegistryKeySet<ItemType> = TODO("TODO in future")
    override fun getPrimaryItems(): RegistryKeySet<ItemType> = getSupportedItems()
    override fun getWeight(): Int = 1
    override fun getExclusiveWith(): RegistryKeySet<Enchantment> =  TODO("TODO in future")
    @Suppress("Removal")
    override fun translationKey(): String = key.asString()
    @Suppress("Removal")
    override fun getTranslationKey(): String = key.asString()
}
