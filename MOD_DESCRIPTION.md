# GearInsight

**See what your gear is *actually* worth.**  
**Minecraft 1.21.1 • Fabric & NeoForge • 100% Client-Side • Safe on Vanilla & SMP Servers**

Stop guessing whether a **Smite V Axe** beats a **Sharpness V Sword**, or how much survivability a piece of **Protection IV Netherite** really adds. **GearInsight** calculates true Minecraft 1.21.1 combat and defense numbers directly in your item tooltips and compares them live against what you currently have equipped.

---

## Features

### Weapon Combat Insight
Hover over any sword, axe, or modded melee weapon to immediately see:
* **Sustained DPS** & **Crit DPS** (accounting for weapon attack speed and Minecraft's 1.5× critical hit multiplier)
* **Hit / Crit Damage** with **Sharpness** bonuses included
* **Situational Target Breakdowns**: automatic **vs Undead** (Smite) and **vs Arthropod** (Bane of Arthropods) DPS lines, plus a **Fire Aspect** indicator
* **Live Main-Hand Comparison**: green `▲` / red `▼` flat and percentage deltas against your currently equipped main-hand weapon

### Armor Defense & Effective Health (EHP)
Hover over any helmet, chestplate, leggings, or boots to see the **true net impact** on your survival:
* **Full 4-Piece Virtual Swap**: instead of showing misleading single-piece stats, GearInsight swaps the hovered piece into your current armor set to account for Minecraft's nonlinear armor, toughness, and Protection EPF scaling
* **Combined Damage Reduction %**: accurate 1.21.1 armor + toughness attenuation stacked with Protection EPF (against a standard 10-damage / 5-heart reference hit)
* **Effective Health (EHP)**: shows how much raw damage your current health pool can actually absorb with that setup
* **Situational Protection Clarity**: Fire, Blast, and Projectile Protection are shown separately as a reminder instead of artificially inflating general melee EHP

### Pure Client-Side & Modpack Friendly
* **Zero Server Requirements**: install only on your client—works seamlessly in singleplayer, LAN worlds, and vanilla or third-party multiplayer servers
* **Modded Gear Support**: reads standard Minecraft `1.21.1` attribute modifiers (`ATTACK_DAMAGE`, `ATTACK_SPEED`, `ARMOR`, `ARMOR_TOUGHNESS`) and enchantments, making it compatible with modded weapons and armor out of the box
* **Lightweight**: no bulky RPG mechanics overhaul, no gameplay changes, and no library bloat

---

## Installation

1. Install **Minecraft 1.21.1** with either **Fabric Loader** (+ Fabric API) or **NeoForge**.
2. Drop the matching `GearInsight` `.jar` file into your `.minecraft/mods` folder:
   * **Fabric**: `gearinsight-fabric-1.21.1-<version>.jar` *(requires Fabric API)*
   * **NeoForge**: `gearinsight-neoforge-1.21.1-<version>.jar` *(no extra dependencies required)*
3. Launch the game and hover over any weapon or armor piece! *(You do **not** need to install it on a server.)*

---

## Upcoming Roadmap

* **Custom RPG Side-Card UI**: a dedicated pixel-art comparison card beside the tooltip with stat icons, segmented bars, and delta arrows
* **Target Cycling Hotkey**: press a key while hovering a weapon to switch the primary comparison target between General, Undead, and Arthropod

---

## License

Licensed under the **MIT License**.
