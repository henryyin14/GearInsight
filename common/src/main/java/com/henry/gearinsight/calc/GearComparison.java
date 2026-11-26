package com.henry.gearinsight.calc;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Immutable comparison models consumed by both tooltip rendering and the custom RPG comparison side card.
 */
public final class GearComparison {

    /**
     * Evaluated weapon metrics and optional comparison deltas against the player's main-hand weapon
     * for the selected {@link CombatMath.TargetType}.
     *
     * @param candidateStats   Extracted stats for the hovered weapon.
     * @param activeTarget     Target type used for {@code activeMetrics} and deltas.
     * @param activeMetrics    Metrics against {@code activeTarget}.
     * @param undeadMetrics    Non-null when the weapon has Smite.
     * @param arthropodMetrics Non-null when the weapon has Bane of Arthropods.
     * @param equippedMetrics  Main-hand weapon metrics against {@code activeTarget}, or {@code null}.
     * @param isEquipped       Whether the hovered stack is currently in the main hand.
     * @param dpsDelta         Sustained DPS delta vs equipped weapon, or {@code null}.
     * @param critDpsDelta     Crit DPS delta vs equipped weapon, or {@code null}.
     * @param hitDelta         Single hit damage delta vs equipped weapon, or {@code null}.
     */
    public record WeaponComparison(
            CombatMath.WeaponStats candidateStats,
            CombatMath.TargetType activeTarget,
            CombatMath.WeaponMetrics activeMetrics,
            CombatMath.WeaponMetrics undeadMetrics,
            CombatMath.WeaponMetrics arthropodMetrics,
            CombatMath.WeaponMetrics equippedMetrics,
            boolean isEquipped,
            CombatMath.Delta dpsDelta,
            CombatMath.Delta critDpsDelta,
            CombatMath.Delta hitDelta
    ) {
    }

    /**
     * Evaluated bow/crossbow metrics and optional comparison deltas against the player's main-hand ranged weapon.
     *
     * @param stats           Extracted ranged stats.
     * @param metrics         Evaluated bow/crossbow metrics.
     * @param equippedMetrics Main-hand ranged metrics if holding a bow/crossbow, or {@code null}.
     * @param isEquipped      Whether the hovered stack is in the main hand.
     * @param dpsDelta        Sustained DPS delta vs equipped ranged weapon, or {@code null}.
     * @param shotDelta       Average crit shot damage delta vs equipped ranged weapon, or {@code null}.
     */
    public record RangedComparison(
            CombatMath.RangedStats stats,
            CombatMath.RangedMetrics metrics,
            CombatMath.RangedMetrics equippedMetrics,
            boolean isEquipped,
            CombatMath.Delta dpsDelta,
            CombatMath.Delta shotDelta
    ) {
    }

    /**
     * Evaluated mining tool metrics and optional comparison deltas against the player's main-hand tool.
     *
     * @param stats           Extracted tool stats.
     * @param metrics         Evaluated mining speed and effective durability.
     * @param equippedMetrics Main-hand tool metrics if holding a mining tool, or {@code null}.
     * @param isEquipped      Whether the hovered stack is in the main hand.
     * @param speedDelta      Mining speed delta vs equipped tool, or {@code null}.
     * @param durabilityDelta Effective max durability delta vs equipped tool, or {@code null}.
     */
    public record ToolComparison(
            CombatMath.ToolStats stats,
            CombatMath.ToolMetrics metrics,
            CombatMath.ToolMetrics equippedMetrics,
            boolean isEquipped,
            CombatMath.Delta speedDelta,
            CombatMath.Delta durabilityDelta
    ) {
    }

    /**
     * Evaluated full-set armor metrics (with candidate piece virtually swapped into its slot)
     * and comparison deltas against the player's current armor set.
     *
     * @param slot                       Target armor slot for the candidate piece.
     * @param candidateSetStats          Combined 4-piece armor stats with candidate equipped.
     * @param candidateSetMetrics        Resulting damage reduction and EHP with candidate equipped.
     * @param equippedSetMetrics         Current equipped 4-piece metrics when comparing, or {@code null}.
     * @param pieceSpecializedProtLevel  Situational protection level on the candidate piece.
     * @param isEquipped                 Whether the hovered stack is currently equipped in {@code slot}.
     * @param reductionPercentPointDelta Change in total damage reduction in percentage points, or {@code null}.
     * @param ehpDelta                   Change in Effective Health (EHP), or {@code null}.
     */
    public record ArmorComparison(
            EquipmentSlot slot,
            CombatMath.ArmorStats candidateSetStats,
            CombatMath.ArmorMetrics candidateSetMetrics,
            CombatMath.ArmorMetrics equippedSetMetrics,
            int pieceSpecializedProtLevel,
            boolean isEquipped,
            CombatMath.Delta reductionPercentPointDelta,
            CombatMath.Delta ehpDelta
    ) {
    }

    private GearComparison() {
    }

    /**
     * Builds a {@link WeaponComparison} for {@code stack} relative to {@code player}'s main-hand item
     * against {@link CombatMath.TargetType#GENERAL}.
     *
     * @param stack  Candidate weapon stack.
     * @param player Player context.
     * @return Computed weapon comparison.
     */
    public static WeaponComparison compareWeapon(ItemStack stack, Player player) {
        return compareWeapon(stack, player, CombatMath.TargetType.GENERAL);
    }

    /**
     * Builds a {@link WeaponComparison} for {@code stack} relative to {@code player}'s main-hand item
     * evaluated against {@code target}.
     *
     * @param stack  Candidate weapon stack.
     * @param player Player context.
     * @param target Target type to evaluate both candidate and equipped weapons against.
     * @return Computed weapon comparison.
     */
    public static WeaponComparison compareWeapon(ItemStack stack, Player player, CombatMath.TargetType target) {
        CombatMath.TargetType effectiveTarget = target != null ? target : CombatMath.TargetType.GENERAL;
        CombatMath.WeaponStats candidateStats = GearExtractor.extractWeaponStats(stack, player);
        CombatMath.WeaponMetrics activeMetrics = CombatMath.calculateWeaponMetrics(candidateStats, effectiveTarget);
        CombatMath.WeaponMetrics undead = candidateStats.smiteLevel() > 0
                ? CombatMath.calculateWeaponMetrics(candidateStats, CombatMath.TargetType.UNDEAD)
                : null;
        CombatMath.WeaponMetrics arthropod = candidateStats.baneLevel() > 0
                ? CombatMath.calculateWeaponMetrics(candidateStats, CombatMath.TargetType.ARTHROPOD)
                : null;

        ItemStack equipped = player.getMainHandItem();
        boolean isEquipped = stack == equipped;

        CombatMath.WeaponMetrics equippedMetrics = null;
        CombatMath.Delta dpsDelta = null;
        CombatMath.Delta critDpsDelta = null;
        CombatMath.Delta hitDelta = null;

        if (!isEquipped && GearExtractor.isWeapon(equipped, player)) {
            CombatMath.WeaponStats equippedStats = GearExtractor.extractWeaponStats(equipped, player);
            equippedMetrics = CombatMath.calculateWeaponMetrics(equippedStats, effectiveTarget);
            dpsDelta = CombatMath.calculateDelta(activeMetrics.sustainedDps(), equippedMetrics.sustainedDps());
            critDpsDelta = CombatMath.calculateDelta(activeMetrics.critDps(), equippedMetrics.critDps());
            hitDelta = CombatMath.calculateDelta(activeMetrics.hitDamage(), equippedMetrics.hitDamage());
        }

        return new WeaponComparison(
                candidateStats,
                effectiveTarget,
                activeMetrics,
                undead,
                arthropod,
                equippedMetrics,
                isEquipped,
                dpsDelta,
                critDpsDelta,
                hitDelta
        );
    }

    /**
     * Builds a {@link RangedComparison} for a bow or crossbow relative to {@code player}'s main hand.
     *
     * @param stack  Candidate bow or crossbow stack.
     * @param player Player context.
     * @return Computed ranged comparison.
     */
    public static RangedComparison compareRanged(ItemStack stack, Player player) {
        CombatMath.RangedStats stats = GearExtractor.extractRangedStats(stack);
        CombatMath.RangedMetrics metrics = CombatMath.calculateRangedMetrics(stats);

        ItemStack equipped = player.getMainHandItem();
        boolean isEquipped = stack == equipped;

        CombatMath.RangedMetrics equippedMetrics = null;
        CombatMath.Delta dpsDelta = null;
        CombatMath.Delta shotDelta = null;

        if (!isEquipped && GearExtractor.isRanged(equipped)) {
            equippedMetrics = CombatMath.calculateRangedMetrics(GearExtractor.extractRangedStats(equipped));
            dpsDelta = CombatMath.calculateDelta(metrics.dps(), equippedMetrics.dps());
            shotDelta = CombatMath.calculateDelta(metrics.avgCritHit(), equippedMetrics.avgCritHit());
        }

        return new RangedComparison(stats, metrics, equippedMetrics, isEquipped, dpsDelta, shotDelta);
    }

    /**
     * Builds a {@link ToolComparison} for a mining tool relative to {@code player}'s main-hand tool.
     *
     * @param stack  Candidate mining tool stack.
     * @param player Player context.
     * @return Computed tool comparison.
     */
    public static ToolComparison compareTool(ItemStack stack, Player player) {
        CombatMath.ToolStats stats = GearExtractor.extractToolStats(stack);
        CombatMath.ToolMetrics metrics = CombatMath.calculateToolMetrics(stats);

        ItemStack equipped = player.getMainHandItem();
        boolean isEquipped = stack == equipped;

        CombatMath.ToolMetrics equippedMetrics = null;
        CombatMath.Delta speedDelta = null;
        CombatMath.Delta durabilityDelta = null;

        if (!isEquipped && GearExtractor.isMiningTool(equipped)) {
            equippedMetrics = CombatMath.calculateToolMetrics(GearExtractor.extractToolStats(equipped));
            speedDelta = CombatMath.calculateDelta(metrics.effectiveMiningSpeed(), equippedMetrics.effectiveMiningSpeed());
            durabilityDelta = CombatMath.calculateDelta(metrics.effectiveMaxDurability(), equippedMetrics.effectiveMaxDurability());
        }

        return new ToolComparison(stats, metrics, equippedMetrics, isEquipped, speedDelta, durabilityDelta);
    }

    /**
     * Builds an {@link ArmorComparison} for {@code stack} by virtually swapping it into its armor slot
     * and comparing against {@code player}'s currently equipped armor set.
     *
     * @param stack  Candidate armor stack.
     * @param player Player context.
     * @return Computed armor comparison, or {@code null} if {@code stack} has no humanoid armor slot.
     */
    public static ArmorComparison compareArmor(ItemStack stack, Player player) {
        EquipmentSlot slot = GearExtractor.getPlayerArmorSlot(stack);
        if (slot == null) {
            return null;
        }

        GearExtractor.ArmorPieceStats pieceStats = GearExtractor.extractSingleArmorPiece(stack, slot);
        ItemStack equippedPiece = player.getItemBySlot(slot);
        boolean isEquipped = stack == equippedPiece;

        double maxHealth = Math.max(1.0, player.getMaxHealth());
        double incomingDamage = GearExtractor.DEFAULT_REFERENCE_INCOMING_DAMAGE;

        CombatMath.ArmorStats candidateSetStats = GearExtractor.extractFullArmorSet(player, slot, stack);
        CombatMath.ArmorMetrics candidateSetMetrics = CombatMath.calculateArmorMetrics(
                candidateSetStats,
                incomingDamage,
                maxHealth
        );

        CombatMath.ArmorMetrics equippedSetMetrics = null;
        CombatMath.Delta reductionPointDelta = null;
        CombatMath.Delta ehpDelta = null;

        if (!isEquipped) {
            CombatMath.ArmorStats equippedSetStats = GearExtractor.extractFullArmorSet(player, null, null);
            equippedSetMetrics = CombatMath.calculateArmorMetrics(
                    equippedSetStats,
                    incomingDamage,
                    maxHealth
            );

            reductionPointDelta = CombatMath.calculateDelta(
                    candidateSetMetrics.totalReductionRatio() * 100.0,
                    equippedSetMetrics.totalReductionRatio() * 100.0
            );
            ehpDelta = CombatMath.calculateDelta(
                    candidateSetMetrics.effectiveHealth(),
                    equippedSetMetrics.effectiveHealth()
            );
        }

        return new ArmorComparison(
                slot,
                candidateSetStats,
                candidateSetMetrics,
                equippedSetMetrics,
                pieceStats.specializedProtLevel(),
                isEquipped,
                reductionPointDelta,
                ehpDelta
        );
    }
}
