# ✨ Rune: VeinSmelt – Plugin Guide

## 📖 Overview
**Rune: VeinSmelt** is a custom Paper plugin for Minecraft **1.21.4**.  
It introduces a new rune enchantment that combines **AutoSmelt** 🔥 and **VeinMiner** ⛏ mechanics, enhancing mining and loot experience.

---

## 🛠 Features
- **Custom Enchantment – Rune: VeinSmelt**
    - 🔥 AutoSmelt: Iron & gold ores instantly drop as ingots.
    - ⛏ VeinMine: Mines all connected ores in a **3×3×3 cube** around the broken block.
    - 🎯 Works **only** on pickaxes.
    - ⚖️ Configurable block limit per cycle (default: 30).

- **Custom Loot**
    - Rune: VeinSmelt enchanted books may spawn in:
        - Nether Fortress chests.
        - Dungeon chests.
    - 📊 Configurable spawn chance (`0.05` by default).

- **Admin Commands**
    - `/rune give <player> veinsmelt`
        - Grants the specified player a **Rune: VeinSmelt book**.
        - Requires permission: `rune.give`.
    - 🎨 Colorful feedback messages.

- **Failsafe UX**
    - If inventory is full, mined items will **drop on the ground**.

---

## 📦 Installation
1. Download the compiled `.jar` file.
2. Place it in your server’s `plugins/` folder.
3. Restart the Paper server (v1.21.4).
4. A default `config.yml` will be generated at:  

---

## ⚙️ Configuration
The plugin provides a simple `config.yml`:

```yml
spawn-chance: 0.05
vein-mine:
  enabled: true
  limit: 30
auto-smelt:
  enabled: true
 ``` 
🔄 Apply changes with /reload or restart.

## 🎮 Usage

### ▶ Players
- 📕 Find **Rune: VeinSmelt books** in dungeon/fortress loot.
- 📕 Or receive them via `/rune give`.
- ⚒ Apply the rune to a **pickaxe** using an anvil.
- ⛏ Mine ores → **AutoSmelt + VeinMine** trigger automatically.
---------------------------------
### ▶ Admins
- 📕 Grant books via:
  ```bash
  /rune give <player> veinsmelt
⚙️ Adjust balance in config.yml.

🔑 Manage permissions:

rune.give → Allows giving rune books.

-----------------------
### 🧭 Example Workflow
Player obtains a Rune: VeinSmelt book.
Combines it with a Diamond Pickaxe in an anvil.
##### Mines iron ore:
✅ Drops iron ingots directly.
✅ Mines connected iron ores in a vein (up to 30).
##### Mines coal ore:
✅ Drops coal items.
✅ Connected ores mined within 3×3×3.

