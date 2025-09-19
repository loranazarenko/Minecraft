package com.veinsmelt.listeners

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryType.SlotType
import org.bukkit.event.player.PlayerDropItemEvent
import com.veinsmelt.utils.ItemUtils
import com.veinsmelt.utils.MessageUtils
import com.veinsmelt.constants.Constants

class InventoryListener(private val plugin: org.bukkit.plugin.java.JavaPlugin) : Listener {

    @EventHandler
    fun onPlayerDropItem(event: PlayerDropItemEvent) {
        val itemStack = event.itemDrop.itemStack
        if (ItemUtils.isVeinSmeltBook(itemStack)) {
            val player = event.player
            val leftover = player.inventory.addItem(itemStack)
            if (leftover.isNotEmpty()) {
                player.world.dropItem(player.location, itemStack)
                MessageUtils.sendTo(player, Constants.MESSAGE_NO_SPACE)
            }
            event.isCancelled = true
        }
    }

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        val itemStack = event.currentItem ?: return
        if (ItemUtils.isVeinSmeltBook(itemStack)
            && event.click.isRightClick
            && event.slotType == SlotType.OUTSIDE
        ) {
            val leftover = player.inventory.addItem(itemStack)
            if (leftover.isNotEmpty()) {
                player.world.dropItem(player.location, itemStack)
                MessageUtils.sendTo(player, Constants.MESSAGE_NO_SPACE)
            }
            event.isCancelled = true
        }
    }
}
