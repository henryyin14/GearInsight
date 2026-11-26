package com.henry.gearinsight.calc;

/**
 * Pure, dependency-free Minecraft 1.21.1 combat, ranged, tool, and defense math helpers.
 * Used by both tooltip/card rendering and offline unit verification.
 */
public final class CombatMath {

    private CombatMath() {
    }

    public enum TargetType {
        GENERAL,
        UNDEAD,
        ARTHROPOD,
        AQUATIC
    }

    public record WeaponStats(
            double baseDamage,
            double attackSpeed,
            int sharpnessLevel,
            int smiteLevel,
            int baneLevel,
            int fireAspectLevel,
            int impalingLevel
    ) {
        public WeaponStats(
                double baseDamage,
                double attackSpeed,
                int sharpnessLevel,
                int smiteLevel,
                int baneLevel,
                int fireAspectLevel
        ) {
            this(baseDamage, attackSpeed, sharpnessLevel, smiteLevel, baneLevel, fireAspectLevel, 0);
        }
    }

    public record WeaponMetrics(
            double hitDamage,
            double critDamage,
            double sustainedDps,
            double critDps
    ) {
    }

    public record RangedStats(
            boolean isCrossbow,
            int powerLevel,
            int quickChargeLevel,
            int multishotLevel,
            int piercingLevel,
            int flameLevel
    ) {
    }

    public record RangedMetrics(
            double baseHit,
            double avgCritHit,
            double drawSeconds,
            double dps,
            int arrowCount
    ) {
    }

    public record ToolStats(
            double baseMiningSpeed,
            int efficiencyLevel,
            int maxDurability,
            int currentDamage,
            int unbreakingLevel
    ) {
    }

    public record ToolMetrics(
            double effectiveMiningSpeed,
            double effectiveMaxDurability,
            double effectiveRemainingDurability
    ) {
    }

    public record ArmorStats(
            double armor,
            double toughness,
            int protectionLevel,
            int specializedProtLevel
    ) {
    }

    public record ArmorMetrics(
            double armorReductionRatio,
            double enchantReductionRatio,
            double totalReductionRatio,
            double effectiveHealth
    ) {
    }

    public record Delta(
            double flatDiff,
            double percentDiff
    ) {
    }

    /**
     * Calculates exact 1.21.1 melee damage and DPS metrics for a weapon against the given target type.
     * Vanilla crits multiply base damage by 1.5x before flat enchantment bonuses are added.
     */
    public static WeaponMetrics calculateWeaponMetrics(WeaponStats stats, TargetType target) {
        double safeBase = sanitize(stats.baseDamage(), 0.0);
        double sharpnessBonus = stats.sharpnessLevel() > 0
                ? 0.5 * stats.sharpnessLevel() + 0.5
                : 0.0;

        TargetType effectiveTarget = target != null ? target : TargetType.GENERAL;
        double targetBonus = switch (effectiveTarget) {
            case UNDEAD -> 2.5 * Math.max(0, stats.smiteLevel());
            case ARTHROPOD -> 2.5 * Math.max(0, stats.baneLevel());
            case AQUATIC -> 2.5 * Math.max(0, stats.impalingLevel());
            case GENERAL -> 0.0;
        };

        double enchantBonus = sharpnessBonus + targetBonus;
        double safeSpeed = sanitize(stats.attackSpeed(), 0.0);

        double hitDamage = safeBase + enchantBonus;
        double critDamage = safeBase * 1.5 + enchantBonus;
        double sustainedDps = hitDamage * safeSpeed;
        double critDps = critDamage * safeSpeed;

        return new WeaponMetrics(hitDamage, critDamage, sustainedDps, critDps);
    }

    /**
     * Calculates exact 1.21.1 ranged damage, draw/charge time, arrow count, and sustained DPS
     * for bows and crossbows.
     */
    public static RangedMetrics calculateRangedMetrics(RangedStats stats) {
        if (stats.isCrossbow()) {
            double baseHit = Math.ceil(3.15 * 2.0);
            double avgCritHit = baseHit + (Math.floor(baseHit / 2.0) + 1.0) / 2.0;
            int qc = Math.max(0, stats.quickChargeLevel());
            double drawSeconds = Math.max(0.25, 1.25 - 0.25 * qc);
            int arrowCount = stats.multishotLevel() > 0 ? 1 + 2 * stats.multishotLevel() : 1;
            double dps = avgCritHit / drawSeconds;
            return new RangedMetrics(baseHit, avgCritHit, drawSeconds, dps, arrowCount);
        }

        int power = Math.max(0, stats.powerLevel());
        double baseHit = Math.ceil(3.0 * (2.0 + 0.5 * power));
        double avgCritHit = baseHit + (Math.floor(baseHit / 2.0) + 1.0) / 2.0;
        double drawSeconds = 1.0;
        double dps = avgCritHit / drawSeconds;
        return new RangedMetrics(baseHit, avgCritHit, drawSeconds, dps, 1);
    }

    /**
     * Calculates exact 1.21.1 tool mining speed (with Efficiency) and effective durability
     * (with Unbreaking).
     */
    public static ToolMetrics calculateToolMetrics(ToolStats stats) {
        double baseSpeed = sanitize(stats.baseMiningSpeed(), 0.0);
        int eff = Math.max(0, stats.efficiencyLevel());
        double effectiveSpeed = baseSpeed + (eff > 0 ? (double) eff * eff + 1.0 : 0.0);

        int maxDur = Math.max(0, stats.maxDurability());
        int damage = Math.max(0, Math.min(maxDur, stats.currentDamage()));
        int remDur = Math.max(0, maxDur - damage);
        double mult = calculateEffectiveDurabilityMultiplier(stats.unbreakingLevel(), false);

        return new ToolMetrics(effectiveSpeed, maxDur * mult, remDur * mult);
    }

    /**
     * Returns the expected effective durability multiplier for Unbreaking in MC 1.21.1.
     */
    public static double calculateEffectiveDurabilityMultiplier(int unbreakingLevel, boolean isArmor) {
        int lvl = Math.max(0, unbreakingLevel);
        if (lvl == 0) {
            return 1.0;
        }
        if (isArmor) {
            double ignoreChance = (2.0 * lvl) / (5.0 * lvl + 5.0);
            return 1.0 / Math.max(0.01, 1.0 - ignoreChance);
        }
        return lvl + 1.0;
    }

    /**
     * Calculates exact 1.21.1 armor reduction, enchantment EPF reduction, combined reduction,
     * and Effective Health (EHP) for a reference incoming hit damage.
     */
    public static ArmorMetrics calculateArmorMetrics(ArmorStats stats, double incomingDamage, double maxHealth) {
        double armor = sanitize(stats.armor(), 0.0);
        double toughness = sanitize(stats.toughness(), 0.0);
        double safeDamage = sanitize(incomingDamage, 0.0);
        double safeMaxHealth = sanitize(maxHealth, 0.0);

        double effectiveDefense = Math.min(
                20.0,
                Math.max(armor / 5.0, armor - (4.0 * safeDamage) / (toughness + 8.0))
        );
        double armorReductionRatio = Math.max(0.0, effectiveDefense / 25.0);

        int epf = Math.min(20, Math.max(0, stats.protectionLevel()) + 2 * Math.max(0, stats.specializedProtLevel()));
        double enchantReductionRatio = epf * 0.04;

        double totalDamageMultiplier = (1.0 - armorReductionRatio) * (1.0 - enchantReductionRatio);
        double totalReductionRatio = 1.0 - totalDamageMultiplier;
        double effectiveHealth = safeMaxHealth / Math.max(0.0001, totalDamageMultiplier);

        return new ArmorMetrics(armorReductionRatio, enchantReductionRatio, totalReductionRatio, effectiveHealth);
    }

    /**
     * Computes both absolute and relative percentage differences between a candidate value and equipped baseline.
     */
    public static Delta calculateDelta(double candidate, double equipped) {
        if (!Double.isFinite(candidate) || !Double.isFinite(equipped)) {
            return new Delta(0.0, 0.0);
        }
        double flatDiff = candidate - equipped;
        double percentDiff = Math.abs(equipped) > 1e-6 ? (flatDiff / equipped) * 100.0 : 0.0;
        return new Delta(flatDiff, percentDiff);
    }

    private static double sanitize(double value, double min) {
        return Double.isFinite(value) ? Math.max(min, value) : min;
    }
}
