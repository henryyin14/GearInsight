# GearInsight

**See what your gear is *actually* worth.**  
**Minecraft 1.21.1 • Fabric & NeoForge • 100% Client-Side • Safe on Vanilla & SMP Servers**

Stop guessing whether a **Smite V Axe** beats a **Sharpness V Sword**, or how much survivability a piece of **Protection IV Netherite** really adds. **GearInsight** renders a crisp, vibrant **RPG pixel-art comparison side card** right beside your item tooltips—calculating true Minecraft 1.21.1 combat and defense numbers live against what you currently have equipped without cluttering vanilla text.

---

## Features

### Visual RPG Side-Card UI
* **Compact by Default, Detailed on `[Shift]`**: hover normally for a clean, unobtrusive summary; hold `Shift` anytime to expand full enchantment numerical bonuses and 4-piece armor set totals
* **Vibrant Pixel-Art Frames & Icons**: beveled gold weapon frame and cyan-gold armor frame with custom pixel sword, shield, and heart icons, flipping automatically near screen edges
* **True-Ratio 10-Cell RPG Bars**: chunky RPG grid cells with fractional pixel-accurate fills highlight exact upgrades in emerald green and downgrades in crimson red

### Weapon Combat Insight
Hover over any sword, axe, trident, mace, or modded melee weapon to immediately see:
* **Side-by-Side Normal vs Crit Columns**: Hit Damage, corresponding DPS, and clean numeric deltas (`▲ +6.4` / `▼ -1.4`) against your equipped main-hand weapon
* **Live Target Switching (`G`) & Quick Toggle (`H`)**: press `G` (customizable in Controls) while hovering weapons to cycle **General / Undead / Arthropod / Aquatic** targets on the fly (including **Smite**, **Bane of Arthropods**, and **Impaling**), or press `H` anytime to hide/show the card
* **Hold `[Shift]` Enchantment Breakdown**: see concrete numeric effects for **Sharpness**, **Smite**, **Bane of Arthropods**, **Impaling**, **Fire Aspect**, **Sweeping Edge**, **Knockback**, **Looting**, **Density**, **Breach**, and **Wind Burst**

### Armor Defense & Effective Health (EHP)
Hover over any helmet, chestplate, leggings, or boots to see the **true net impact** on your survival:
* **Full 4-Piece Virtual Swap**: swaps the hovered piece into your current armor set to account for Minecraft's nonlinear armor, toughness, and Protection EPF scaling
* **Combined Damage Reduction % & EHP**: accurate 1.21.1 reduction % on a true `0–100%` bar and Effective Health (`EHP`) delta against a 10-damage reference hit
* **Hold `[Shift]` Set & Enchant Details**: reveals your swapped 4-piece `Armor | Toughness | Protection` totals plus concrete bonuses for **Protection**, **Fire/Blast/Projectile Protection**, **Feather Falling**, **Thorns**, **Respiration**, **Depth Strider**, **Soul Speed**, and **Swift Sneak**

### Ranged, Tool & Utility Gear Support
* **Bows & Crossbows**: calculates full-draw shot & average crit damage, charge duration (`Quick Charge`), arrow spread (`Multishot`), and sustained DPS, plus **Power**, **Punch**, **Flame**, **Infinity**, and **Piercing** details on `Shift`
* **Mining Tools (Pickaxes, Shovels, Hoes, Shears)**: computes real mining speed with **Efficiency** (`+lvl²+1`), effective remaining durability with **Unbreaking**, and exact **Fortune** drop multipliers (`1.33x / 1.75x / 2.2x`) + **Silk Touch** on `Shift` *(Axes show full combat DPS plus chopping enchants)*
* **Elytra, Shields & Fishing Rods**: shows effective durability, estimated **Elytra glide minutes**, **Shield** block coverage, and **Lure** bite-wait reduction alongside **Luck of the Sea**, **Mending**, and curses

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

## Controls

* **Hold `Shift`**: expand enchantment bonuses & 4-piece armor set summary
* **`G`** *(rebindable)*: cycle weapon comparison target (`General` / `Undead` / `Arthropod` / `Aquatic`)
* **`H`** *(rebindable)*: toggle the GearInsight comparison card on/off

## License

Licensed under the **MIT License**.
