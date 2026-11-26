# GearInsight (装备洞察)

Pure client-side **Minecraft 1.21.1** MultiLoader (**Fabric + NeoForge**) RPG gear insight mod.

Displays real weapon DPS (including attack speed, critical hits, Sharpness, Smite, and Bane of Arthropods), combined damage reduction %, Effective Health (EHP), and equipped-gear deltas in a visual comparison card.

## Project Structure

- `common/` — Shared combat math (`CombatMath`), UI card scaffold (`GearCardRenderer`), localization (`en_us` / `zh_cn`), and shared assets.
- `fabric/` — Fabric client entrypoint (`GearInsightFabricClient`) and `fabric.mod.json` (`environment: "client"`).
- `neoforge/` — NeoForge client entrypoint (`GearInsightNeoForgeClient`, `@Mod(dist = Dist.CLIENT)`) and `neoforge.mods.toml`.

See [DESIGN.md](DESIGN.md) for market positioning, formulas, and the 3-phase MVP roadmap.

## Build & Run

Minecraft 1.21.1 targets **Java 21** (Gradle 8.10 resolves a JDK 21 toolchain via Foojay; if your default system `java` is JDK 25+, run Gradle with JDK 21 or 22 in `JAVA_HOME`).

```bash
# Build common, fabric, and neoforge JARs
./gradlew build

# Launch Minecraft clients for testing
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```
