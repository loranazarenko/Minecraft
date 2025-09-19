package com.veinsmelt.commands

import com.veinsmelt.constants.Constants
import com.veinsmelt.enchantments.EnchantmentManager
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.inventory.ItemStack

/**
 * /rune give <player> <type>
 *
 * Grants a rune book of type <type> to the specified player. Requires permission "rune.give".
 *
 * Note: checks permission early; sends localized messages via MessageUtils.
 */
class RuneCommand() : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<String>): Boolean {

        if (args.size != 3 || args[0] != "give") return false
        if (!sender.hasPermission("rune.give")) {
            sender.sendMessage(Component.text(Constants.MESSAGE_GIVE_NO_PERMISSION))
            return true
        }
        val target = Bukkit.getPlayer(args[1]) ?: run {
            sender.sendMessage(Component.text("&cPlayer not found"))
            return true
        }
        if (args[2] != Constants.ENCHANTMENT_VEINSMELT) {
            sender.sendMessage(Component.text(Constants.MESSAGE_GIVE_INVALID_TYPE))
            return true
        }
        val enchant = EnchantmentManager.veinSmeltEnchant
        val book = ItemStack(Material.ENCHANTED_BOOK)
        val meta = book.itemMeta as org.bukkit.inventory.meta.EnchantmentStorageMeta
        meta.addStoredEnchant(enchant, 1, true)
        meta.displayName(
            Component.text("Rune: VeinSmelt")
                .color(NamedTextColor.DARK_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
        )
        book.itemMeta = meta
        target.inventory.addItem(book)
        sender.sendMessage(Component.text(Constants.MESSAGE_GIVE_SUCCESS))
        return true
    }
}
