## RuneEnchantments (Rune: VeinSmelt)
### Summary

#### RuneEnchantments - 
* adds a custom enchantment — Rune: VeinSmelt — which combines AutoSmelt and VeinMiner mechanics for pickaxes.

#### AutoSmelt: 
* iron/gold ores drop ingots directly.

#### VeinMiner: 
* when mining ore blocks the same ore in an adjacent 3×3×3 area will be mined automatically (configurable limit).

#### The plugin also can spawn 
* Rune books (Rune: VeinSmelt) in dungeons and Nether fortress chests with configurable chance. Admins can give runes via /rune give <player> <type> (permission: rune.give).

#### Package: com.veinsmelt (plugin entry / lifecycle)
Contains the plugin bootstrap and general wiring.
* Responsibilities
Plugin lifecycle: onEnable() / onDisable().
Bootstraps managers (ConfigManager), registers listeners and commands.
Central place for dependency injection (pass plugin instance to managers/utilities).

#### Package: com.veinsmelt.config
Centralised configuration access and defaults.
* Responsibilities
Provide typed getters for configuration values.
Save and reload configuration safely.
Provide default config file on first run.
#### Config file layout 
spawn-chance: 0.05
vein-mine:
    enabled: true
    limit: 30
auto-smelt:
    enabled: true

#### Package: com.veinsmelt.commands
Admin and player command handlers.
* Responsibilities
Implement admin commands for giving runes and other management tasks.
Handle permission checks, argument validation, and localized messages.
* UX/Validation
Check permission early and return informative, colored messages.
Validate target player exists (getPlayerExact), validate type and respond with usage/help on bad args.

#### Package: com.veinsmelt.constants
Central place for constant values, keys and message templates.
* Responsibilities
Hold string constants for:
Namespaced keys: plugin ID, PDC key names ("veinsmelt_mark", "veinsmelt_loot_added").
Message templates (or default messages if you want the code to fallback).
Config key names (to avoid string duplication).
Avoid hardcoding strings across files — import Constants instead.

#### Package: com.veinsmelt.enchantments
Detection/representation of the custom enchant and PDC fallback.
* Responsibilities
Represent the concept of the Rune:VeinSmelt enchant.
Provide detection helpers for items (either stored enchant or PDC marker).

#### Package: com.veinsmelt.listeners
Event listeners — core gameplay logic and chest looter.
* Responsibilities
Handle BlockBreakEvent (vein mining & auto-smelt).
Handle chest detection and loot injection (ChunkLoadEvent, InventoryOpenEvent).
Handle inventory interactions to avoid accidental deletion of rune books.

#### Package: com.veinsmelt.utils
* Responsibilities
Item creation (rune book), PDC helpers, mapping ore -> drop/smelted results, pickaxe checks, utility methods for giving/dropping items.

#### Package: com.veinsmelt.tests (unit tests)
Contains automated tests (MockBukkit) that verify plugin behavior.
* Responsibilities
Unit & integration tests using MockBukkit.
Provide high-confidence checks for the main features:
1. rune give veinsmelt gives book
2. autoSmelt should smelt iron ore to ingot
3. veinMine should break connected ores up to limit
* How to run:
./gradlew test (MockBukkit environment)
Note: MockBukkit may not fully emulate Paper behavior (e.g., tool.damage); 
tests should use safeDamageTool and/or avoid relying on tool durability.

#### Files
1. plugin.yml: plugin metadata, commands, permissions (rune.give), api-version 1.21.
2. config.yml: default config as documented earlier.

###  Installation (Paper 1.21.4)
#### Build
1. Using Gradle: ./gradlew clean build
2. The plugin jar will be in build/libs/ (e.g. RuneEnchantments-1.0.jar).
#### Deploy
1. Copy the jar into your Paper server plugins/ folder.
2. Start or restart the Paper server (Paper 1.21.4 recommended).
3. On first run plugin will create default config at plugins/<plugin-folder>/config.yml.
#### Permissions
* To give runes via command, grant rune.give permission (defaults to op if declared in plugin.yml).
### Applying a rune
* Give the player a rune book: /rune give <player> veinsmelt (requires rune.give).
* Apply the rune to a pickaxe via an anvil (place pickaxe left, rune book right). The result will be a pickaxe marked with Rune: VeinSmelt.
* Alternatively, server admins can create pre-marked tools via commands or give enchanted items.
### Testing
* For development tests we use MockBukkit for unit tests. 
* Run ./gradlew test to execute automated checks.