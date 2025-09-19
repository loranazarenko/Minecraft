package com.veinsmelt.utils

import org.bukkit.ChatColor
import org.bukkit.command.CommandSender

object MessageUtils {
    /** Converts &-codes in Component */
    fun colorize(message: String): String {
        return ChatColor.translateAlternateColorCodes('&', message)
    }

    /** Send &-message CommandSender */
    fun sendTo(sender: CommandSender, message: String) {
        sender.sendMessage(colorize(message))
    }
}
