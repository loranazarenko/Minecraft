package com.veinsmelt.listeners

import com.veinsmelt.config.ConfigManager
import com.veinsmelt.constants.Constants
import com.veinsmelt.enchantments.EnchantmentManager
import com.veinsmelt.utils.ItemUtils
import com.veinsmelt.utils.MessageUtils
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable

/**
 * Listens to BlockBreakEvent and applies VeinSmelt behaviour.
 *
 * Behaviour:
 *  - If the player is using a pickaxe marked with VeinSmelt:
 *     - AutoSmelt (iron/gold -> ingots) if enabled in config
 *     - VeinMine: find connected ores in a 3×3×3 expansion (BFS), up to limit
 *     - For all processed blocks, cancel default drops and add drops manually (or drop to ground if inventory full)
 *
 * Safety:
 *  - All modifications to processedBlocks are wrapped in try/finally to prevent stuck states.
 *  - Tool damage is applied via safeDamageTool(...) which handles mocked-test environments.
 */
class BlockBreakListener(private val plugin: org.bukkit.plugin.java.JavaPlugin) : Listener {
    private val processedBlocks = mutableSetOf<Location>()

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onBlockBreak(event: BlockBreakEvent) {
        val player = event.player
        val block = event.block
        val itemInHand = player.inventory.itemInMainHand

        if (itemInHand.type == Material.AIR) return
        if (!itemInHand.isPickaxeWithVeinSmeltEnchantment()) return
        if (!ItemUtils.isOre(block.type)) return
        if (processedBlocks.contains(block.location)) return

        val autoSmeltEnabled = ConfigManager.isAutoSmeltEnabled()
        val veinMineEnabled = ConfigManager.isVeinMineEnabled()

        if (!autoSmeltEnabled && !veinMineEnabled) return
        if (autoSmeltEnabled && canAutoSmelt(block.type)) {
            handleAutoSmelt(event, block, player)
        }

        if (veinMineEnabled) {
            val maxBlocks = ConfigManager.getVeinMineLimit()
            handleVeinMining(event, block, player, itemInHand, maxBlocks, autoSmeltEnabled)
        }
    }

    private fun ItemStack.isPickaxeWithVeinSmeltEnchantment(): Boolean {
        if (!ItemUtils.isPickaxe(type)) return false
        return EnchantmentManager.hasVeinSmeltEnchantment(this, plugin)
    }

    private fun canAutoSmelt(material: Material): Boolean {
        return when (material) {
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.NETHER_GOLD_ORE,
            Material.ANCIENT_DEBRIS -> true

            else -> false
        }
    }

    private fun handleAutoSmelt(event: BlockBreakEvent, block: Block, player: Player) {
        val smeltedItem = ItemUtils.getSmeltedItem(block.type)

        if (smeltedItem != null) {
            event.isDropItems = false
            val notAdded = player.inventory.addItem(smeltedItem)
            if (notAdded.isNotEmpty()) {
                val dropLocation = block.location.add(0.5, 0.5, 0.5)
                notAdded.values.forEach { item ->
                    block.world.dropItemNaturally(dropLocation, item)
                }
                MessageUtils.sendTo(player, Constants.MESSAGE_NO_SPACE)
            }
        }
    }

    /**
     * Handles vein-mining for a startBlock.
     *
     * Steps:
     *  1) Find connected ores using findConnectedOres(startBlock, oreType, maxBlocks)
     *  2) Collect drops for start block and neighbors (apply auto-smelt if enabled)
     *  3) Cancel default drop for the original event and set blocks to AIR manually
     *  4) Give or drop items to the player
     *
     * Side effects:
     *  - Mutates world (sets blocks to AIR)
     *  - Writes to player's inventory / world drop
     *
     * @param event the BlockBreakEvent corresponding to the original break
     * @param startBlock initial block being broken
     * @param player the player who broke the block
     * @param tool the ItemStack used (for fortune/compat)
     * @param maxBlocks maximum number of blocks to mine in one cycle (config)
     * @param autoSmeltEnabled whether AutoSmelt is enabled in config
     */
    private fun handleVeinMining(
        event: BlockBreakEvent,
        startBlock: Block,
        player: Player,
        tool: ItemStack,
        maxBlocks: Int,
        autoSmeltEnabled: Boolean
    ) {
        val oreType = startBlock.type
        val blocksToMine = findConnectedOres(startBlock, oreType, maxBlocks)
        blocksToMine.forEach { processedBlocks.add(it.location) }

        try {
            event.isDropItems = false
            val drops = mutableListOf<ItemStack>()
            val startDrop = if (autoSmeltEnabled && canAutoSmelt(startBlock.type)) {
                ItemUtils.getSmeltedItem(startBlock.type)
            } else {
                ItemUtils.getDropItem(startBlock.type)
            }
            if (startDrop != null) {
                drops.add(startDrop)
            }

            startBlock.type = Material.AIR
            var blocksMined = if (startDrop != null) 1 else 0
            blocksToMine
                .filter { it.location != startBlock.location }
                .forEach { block ->
                    val dropItem = if (autoSmeltEnabled && canAutoSmelt(block.type)) {
                        ItemUtils.getSmeltedItem(block.type)
                    } else {
                        ItemUtils.getDropItem(block.type)
                    }

                    if (dropItem != null) {
                        drops.add(dropItem)
                        blocksMined++
                    }
                    block.type = Material.AIR
                    safeDamageTool(tool, player)
                }

            drops.forEach { item ->
                val leftover = player.inventory.addItem(item)
                if (leftover.isNotEmpty()) {
                    leftover.values.forEach { player.world.dropItemNaturally(player.location, it) }
                    MessageUtils.sendTo(player, Constants.MESSAGE_NO_SPACE)
                }
            }

            val message = Constants.MESSAGE_VEIN_MINE_LIMIT.replace("{count}", blocksMined.toString())
            MessageUtils.sendTo(player, message)

        } catch (ex: Exception) {
            plugin.logger.log(java.util.logging.Level.SEVERE, "Error in handleVeinMining", ex)
        } finally {
            blocksToMine.forEach { processedBlocks.remove(it.location) }
        }
    }

    private fun findConnectedOres(startBlock: Block, oreType: Material, maxBlocks: Int): List<Block> {
        val visited = mutableSetOf<Location>()
        val toVisit = mutableListOf(startBlock)
        val result = mutableListOf<Block>()

        while (toVisit.isNotEmpty() && result.size < maxBlocks) {
            val current = toVisit.removeAt(0)
            val location = current.location
            if (visited.contains(location)) continue
            visited.add(location)
            if (current.type == oreType) {
                result.add(current)

                for (x in -1..1) {
                    for (y in -1..1) {
                        for (z in -1..1) {
                            if (x == 0 && y == 0 && z == 0) continue

                            val neighborLocation = location.clone().add(x.toDouble(), y.toDouble(), z.toDouble())
                            val neighbor = neighborLocation.block

                            if (!visited.contains(neighborLocation) &&
                                neighbor.type == oreType &&
                                !toVisit.contains(neighbor)
                            ) {
                                toVisit.add(neighbor)
                            }
                        }
                    }
                }
            }
        }

        return result
    }

    private fun safeDamageTool(tool: ItemStack, player: Player) {
        try {
            tool.damage(1, player)
        } catch (err: NoSuchMethodError) {
            plugin.logger.fine("Could not find method: ${err.message}")
            try {
                val meta = tool.itemMeta
                if (meta is Damageable) {
                    meta.damage = meta.damage + 1
                    tool.itemMeta = meta
                }
            } catch (e: Exception) {
                plugin.logger.fine("Could not apply tool damage in test environment: ${e.message}")
            }
        } catch (ex: Exception) {
            plugin.logger.fine("Tool damage failed: ${ex.message}")
        }
    }
}
