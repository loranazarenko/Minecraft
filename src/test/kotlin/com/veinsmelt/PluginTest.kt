package com.veinsmelt

import be.seeseemelk.mockbukkit.MockBukkit
import be.seeseemelk.mockbukkit.ServerMock
import be.seeseemelk.mockbukkit.block.BlockMock
import be.seeseemelk.mockbukkit.entity.PlayerMock
import com.veinsmelt.config.ConfigManager
import com.veinsmelt.constants.Constants
import com.veinsmelt.enchantments.EnchantmentManager
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.EnchantmentStorageMeta
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertNotNull

class PluginTest {
    private lateinit var server: ServerMock
    private lateinit var plugin: VeinSmeltPlugin
    private lateinit var player: PlayerMock

    @BeforeEach
    fun setup() {
        server = MockBukkit.mock()
        plugin = MockBukkit.load(VeinSmeltPlugin::class.java)
        player = server.addPlayer("TestPlayer")
    }

    @AfterEach
    fun tearDown() {
        MockBukkit.unmock()
    }

    @Test
    fun `rune give veinsmelt gives book`() {
        player.addAttachment(plugin, "rune.give", true)
        val result = server.dispatchCommand(player, "rune give TestPlayer veinsmelt")
        Assertions.assertTrue(result, "Command 'rune give TestPlayer' failed.")

        val contents = player.inventory.contents.filterNotNull()
        println("Содержимое инвентаря: ${contents.map { it.type }}")
        Assertions.assertTrue(contents.isNotEmpty(), "Inventory should contain items")

        val book = contents.find { it.type == Material.ENCHANTED_BOOK }
        Assertions.assertNotNull(book, "Should have an enchanted book")

        val meta = book!!.itemMeta as EnchantmentStorageMeta

        val expectedName = Component.text("Rune: VeinSmelt")
            .color(NamedTextColor.DARK_PURPLE)
            .decoration(TextDecoration.ITALIC, false)
        Assertions.assertEquals(expectedName, meta.displayName())

        val key = NamespacedKey(plugin, Constants.ENCHANTMENT_VEINSMELT)
        val enchantment = EnchantmentManager.veinSmeltEnchant

        println("Create key: $key")
        println("Find enchantment: $enchantment")
        println("Enchantments in book: ${meta.storedEnchants}")
        Assertions.assertTrue(meta.hasStoredEnchant(enchantment))
    }

    @Test
    fun `autoSmelt should smelt iron ore to ingot`() {
        plugin.config.set("auto-smelt.enabled", true)
        plugin.config.set("vein-mine.enabled", false)
        plugin.saveConfig()

        val pick = ItemStack(Material.IRON_PICKAXE)
        pick.addUnsafeEnchantment(EnchantmentManager.veinSmeltEnchant, 1)
        player.inventory.setItemInMainHand(pick)

        val block = server.getWorlds()[0]
            .getBlockAt(0, 64, 0) as BlockMock
        block.type = Material.IRON_ORE

        val event = BlockBreakEvent(block, player)
        server.pluginManager.callEvent(event)

        val contents = player.inventory.contents.filterNotNull()
        Assertions.assertTrue(
            contents.any { it.type == Material.IRON_INGOT },
            "Expected iron ingot, got $contents"
        )
    }

    @Test
    fun `veinMine should break connected ores up to limit`() {
        println("Test started")
        plugin.onEnable()
        assertNotNull(
            EnchantmentManager.veinSmeltEnchant,
            "VeinSmelt enchantment not registered"
        )
        plugin.config.set("vein-mine.enabled", true)
        plugin.config.set("auto-smelt.enabled", false)
        plugin.config.set("vein-mine.limit", 30)
        plugin.saveConfig()
        plugin.reloadConfig()
        ConfigManager.loadConfig(plugin)

        println("Config enabled: ${plugin.config.getBoolean("vein-mine.enabled")}")
        val pick = ItemStack(Material.DIAMOND_PICKAXE)
        val veinSmeltEnchant = EnchantmentManager.veinSmeltEnchant
        assertNotNull(veinSmeltEnchant, "VeinSmelt enchantment not registered")
        pick.addUnsafeEnchantment(veinSmeltEnchant, 1)

        player.inventory.setItemInMainHand(pick)
        println("Enchant applied: ${pick.enchantments.containsKey(EnchantmentManager.veinSmeltEnchant)}")

        val world = server.getWorlds()[0]
        val blocks = mutableListOf<BlockMock>()
        for (x in 1..3) {
            for (z in 1..3) {
                val b = world.getBlockAt(x, 64, z) as BlockMock
                b.type = Material.COAL_ORE
                blocks += b
            }
        }

        val centerBlock = blocks.first {
            it.location.blockX == 2 &&
                    it.location.blockY == 64 &&
                    it.location.blockZ == 2
        }

        player.simulateBlockBreak(centerBlock)
        Assertions.assertTrue(blocks.all { it.type == Material.AIR })
        println(player.inventory.contents)
        val totalCoal = player.inventory.contents.filterNotNull()
            .filter { it.type == Material.COAL }
            .sumOf { it.amount }

        println(totalCoal)
        Assertions.assertEquals(
            9, totalCoal,
            "Expected 9 coal drops, got $totalCoal"
        )
    }
}