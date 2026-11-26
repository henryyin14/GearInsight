package com.henry.gearinsight.calc;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Extracts concrete gameplay-effect summaries for Minecraft 1.21.1 enchantments across weapons,
 * bows/crossbows, armor, mining tools, and utility equipment without meaningless raw level labels.
 */
public final class EnchantmentBonusExtractor {

    /**
     * Localized enchantment label paired with its calculated concrete bonus.
     *
     * @param label       Localized enchantment name with level (e.g. {@code Sharpness V}).
     * @param effect      Concrete gameplay bonus text (e.g. {@code +3.0 Dmg}).
     * @param labelColor  ARGB text color for {@code label}.
     * @param effectColor ARGB text color for {@code effect}.
     */
    public record EnchantBonus(Component label, Component effect, int labelColor, int effectColor) {
    }

    private static final int COLOR_GOLD = 0xFFFFD466;
    private static final int COLOR_AMBER = 0xFFFBBF24;
    private static final int COLOR_ORANGE = 0xFFFF9E44;
    private static final int COLOR_CYAN = 0xFF5CEEE6;
    private static final int COLOR_AQUA = 0xFF66E8F0;
    private static final int COLOR_EMERALD = 0xFF5CE688;
    private static final int COLOR_BLUE = 0xFF93C5FD;
    private static final int COLOR_VIOLET = 0xFFD896FF;
    private static final int COLOR_CURSE = 0xFFFF5C6C;

    private EnchantmentBonusExtractor() {
    }

    /**
     * Extracts concrete combat, harvesting (for axes), and durability bonuses for weapons.
     *
     * @param stack Weapon item stack.
     * @return Ordered list of {@link EnchantBonus} entries.
     */
    public static List<EnchantBonus> extractWeaponBonuses(ItemStack stack) {
        List<EnchantBonus> list = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return list;
        }

        addIfPresent(list, stack, Enchantments.SHARPNESS, "gearinsight.enchant.dmg",
                lvl -> formatDecimal(0.5 * lvl + 0.5), COLOR_GOLD, COLOR_GOLD);
        addIfPresent(list, stack, Enchantments.SMITE, "gearinsight.enchant.undead_dmg",
                lvl -> formatDecimal(2.5 * lvl), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.BANE_OF_ARTHROPODS, "gearinsight.enchant.arthropod_dmg",
                lvl -> formatDecimal(2.5 * lvl), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.IMPALING, "gearinsight.enchant.aquatic_dmg",
                lvl -> formatDecimal(2.5 * lvl), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.FIRE_ASPECT, "gearinsight.enchant.burn",
                lvl -> String.valueOf(Math.max(0, lvl * 4 - 1)), COLOR_ORANGE, COLOR_ORANGE);
        addIfPresent(list, stack, Enchantments.SWEEPING_EDGE, "gearinsight.enchant.sweep",
                lvl -> String.valueOf(Math.round((lvl / (lvl + 1.0)) * 100.0)), COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.KNOCKBACK, "gearinsight.enchant.knockback",
                String::valueOf, COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.LOOTING, "gearinsight.enchant.looting",
                String::valueOf, COLOR_EMERALD, COLOR_EMERALD);
        addIfPresent(list, stack, Enchantments.DENSITY, "gearinsight.enchant.density",
                lvl -> formatDecimal(0.5 * lvl), COLOR_AMBER, COLOR_AMBER);
        addIfPresent(list, stack, Enchantments.BREACH, "gearinsight.enchant.breach",
                lvl -> String.valueOf(Math.min(100, lvl * 15)), COLOR_VIOLET, COLOR_VIOLET);
        addIfPresent(list, stack, Enchantments.WIND_BURST, "gearinsight.enchant.wind_burst",
                EnchantmentBonusExtractor::formatWindBurst, COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.LOYALTY, "gearinsight.enchant.loyalty",
                String::valueOf, COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.RIPTIDE, "gearinsight.enchant.riptide",
                lvl -> formatTrimmed(1.5 + 0.75 * (lvl - 1), 2), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.CHANNELING, "gearinsight.enchant.channeling",
                lvl -> "", COLOR_GOLD, COLOR_GOLD);
        addMiningEnchantBonuses(list, stack);
        addDurabilityAndCurses(list, stack, false);

        return list;
    }

    /**
     * Extracts concrete ballistic and durability bonuses for bows and crossbows.
     *
     * @param stack Ranged weapon item stack.
     * @return Ordered list of {@link EnchantBonus} entries.
     */
    public static List<EnchantBonus> extractRangedBonuses(ItemStack stack) {
        List<EnchantBonus> list = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return list;
        }

        addIfPresent(list, stack, Enchantments.POWER, "gearinsight.enchant.power",
                lvl -> formatDecimal(1.5 * lvl), COLOR_GOLD, COLOR_GOLD);
        addIfPresent(list, stack, Enchantments.PUNCH, "gearinsight.enchant.knockback",
                String::valueOf, COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.FLAME, "gearinsight.enchant.burn",
                lvl -> "5", COLOR_ORANGE, COLOR_ORANGE);
        addIfPresent(list, stack, Enchantments.INFINITY, "gearinsight.enchant.infinity",
                lvl -> "", COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.QUICK_CHARGE, "gearinsight.enchant.quick_charge",
                lvl -> formatTrimmed(0.25 * lvl, 2), COLOR_EMERALD, COLOR_EMERALD);
        addIfPresent(list, stack, Enchantments.MULTISHOT, "gearinsight.enchant.multishot",
                lvl -> String.valueOf(1 + 2 * lvl), COLOR_AMBER, COLOR_AMBER);
        addIfPresent(list, stack, Enchantments.PIERCING, "gearinsight.enchant.piercing",
                lvl -> String.valueOf(lvl + 1), COLOR_VIOLET, COLOR_VIOLET);
        addDurabilityAndCurses(list, stack, false);

        return list;
    }

    /**
     * Extracts concrete defensive, mobility, and durability bonuses for armor pieces.
     *
     * @param stack Armor item stack.
     * @return Ordered list of {@link EnchantBonus} entries.
     */
    public static List<EnchantBonus> extractArmorBonuses(ItemStack stack) {
        List<EnchantBonus> list = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return list;
        }

        addIfPresent(list, stack, Enchantments.PROTECTION, "gearinsight.enchant.prot",
                lvl -> String.valueOf(Math.min(80, lvl * 4)), COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.FIRE_PROTECTION, "gearinsight.enchant.fire_prot",
                lvl -> String.valueOf(Math.min(80, lvl * 8)), COLOR_ORANGE, COLOR_ORANGE);
        addIfPresent(list, stack, Enchantments.BLAST_PROTECTION, "gearinsight.enchant.blast_prot",
                lvl -> String.valueOf(Math.min(80, lvl * 8)), COLOR_AMBER, COLOR_AMBER);
        addIfPresent(list, stack, Enchantments.PROJECTILE_PROTECTION, "gearinsight.enchant.proj_prot",
                lvl -> String.valueOf(Math.min(80, lvl * 8)), COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.FEATHER_FALLING, "gearinsight.enchant.feather",
                lvl -> String.valueOf(Math.min(80, lvl * 12)), COLOR_EMERALD, COLOR_EMERALD);
        addIfPresent(list, stack, Enchantments.THORNS, "gearinsight.enchant.thorns",
                lvl -> String.valueOf(Math.min(100, lvl * 15)), COLOR_VIOLET, COLOR_AMBER);
        addIfPresent(list, stack, Enchantments.RESPIRATION, "gearinsight.enchant.respiration",
                lvl -> String.valueOf(lvl * 15), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.AQUA_AFFINITY, "gearinsight.enchant.aqua_affinity",
                lvl -> String.valueOf(1 + 4 * lvl), COLOR_AQUA, COLOR_AQUA);
        addIfPresent(list, stack, Enchantments.DEPTH_STRIDER, "gearinsight.enchant.depth_strider",
                lvl -> String.valueOf(Math.min(100, Math.round(lvl * 100.0 / 3.0))), COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.FROST_WALKER, "gearinsight.enchant.frost_walker",
                lvl -> String.valueOf(2 + lvl), COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.SOUL_SPEED, "gearinsight.enchant.soul_speed",
                lvl -> formatDecimal((0.0405 + 0.0105 * (lvl - 1)) / 0.10 * 100.0), COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.SWIFT_SNEAK, "gearinsight.enchant.swift_sneak",
                lvl -> String.valueOf(Math.min(100, 30 + lvl * 15)), COLOR_EMERALD, COLOR_EMERALD);
        addDurabilityAndCurses(list, stack, true);

        return list;
    }

    /**
     * Extracts concrete harvesting, combat (e.g. Knockback/Fire on shovels if custom), and durability
     * bonuses for mining tools.
     *
     * @param stack Tool item stack.
     * @return Ordered list of {@link EnchantBonus} entries.
     */
    public static List<EnchantBonus> extractToolBonuses(ItemStack stack) {
        List<EnchantBonus> list = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return list;
        }

        addMiningEnchantBonuses(list, stack);
        addIfPresent(list, stack, Enchantments.SHARPNESS, "gearinsight.enchant.dmg",
                lvl -> formatDecimal(0.5 * lvl + 0.5), COLOR_GOLD, COLOR_GOLD);
        addDurabilityAndCurses(list, stack, false);

        return list;
    }

    /**
     * Extracts concrete utility bonuses for elytra, shields, and fishing rods.
     *
     * @param stack Utility gear item stack.
     * @return Ordered list of {@link EnchantBonus} entries.
     */
    public static List<EnchantBonus> extractUtilityBonuses(ItemStack stack) {
        List<EnchantBonus> list = new ArrayList<>();
        if (stack == null || stack.isEmpty()) {
            return list;
        }

        addIfPresent(list, stack, Enchantments.LURE, "gearinsight.enchant.lure",
                lvl -> String.valueOf(lvl * 5), COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.LUCK_OF_THE_SEA, "gearinsight.enchant.luck_sea",
                String::valueOf, COLOR_EMERALD, COLOR_EMERALD);
        addDurabilityAndCurses(list, stack, false);

        return list;
    }

    private static void addMiningEnchantBonuses(List<EnchantBonus> list, ItemStack stack) {
        addIfPresent(list, stack, Enchantments.EFFICIENCY, "gearinsight.enchant.efficiency",
                lvl -> String.valueOf(lvl * lvl + 1), COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.FORTUNE, "gearinsight.enchant.fortune",
                lvl -> String.format(Locale.ROOT, "%.2f", (2.0 / (lvl + 2.0)) + (lvl / (lvl + 2.0)) * ((lvl + 3.0) / 2.0)),
                COLOR_EMERALD, COLOR_EMERALD);
        addIfPresent(list, stack, Enchantments.SILK_TOUCH, "gearinsight.enchant.silk_touch",
                lvl -> "", COLOR_AQUA, COLOR_AQUA);
    }

    private static void addDurabilityAndCurses(List<EnchantBonus> list, ItemStack stack, boolean isArmor) {
        addIfPresent(list, stack, Enchantments.UNBREAKING, "gearinsight.enchant.unbreaking",
                lvl -> formatTrimmed(CombatMath.calculateEffectiveDurabilityMultiplier(lvl, isArmor), 2),
                COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.MENDING, "gearinsight.enchant.mending",
                lvl -> "2", COLOR_EMERALD, COLOR_EMERALD);
        addIfPresent(list, stack, Enchantments.BINDING_CURSE, "gearinsight.enchant.binding",
                lvl -> "", COLOR_CURSE, COLOR_CURSE);
        addIfPresent(list, stack, Enchantments.VANISHING_CURSE, "gearinsight.enchant.vanishing",
                lvl -> "", COLOR_CURSE, COLOR_CURSE);
    }

    private static String formatWindBurst(int lvl) {
        return switch (lvl) {
            case 1 -> "1.2";
            case 2 -> "1.75";
            case 3 -> "2.2";
            default -> formatTrimmed(1.5 + 0.35 * (lvl - 1), 2);
        };
    }

    @FunctionalInterface
    private interface EffectFormatter {
        String format(int level);
    }

    private static void addIfPresent(
            List<EnchantBonus> out,
            ItemStack stack,
            ResourceKey<Enchantment> key,
            String effectKey,
            EffectFormatter formatter,
            int labelColor,
            int effectColor
    ) {
        ItemEnchantments enchantments = stack.getEnchantments();
        if (enchantments == null || enchantments.isEmpty()) {
            return;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(key) && entry.getIntValue() > 0) {
                int level = entry.getIntValue();
                Component label = Component.literal(Enchantment.getFullname(entry.getKey(), level).getString());
                String arg = formatter.format(level);
                Component effect = arg.isEmpty()
                        ? Component.translatable(effectKey)
                        : Component.translatable(effectKey, arg);
                out.add(new EnchantBonus(label, effect, labelColor, effectColor));
                return;
            }
        }
    }

    private static String formatDecimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String formatTrimmed(double value, int maxDecimals) {
        String formatted = String.format(Locale.ROOT, "%." + maxDecimals + "f", value);
        if (formatted.indexOf('.') >= 0) {
            formatted = formatted.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return formatted;
    }
}
