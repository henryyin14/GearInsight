package com.henry.gearinsight.calc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatMathTest {

    private static final double TOLERANCE = 1e-4;

    @Test
    void diamondSwordUnenchantedMetrics() {
        CombatMath.WeaponStats stats = new CombatMath.WeaponStats(7.0, 1.6, 0, 0, 0, 0);
        CombatMath.WeaponMetrics metrics = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.GENERAL);

        assertEquals(7.0, metrics.hitDamage(), TOLERANCE);
        assertEquals(10.5, metrics.critDamage(), TOLERANCE);
        assertEquals(11.2, metrics.sustainedDps(), TOLERANCE);
        assertEquals(16.8, metrics.critDps(), TOLERANCE);
    }

    @Test
    void netheriteSwordSharpnessFiveMetrics() {
        CombatMath.WeaponStats stats = new CombatMath.WeaponStats(8.0, 1.6, 5, 0, 0, 0);
        CombatMath.WeaponMetrics metrics = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.GENERAL);

        assertEquals(11.0, metrics.hitDamage(), TOLERANCE);
        assertEquals(15.0, metrics.critDamage(), TOLERANCE);
        assertEquals(17.6, metrics.sustainedDps(), TOLERANCE);
        assertEquals(24.0, metrics.critDps(), TOLERANCE);
    }

    @Test
    void netheriteAxeSmiteFiveGeneralVsUndead() {
        CombatMath.WeaponStats stats = new CombatMath.WeaponStats(10.0, 1.0, 0, 5, 0, 0);

        CombatMath.WeaponMetrics general = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.GENERAL);
        assertEquals(10.0, general.hitDamage(), TOLERANCE);
        assertEquals(15.0, general.critDamage(), TOLERANCE);
        assertEquals(10.0, general.sustainedDps(), TOLERANCE);

        CombatMath.WeaponMetrics undead = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.UNDEAD);
        assertEquals(22.5, undead.hitDamage(), TOLERANCE);
        assertEquals(27.5, undead.critDamage(), TOLERANCE);
        assertEquals(22.5, undead.sustainedDps(), TOLERANCE);
        assertEquals(27.5, undead.critDps(), TOLERANCE);
    }

    @Test
    void baneOfArthropodsFiveGeneralVsArthropod() {
        CombatMath.WeaponStats stats = new CombatMath.WeaponStats(7.0, 1.6, 0, 0, 5, 0);

        CombatMath.WeaponMetrics general = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.GENERAL);
        assertEquals(7.0, general.hitDamage(), TOLERANCE);

        CombatMath.WeaponMetrics arthropod = CombatMath.calculateWeaponMetrics(stats, CombatMath.TargetType.ARTHROPOD);
        assertEquals(19.5, arthropod.hitDamage(), TOLERANCE);
        assertEquals(23.0, arthropod.critDamage(), TOLERANCE);
        assertEquals(31.2, arthropod.sustainedDps(), TOLERANCE);
    }

    @Test
    void impalingFiveGeneralVsAquatic() {
        CombatMath.WeaponStats trident = new CombatMath.WeaponStats(9.0, 1.1, 0, 0, 0, 0, 5);

        CombatMath.WeaponMetrics general = CombatMath.calculateWeaponMetrics(trident, CombatMath.TargetType.GENERAL);
        assertEquals(9.0, general.hitDamage(), TOLERANCE);

        CombatMath.WeaponMetrics aquatic = CombatMath.calculateWeaponMetrics(trident, CombatMath.TargetType.AQUATIC);
        assertEquals(21.5, aquatic.hitDamage(), TOLERANCE);
        assertEquals(26.0, aquatic.critDamage(), TOLERANCE);
        assertEquals(23.65, aquatic.sustainedDps(), TOLERANCE);
    }

    @Test
    void fullDiamondArmorUnenchantedMetrics() {
        CombatMath.ArmorStats stats = new CombatMath.ArmorStats(20.0, 8.0, 0, 0);
        CombatMath.ArmorMetrics metrics = CombatMath.calculateArmorMetrics(stats, 10.0, 20.0);

        assertEquals(0.70, metrics.armorReductionRatio(), TOLERANCE);
        assertEquals(0.0, metrics.enchantReductionRatio(), TOLERANCE);
        assertEquals(0.70, metrics.totalReductionRatio(), TOLERANCE);
        assertEquals(66.6667, metrics.effectiveHealth(), TOLERANCE);
    }

    @Test
    void fullNetheriteArmorProtectionFourMetrics() {
        CombatMath.ArmorStats stats = new CombatMath.ArmorStats(20.0, 12.0, 16, 0);
        CombatMath.ArmorMetrics metrics = CombatMath.calculateArmorMetrics(stats, 10.0, 20.0);

        assertEquals(0.72, metrics.armorReductionRatio(), TOLERANCE);
        assertEquals(0.64, metrics.enchantReductionRatio(), TOLERANCE);
        assertEquals(0.8992, metrics.totalReductionRatio(), TOLERANCE);
        assertEquals(198.4127, metrics.effectiveHealth(), TOLERANCE);
    }

    @Test
    void protectionEpfCapsAtTwenty() {
        CombatMath.ArmorStats stats = new CombatMath.ArmorStats(20.0, 12.0, 16, 4);
        CombatMath.ArmorMetrics metrics = CombatMath.calculateArmorMetrics(stats, 10.0, 20.0);

        assertEquals(0.80, metrics.enchantReductionRatio(), TOLERANCE);
    }

    @Test
    void calculateDeltaHandlesPositiveNegativeEqualAndZeroBaseline() {
        CombatMath.Delta upgrade = CombatMath.calculateDelta(15.0, 10.0);
        assertEquals(5.0, upgrade.flatDiff(), TOLERANCE);
        assertEquals(50.0, upgrade.percentDiff(), TOLERANCE);

        CombatMath.Delta downgrade = CombatMath.calculateDelta(8.0, 10.0);
        assertEquals(-2.0, downgrade.flatDiff(), TOLERANCE);
        assertEquals(-20.0, downgrade.percentDiff(), TOLERANCE);

        CombatMath.Delta equal = CombatMath.calculateDelta(10.0, 10.0);
        assertEquals(0.0, equal.flatDiff(), TOLERANCE);
        assertEquals(0.0, equal.percentDiff(), TOLERANCE);

        CombatMath.Delta zeroBase = CombatMath.calculateDelta(10.0, 0.0);
        assertEquals(10.0, zeroBase.flatDiff(), TOLERANCE);
        assertEquals(0.0, zeroBase.percentDiff(), TOLERANCE);
    }

    @Test
    void negativeInputsAreClampedSafely() {
        CombatMath.WeaponMetrics weapon = CombatMath.calculateWeaponMetrics(
                new CombatMath.WeaponStats(5.0, -2.0, 0, -1, -1, 0),
                CombatMath.TargetType.UNDEAD
        );
        assertEquals(0.0, weapon.sustainedDps(), TOLERANCE);
        assertEquals(5.0, weapon.hitDamage(), TOLERANCE);

        CombatMath.ArmorMetrics armor = CombatMath.calculateArmorMetrics(
                new CombatMath.ArmorStats(-5.0, -4.0, -3, -2),
                10.0,
                20.0
        );
        assertEquals(0.0, armor.armorReductionRatio(), TOLERANCE);
        assertEquals(0.0, armor.enchantReductionRatio(), TOLERANCE);
        assertEquals(0.0, armor.totalReductionRatio(), TOLERANCE);
        assertEquals(20.0, armor.effectiveHealth(), TOLERANCE);
    }

    @Test
    void nonFiniteInputsDoNotProduceNaNOrInfinity() {
        CombatMath.WeaponMetrics weapon = CombatMath.calculateWeaponMetrics(
                new CombatMath.WeaponStats(Double.NaN, Double.POSITIVE_INFINITY, 0, 0, 0, 0),
                CombatMath.TargetType.GENERAL
        );
        assertTrue(Double.isFinite(weapon.hitDamage()));
        assertTrue(Double.isFinite(weapon.critDamage()));
        assertTrue(Double.isFinite(weapon.sustainedDps()));
        assertTrue(Double.isFinite(weapon.critDps()));

        CombatMath.ArmorMetrics armor = CombatMath.calculateArmorMetrics(
                new CombatMath.ArmorStats(Double.NaN, Double.NEGATIVE_INFINITY, 0, 0),
                Double.NaN,
                Double.POSITIVE_INFINITY
        );
        assertTrue(Double.isFinite(armor.armorReductionRatio()));
        assertTrue(Double.isFinite(armor.enchantReductionRatio()));
        assertTrue(Double.isFinite(armor.totalReductionRatio()));
        assertTrue(Double.isFinite(armor.effectiveHealth()));

        CombatMath.Delta delta = CombatMath.calculateDelta(Double.NaN, Double.POSITIVE_INFINITY);
        assertEquals(0.0, delta.flatDiff(), TOLERANCE);
        assertEquals(0.0, delta.percentDiff(), TOLERANCE);
    }

    @Test
    void rangedBowAndCrossbowMetricsMatchVanilla() {
        CombatMath.RangedMetrics plainBow = CombatMath.calculateRangedMetrics(
                new CombatMath.RangedStats(false, 0, 0, 0, 0, 0)
        );
        assertEquals(6.0, plainBow.baseHit(), TOLERANCE);
        assertEquals(8.0, plainBow.avgCritHit(), TOLERANCE);
        assertEquals(1.0, plainBow.drawSeconds(), TOLERANCE);
        assertEquals(8.0, plainBow.dps(), TOLERANCE);

        CombatMath.RangedMetrics powerFiveBow = CombatMath.calculateRangedMetrics(
                new CombatMath.RangedStats(false, 5, 0, 0, 0, 0)
        );
        assertEquals(14.0, powerFiveBow.baseHit(), TOLERANCE);
        assertEquals(18.0, powerFiveBow.avgCritHit(), TOLERANCE);
        assertEquals(18.0, powerFiveBow.dps(), TOLERANCE);

        CombatMath.RangedMetrics plainCrossbow = CombatMath.calculateRangedMetrics(
                new CombatMath.RangedStats(true, 0, 0, 0, 0, 0)
        );
        assertEquals(7.0, plainCrossbow.baseHit(), TOLERANCE);
        assertEquals(9.0, plainCrossbow.avgCritHit(), TOLERANCE);
        assertEquals(1.25, plainCrossbow.drawSeconds(), TOLERANCE);
        assertEquals(7.2, plainCrossbow.dps(), TOLERANCE);

        CombatMath.RangedMetrics qcThreeMultishot = CombatMath.calculateRangedMetrics(
                new CombatMath.RangedStats(true, 0, 3, 1, 0, 0)
        );
        assertEquals(0.50, qcThreeMultishot.drawSeconds(), TOLERANCE);
        assertEquals(18.0, qcThreeMultishot.dps(), TOLERANCE);
        assertEquals(3, qcThreeMultishot.arrowCount());
    }

    @Test
    void toolAndUnbreakingDurabilityMultipliersMatchVanilla() {
        CombatMath.ToolMetrics netheritePick = CombatMath.calculateToolMetrics(
                new CombatMath.ToolStats(9.0, 5, 2031, 0, 3)
        );
        assertEquals(35.0, netheritePick.effectiveMiningSpeed(), TOLERANCE);
        assertEquals(8124.0, netheritePick.effectiveMaxDurability(), TOLERANCE);
        assertEquals(8124.0, netheritePick.effectiveRemainingDurability(), TOLERANCE);

        assertEquals(4.0, CombatMath.calculateEffectiveDurabilityMultiplier(3, false), TOLERANCE);
        assertEquals(1.25, CombatMath.calculateEffectiveDurabilityMultiplier(1, true), TOLERANCE);
        assertEquals(1.363636, CombatMath.calculateEffectiveDurabilityMultiplier(2, true), TOLERANCE);
        assertEquals(1.428571, CombatMath.calculateEffectiveDurabilityMultiplier(3, true), TOLERANCE);
    }
}
