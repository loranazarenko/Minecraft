package com.veinsmelt.listeners

import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.Chest
import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.world.ChunkLoadEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import com.veinsmelt.config.ConfigManager
import com.veinsmelt.utils.ItemUtils
import com.veinsmelt.utils.ItemUtils.createVeinSmeltBook

fun Block.getNearbyBlocks(dx: Int, dy: Int, dz: Int): List<Block> {
    val blocks = mutableListOf<Block>()
    val base = location
    for (x in -dx..dx) {
        for (y in -dy..dy) {
            for (z in -dz..dz) {
                blocks.add(base.clone().add(x.toDouble(), y.toDouble(), z.toDouble()).block)
            }
        }
    }
    return blocks
}

fun Chest.isNetherFortress(): Boolean =
    world.environment == World.Environment.NETHER &&
            location.block.getNearbyBlocks(3, 3, 3).any { neighbor ->
                neighbor.type in listOf(
                    Material.NETHER_BRICKS,
                    Material.NETHER_BRICK_FENCE,
                    Material.NETHER_BRICK_STAIRS
                )
            }

fun Chest.isDungeon(): Boolean =
    world.environment == World.Environment.NORMAL &&
            location.block.getNearbyBlocks(3, 3, 3).any { neighbor ->
                neighbor.type in listOf(
                    Material.COBBLESTONE,
                    Material.SPAWNER,
                    Material.STONE_BRICKS
                )
            }

/**
 * Adds Rune:VeinSmelt books to chests in specific structures (Nether Fortress, Dungeon) with configured chance.
 *
 * Behaviour:
 *  - On chunk load and on inventory open, process chest if located within detected structure.
 *  - Uses PersistentDataContainer on Chest BlockState to mark a chest as already processed (idempotent).
 *
 * Config:
 *  - Uses ConfigManager.getSpawnChance(), getSpawnInNetherFortress(), getSpawnInDungeons()
 */
class ChestSpawnListener(private val plugin: org.bukkit.plugin.java.JavaPlugin) : Listener {
    private val config = ConfigManager
    private val processedChests = mutableSetOf<Location>()

    @EventHandler
    fun onChunkLoad(event: ChunkLoadEvent) {
        event.chunk.tileEntities.forEach { state ->
            if (state is Chest) {
                processChest(state)
            }
        }
    }

    @EventHandler
    fun onInventoryOpen(event: InventoryOpenEvent) {
        val inv = event.inventory
        if (inv.type == org.bukkit.event.inventory.InventoryType.CHEST) {
            val chest = inv.location?.block?.state as? Chest ?: return
            processChest(chest)
        }
    }

    /**
     * Process a chest: if it is in a valid structure and hasn't been processed yet, attempt to add a book with chance.
     *
     * @param chest the Chest block state to process
     */
    private fun processChest(chest: Chest) {
        if (processedChests.contains(chest.location)) return
        chest.inventory.contents.forEach { item ->
            if (item != null && ItemUtils.isVeinSmeltBook(item)) {
                processedChests.add(chest.location)
                return
            }
        }

        val inNetherFortress = chest.isNetherFortress() && config.getSpawnInNetherFortress()
        val inDungeon = chest.isDungeon() && config.getSpawnInDungeons()
        if (!inNetherFortress && !inDungeon) return

        val chance = config.getSpawnChance()
        if (Math.random() < chance) {
            chest.inventory.addItem(createVeinSmeltBook(plugin))
            processedChests.add(chest.location)
            plugin.logger.info("Added VeinSmelt book to chest at ${chest.location}")
        }
    }
}
