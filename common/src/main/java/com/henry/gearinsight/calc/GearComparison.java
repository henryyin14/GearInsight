package com.henry.gearinsight.calc;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Immutable comparison models consumed by both tooltip rendering and the custom RPG comparison side card.
 */
public final class GearComparison {

    /**
     * Evaluated weapon metrics and optional comparison deltas against the player's main-hand weapon.
     *
     * @param candidateStats   Extracted stats for the hovered weapon.
     * @param generalMetrics   Metrics against general targets.
     * @param undeadMetrics    Non-null when the weapon has Smite.
     * @param arthropodMetrics Non-null when the weapon has Bane of Arthropods.
     * @param equippedMetrics  Main-hand weapon metrics when comparing against a different weapon, or {@code null}.
     * @param isEquipped       Whether the hovered stack is currently in the main hand.
     * @param dpsDelta         Sustained DPS delta vs equipped weapon, or {@code null}.
     * @param critDpsDelta     Crit DPS delta vs equipped weapon, or {@code null}.
     * @param hitDelta         Single hit damage delta vs equipped weapon, or {@code null}.
     */
    public record WeaponComparison(
            CombatMath.WeaponStats candidateStats,
            CombatMath.WeaponMetrics generalMetrics,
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
     * Builds a {@link WeaponComparison} for {@code stack} relative to {@code player}'s main-hand item.
     *
     * @param stack  Candidate weapon stack.
     * @param player Player context.
     * @return Computed weapon comparison.
     */
    public static WeaponComparison compareWeapon(ItemStack stack, Player player) {
        CombatMath.WeaponStats candidateStats = GearExtractor.extractWeaponStats(stack, player);
        CombatMath.WeaponMetrics general = CombatMath.calculateWeaponMetrics(candidateStats, CombatMath.TargetType.GENERAL);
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
            equippedMetrics = CombatMath.calculateWeaponMetrics(equippedStats, CombatMath.TargetType.GENERAL);
            dpsDelta = CombatMath.calculateDelta(general.sustainedDps(), equippedMetrics.sustainedDps());
            critDpsDelta = CombatMath.calculateDelta(general.critDps(), equippedMetrics.critDps());
            hitDelta = CombatMath.calculateDelta(general.hitDamage(), equippedMetrics.hitDamage());
        }

        return new WeaponComparison(
                candidateStats,
                general,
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
