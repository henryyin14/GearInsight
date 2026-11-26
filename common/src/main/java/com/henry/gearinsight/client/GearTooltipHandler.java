package com.henry.gearinsight.client;

import com.henry.gearinsight.calc.CombatMath;
import com.henry.gearinsight.calc.GearComparison;
import com.henry.gearinsight.calc.GearExtractor;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * Phase 1 tooltip insight renderer shared by Fabric and NeoForge clients.
 * Formats real weapon DPS, Effective Health (EHP), and equipped comparison deltas
 * computed by {@link GearComparison}.
 */
public final class GearTooltipHandler {

    private static final double EPSILON = 0.05;

    private GearTooltipHandler() {
    }

    /**
     * Appends GearInsight combat or defense comparison lines to an item's tooltip when applicable.
     *
     * @param stack  Hovered item stack.
     * @param player Local player context; may be {@code null} during search-tree initialization.
     * @param lines  Mutable tooltip lines list.
     */
    public static void appendTooltip(ItemStack stack, Player player, List<Component> lines) {
        if (stack == null || stack.isEmpty() || player == null || lines == null) {
            return;
        }

        switch (GearExtractor.classify(stack, player)) {
            case WEAPON -> appendWeaponLines(GearComparison.compareWeapon(stack, player), lines);
            case ARMOR -> {
                GearComparison.ArmorComparison comparison = GearComparison.compareArmor(stack, player);
                if (comparison != null) {
                    appendArmorLines(comparison, lines);
                }
            }
            case NONE -> {
                // Non-combat items receive no GearInsight lines.
            }
        }
    }

    private static void appendWeaponLines(GearComparison.WeaponComparison comparison, List<Component> lines) {
        if (!lines.isEmpty()) {
            lines.add(Component.empty());
        }

        MutableComponent header = Component.literal("◆ ")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.translatable("gearinsight.card.title.weapon").withStyle(ChatFormatting.GOLD));
        if (comparison.isEquipped()) {
            header.append(Component.literal(" [")
                    .withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("gearinsight.card.equipped").withStyle(ChatFormatting.GREEN))
                    .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));
        }
        lines.add(header);

        CombatMath.WeaponMetrics general = comparison.generalMetrics();
        MutableComponent dpsLine = Component.literal("  ")
                .append(Component.translatable("gearinsight.metric.dps").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(fmt(general.sustainedDps())).withStyle(ChatFormatting.WHITE));
        if (comparison.dpsDelta() != null) {
            dpsLine.append(formatDelta(comparison.dpsDelta(), false, true));
        }
        lines.add(dpsLine);

        MutableComponent hitLine = Component.literal("  ")
                .append(Component.translatable("gearinsight.metric.hit_crit").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(fmt(general.hitDamage()) + " / " + fmt(general.critDamage()))
                        .withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" (").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.translatable("gearinsight.metric.crit_dps").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(" " + fmt(general.critDps()) + ")").withStyle(ChatFormatting.DARK_GRAY));
        lines.add(hitLine);

        if (comparison.undeadMetrics() != null) {
            lines.add(formatBonusTargetLine("gearinsight.metric.vs_undead", comparison.undeadMetrics()));
        }
        if (comparison.arthropodMetrics() != null) {
            lines.add(formatBonusTargetLine("gearinsight.metric.vs_arthropod", comparison.arthropodMetrics()));
        }
        if (comparison.candidateStats().fireAspectLevel() > 0) {
            lines.add(Component.literal("  + ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.translatable("gearinsight.metric.fire_aspect").withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(" Lv." + comparison.candidateStats().fireAspectLevel())
                            .withStyle(ChatFormatting.GOLD)));
        }
    }

    private static MutableComponent formatBonusTargetLine(String key, CombatMath.WeaponMetrics metrics) {
        return Component.literal("  ")
                .append(Component.translatable(key).withStyle(ChatFormatting.AQUA))
                .append(Component.literal(": " + fmt(metrics.sustainedDps()) + " DPS (" + fmt(metrics.hitDamage()) + ")")
                        .withStyle(ChatFormatting.AQUA));
    }

    private static void appendArmorLines(GearComparison.ArmorComparison comparison, List<Component> lines) {
        if (!lines.isEmpty()) {
            lines.add(Component.empty());
        }

        MutableComponent header = Component.literal("◆ ")
                .withStyle(ChatFormatting.AQUA)
                .append(Component.translatable("gearinsight.card.title.armor").withStyle(ChatFormatting.AQUA));
        if (comparison.isEquipped()) {
            header.append(Component.literal(" [").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("gearinsight.card.equipped").withStyle(ChatFormatting.GREEN))
                    .append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));
        }
        lines.add(header);

        CombatMath.ArmorMetrics metrics = comparison.candidateSetMetrics();
        double reductionPercent = metrics.totalReductionRatio() * 100.0;
        MutableComponent reductionLine = Component.literal("  ")
                .append(Component.translatable("gearinsight.metric.reduction").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(fmt(reductionPercent) + "%").withStyle(ChatFormatting.WHITE));
        if (comparison.reductionPercentPointDelta() != null) {
            reductionLine.append(formatDelta(comparison.reductionPercentPointDelta(), true, false));
        }
        lines.add(reductionLine);

        MutableComponent ehpLine = Component.literal("  ")
                .append(Component.translatable("gearinsight.metric.ehp").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(fmt(metrics.effectiveHealth())).withStyle(ChatFormatting.WHITE));
        if (comparison.ehpDelta() != null) {
            ehpLine.append(formatDelta(comparison.ehpDelta(), false, true));
        }
        lines.add(ehpLine);

        if (comparison.pieceSpecializedProtLevel() > 0) {
            lines.add(Component.literal("  ")
                    .append(Component.translatable(
                            "gearinsight.metric.specialized_prot",
                            comparison.pieceSpecializedProtLevel()
                    ).withStyle(ChatFormatting.DARK_GRAY)));
        }
    }

    private static MutableComponent formatDelta(CombatMath.Delta delta, boolean percentPointUnit, boolean includePercent) {
        double diff = delta.flatDiff();
        if (Math.abs(diff) < EPSILON) {
            return Component.literal(" (=)").withStyle(ChatFormatting.DARK_GRAY);
        }

        boolean positive = diff > 0.0;
        ChatFormatting color = positive ? ChatFormatting.GREEN : ChatFormatting.RED;
        String arrow = positive ? " ▲ " : " ▼ ";
        String sign = positive ? "+" : "";
        String unit = percentPointUnit ? "%" : "";

        StringBuilder sb = new StringBuilder(arrow)
                .append(sign)
                .append(fmt(diff))
                .append(unit);
        if (includePercent) {
            sb.append(" (")
                    .append(sign)
                    .append(fmt(delta.percentDiff()))
                    .append("%)");
        }
        return Component.literal(sb.toString()).withStyle(color);
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
