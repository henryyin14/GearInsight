# GearInsight (装备洞察)

> **Minecraft 1.21.1 | MultiLoader (Fabric + NeoForge) | Pure Client-Side | Zero Dependencies**

## 1. Market Positioning & Verified Competitor Gap

Before creating this project, we verified existing 1.21.1 tooltip and RPG comparison mods on Modrinth & CurseForge:

| Mod | What it does | Why a clear gap remains |
| :--- | :--- | :--- |
| **Equipment Compare / Compare Tooltips / Tooltips Improved** | Side-by-side vanilla text tooltip comparison | Shows raw base stats only; requires library mods (e.g. Iceberg) on some loaders; does **not** compute real DPS with enchants, EHP, or % damage reduction. |
| **Pretty Tooltips / Tool Attribute Tooltips** | Injects Sharpness/Smite/BoA numbers into plain text tooltips | No side-by-side gear comparison UI; no EHP or armor+EPF damage reduction % calculation. |
| **Apothic Attributes / Mine and Slash** | Computes EHP & damage reduction % | Heavy **server-side** mechanics overhauls; cannot be installed client-only on vanilla or third-party SMP servers. |

**GearInsight's Differentiator:**
The first standalone **pure client-side, zero-dependency, dual-loader (Fabric + NeoForge)** mod that combines **exact 1.21.1 combat math** (effective DPS with attack speed, 1.5x crits, Sharpness/Smite/BoA; plus Armor + Toughness + Protection EPF total reduction % and EHP) with a **polished RPG pixel-art visual comparison card UI**.

---

## 2. Architecture

```text
GearInsight/
├── common/      # Shared combat math, UI card renderer, lang files, pixel-art textures
├── fabric/      # Fabric ClientModInitializer & platform bridge (fabric.mod.json -> client)
└── neoforge/    # NeoForge @Mod(dist = Dist.CLIENT) & platform bridge (displayTest = IGNORE_ALL_VERSION)
```

- **Mod ID:** `gearinsight`
- **Package:** `com.henry.gearinsight`
- **Core Math:** `common/src/main/java/com/henry/gearinsight/calc/CombatMath.java`
- **UI Scaffold:** `common/src/main/java/com/henry/gearinsight/client/ui/GearCardRenderer.java`

---

## 3. 3-Phase MVP Roadmap

### Phase 1: Core Math & Item Attribute Extraction
- Extract `1.21.1` `ItemAttributeModifiers` (`ATTACK_DAMAGE`, `ATTACK_SPEED`, `ARMOR`, `ARMOR_TOUGHNESS`) and `ItemEnchantments` (`Sharpness`, `Smite`, `Bane of Arthropods`, `Fire Aspect`, `Protection`, `Blast/Fire/Projectile Protection`).
- Compute live player baseline from currently equipped main-hand weapon or matching armor slot.
- Unit-test `CombatMath` against vanilla 1.21.1 damage/armor edge cases.

### Phase 2: Custom Pixel-Art RPG Card UI
- Design 9-slice RPG card frame, stat icons (`16x16`), and segmented progress bar sprites under `common/src/main/resources/assets/gearinsight/textures/gui/`.
- Render a clean side-card next to hovered gear tooltips showing:
  - Sustained DPS, Crit DPS, Hit/Crit damage
  - Combined Damage Reduction % & Effective Health (EHP)
  - Color-coded green/red delta arrows (`+18.4%` / `-6.2%`) against equipped gear.

### Phase 3: Polish, Modded Compat & Release
- Hotkey to cycle target profile (`General` / `Undead` / `Arthropod`) while hovering a weapon.
- Full compatibility with modded weapons/armor that use standard `AttributeModifiers` (Create, BetterEnd, ATM10 packs, etc.).
- Generate showcase GIFs and publish simultaneously to **Modrinth** (Fabric + NeoForge) and **CurseForge**.

---

## 4. Local macOS Setup & Commands

Minecraft 1.21.1 modding requires **JDK 21**.

1. Install JDK 21 (if not installed yet):
   ```bash
   brew install --cask temurin@21
   ```
2. Open `/Users/henry/Desktop/GearInsight` in **IntelliJ IDEA** (with Gradle JVM set to Java 21) or run via terminal:
   ```bash
   ./gradlew :fabric:runClient
   ./gradlew :neoforge:runClient
   ./gradlew build
   ```
