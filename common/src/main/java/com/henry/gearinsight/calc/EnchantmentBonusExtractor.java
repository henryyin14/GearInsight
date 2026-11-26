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
 * Extracts concrete gameplay-effect summaries for Minecraft 1.21.1 weapon and armor enchantments
 * displayed in GearInsight's Shift-expanded detail panel.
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

    private EnchantmentBonusExtractor() {
    }

    /**
     * Extracts concrete combat/utility bonuses for supported weapon enchantments on {@code stack}.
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
                String::valueOf, COLOR_BLUE, COLOR_BLUE);

        return list;
    }

    /**
     * Extracts concrete defensive/mobility bonuses for supported armor enchantments on {@code stack}.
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
        addIfPresent(list, stack, Enchantments.DEPTH_STRIDER, "gearinsight.enchant.depth_strider",
                String::valueOf, COLOR_CYAN, COLOR_CYAN);
        addIfPresent(list, stack, Enchantments.SOUL_SPEED, "gearinsight.enchant.soul_speed",
                String::valueOf, COLOR_BLUE, COLOR_BLUE);
        addIfPresent(list, stack, Enchantments.SWIFT_SNEAK, "gearinsight.enchant.swift_sneak",
                lvl -> String.valueOf(Math.min(100, 30 + lvl * 15)), COLOR_EMERALD, COLOR_EMERALD);

        return list;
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
                Component effect = Component.translatable(effectKey, formatter.format(level));
                out.add(new EnchantBonus(label, effect, labelColor, effectColor));
                return;
            }
        }
    }

    private static String formatDecimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
