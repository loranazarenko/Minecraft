package com.veinsmelt.constants

object Constants {
    const val PLUGIN_NAME = "VeinSmeltPlugin"
    const val PLUGIN_VERSION = "1.0.0"

    // Конфігураційні ключі
    const val CONFIG_SPAWN_CHANCE = "spawn-chance"
    const val CONFIG_VEIN_MINE_ENABLED = "vein-mine.enabled"
    const val CONFIG_AUTO_SMELT_ENABLED = "auto-smelt.enabled"
    const val CONFIG_VEIN_MINE_LIMIT = "vein-mine.limit"

    // Назва чарування
    const val ENCHANTMENT_VEINSMELT = "veinsmelt"
    const val PLUGIN_ID = "veinsmelt"

    // Повідомлення
    const val MESSAGE_GIVE_SUCCESS = "&aYou received a book with a spell. Rune: VeinSmelt!"
    const val MESSAGE_GIVE_NO_PERMISSION = "&cYou do not have permission for this command!"
    const val MESSAGE_GIVE_INVALID_TYPE = "&cWrong type of spell! Use 'veinsmelt'"
    const val MESSAGE_NO_SPACE = "&cThere is no space in the inventory! Items have fallen to the ground."
    const val MESSAGE_VEIN_MINE_LIMIT = "&aYou have extracted {count} blocks!"
}