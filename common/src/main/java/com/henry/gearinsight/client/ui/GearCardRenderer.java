package com.henry.gearinsight.client.ui;

import com.henry.gearinsight.Constants;
import com.henry.gearinsight.calc.CombatMath;
import com.henry.gearinsight.calc.GearComparison;
import com.henry.gearinsight.calc.GearExtractor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Renders GearInsight's custom vibrant RPG pixel-art comparison side card next to vanilla tooltips.
 */
public final class GearCardRenderer {

    private static final ResourceLocation CARD_WEAPON_TEX =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/card_weapon.png");
    private static final ResourceLocation CARD_ARMOR_TEX =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/card_armor.png");
    private static final ResourceLocation ICONS_TEX =
            ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/icons.png");

    private static final int TEX_SIZE = 24;
    private static final int SLICE_BORDER = 6;
    private static final int ICONS_TEX_W = 48;
    private static final int ICONS_TEX_H = 16;

    private static final int PADDING = 7;
    private static final int MIN_CARD_WIDTH = 122;
    private static final int ROW_HEIGHT = 11;
    private static final int BAR_HEIGHT = 6;
    private static final int BAR_SEGMENTS = 10;
    private static final float Z_SHADOW = 399.0F;
    private static final double EPSILON = 0.05;
    private static final AtomicBoolean RENDER_ERROR_LOGGED = new AtomicBoolean(false);

    private static final int COLOR_SHADOW = 0x66000000;
    private static final int COLOR_WEAPON_TITLE = 0xFFFFD466;
    private static final int COLOR_WEAPON_DIVIDER_L = 0xCCF5C542;
    private static final int COLOR_WEAPON_DIVIDER_R = 0x227A4E10;
    private static final int COLOR_ARMOR_TITLE = 0xFF5CEEE6;
    private static final int COLOR_ARMOR_DIVIDER_L = 0xCC46E5D8;
    private static final int COLOR_ARMOR_DIVIDER_R = 0x22125C64;

    private static final int COLOR_TEXT_MAIN = 0xFFF2F5FA;
    private static final int COLOR_TEXT_LABEL = 0xFFB0BAC9;
    private static final int COLOR_TEXT_MUTED = 0xFF7B8798;
    private static final int COLOR_TEXT_AQUA = 0xFF66E8F0;
    private static final int COLOR_TEXT_FIRE = 0xFFFF9E44;
    private static final int COLOR_TEXT_EQUIPPED = 0xFF5CE688;
    private static final int COLOR_DELTA_POS = 0xFF4CE88A;
    private static final int COLOR_DELTA_NEG = 0xFFFF5C6C;
    private static final int COLOR_DELTA_EQ = 0xFF8B95A5;

    private static final int COLOR_BAR_WELL = 0xFF0A0D14;
    private static final int COLOR_BAR_BORDER = 0xFF283244;
    private static final int COLOR_BAR_EMPTY = 0xFF1A2230;
    private static final int COLOR_BAR_WEAPON_BASE = 0xFFF0B429;
    private static final int COLOR_BAR_ARMOR_RED = 0xFF35D6E8;
    private static final int COLOR_BAR_ARMOR_EHP = 0xFF34D399;
    private static final int COLOR_BAR_GAIN = 0xFF42EB83;
    private static final int COLOR_BAR_LOSS = 0xFFF25565;

    private record CardRow(Component left, Component right, int leftColor, int rightColor) {
    }

    private GearCardRenderer() {
    }

    /**
     * Renders the GearInsight comparison side card beside a hovered item tooltip when applicable.
     *
     * @param guiGraphics Active {@link GuiGraphics} instance.
     * @param font        Active GUI {@link Font}.
     * @param stack       Hovered item stack.
     * @param player      Local player context.
     * @param tooltipX    Vanilla tooltip inner text X coordinate.
     * @param tooltipY    Vanilla tooltip inner text Y coordinate.
     * @param tooltipW    Vanilla tooltip inner text width.
     * @param tooltipH    Vanilla tooltip inner text height.
     */
    public static void renderSideCard(
            GuiGraphics guiGraphics,
            Font font,
            ItemStack stack,
            Player player,
            int tooltipX,
            int tooltipY,
            int tooltipW,
            int tooltipH
    ) {
        if (guiGraphics == null || font == null || stack == null || stack.isEmpty() || player == null) {
            return;
        }

        try {
            GearExtractor.GearKind kind = GearExtractor.classify(stack, player);
            if (kind == GearExtractor.GearKind.WEAPON) {
                renderWeaponCard(guiGraphics, font, GearComparison.compareWeapon(stack, player),
                        tooltipX, tooltipY, tooltipW, tooltipH);
            } else if (kind == GearExtractor.GearKind.ARMOR) {
                GearComparison.ArmorComparison comparison = GearComparison.compareArmor(stack, player);
                if (comparison != null) {
                    renderArmorCard(guiGraphics, font, comparison, tooltipX, tooltipY, tooltipW, tooltipH);
                }
            }
        } catch (Throwable t) {
            logRenderFailureOnce(t);
        }
    }

    /**
     * Logs a rendering error once per session without crashing the client.
     *
     * @param error Throwable caught during tooltip card rendering.
     */
    public static void logRenderFailureOnce(Throwable error) {
        if (RENDER_ERROR_LOGGED.compareAndSet(false, true)) {
            Constants.LOG.error("Failed to render GearInsight side card; skipping card to keep client stable.", error);
        }
    }

    private static void renderWeaponCard(
            GuiGraphics g,
            Font font,
            GearComparison.WeaponComparison cmp,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.WeaponMetrics gen = cmp.generalMetrics();
        Component title = Component.translatable("gearinsight.card.title.weapon");
        Component badge = cmp.isEquipped()
                ? Component.literal("[").append(Component.translatable("gearinsight.card.equipped")).append("]")
                : Component.empty();

        Component dpsLabel = Component.translatable("gearinsight.metric.dps_short");
        Component dpsVal = Component.literal(fmt(gen.sustainedDps()))
                .append(deltaComp(cmp.dpsDelta(), false, true));

        List<CardRow> extraRows = new ArrayList<>();
        extraRows.add(new CardRow(
                Component.translatable("gearinsight.metric.hit_crit"),
                Component.literal(fmt(gen.hitDamage()) + " / " + fmt(gen.critDamage())),
                COLOR_TEXT_LABEL,
                COLOR_TEXT_MAIN
        ));
        extraRows.add(new CardRow(
                Component.translatable("gearinsight.metric.crit_dps"),
                Component.literal(fmt(gen.critDps())),
                COLOR_TEXT_LABEL,
                COLOR_TEXT_MAIN
        ));
        if (cmp.undeadMetrics() != null) {
            extraRows.add(new CardRow(
                    Component.translatable("gearinsight.metric.vs_undead"),
                    Component.literal(fmt(cmp.undeadMetrics().sustainedDps()) + " DPS"),
                    COLOR_TEXT_AQUA,
                    COLOR_TEXT_AQUA
            ));
        }
        if (cmp.arthropodMetrics() != null) {
            extraRows.add(new CardRow(
                    Component.translatable("gearinsight.metric.vs_arthropod"),
                    Component.literal(fmt(cmp.arthropodMetrics().sustainedDps()) + " DPS"),
                    COLOR_TEXT_AQUA,
                    COLOR_TEXT_AQUA
            ));
        }
        if (cmp.candidateStats().fireAspectLevel() > 0) {
            extraRows.add(new CardRow(
                    Component.literal("+ ").append(Component.translatable("gearinsight.metric.fire_aspect")),
                    Component.literal("Lv." + cmp.candidateStats().fireAspectLevel()),
                    COLOR_TEXT_FIRE,
                    COLOR_TEXT_FIRE
            ));
        }

        Component footer = cmp.dpsDelta() != null ? Component.translatable("gearinsight.card.vs_mainhand") : null;

        int maxW = 12 + font.width(title) + (cmp.isEquipped() ? 4 + font.width(badge) : 0);
        maxW = Math.max(maxW, font.width(dpsLabel) + 8 + font.width(dpsVal));
        for (CardRow r : extraRows) {
            maxW = Math.max(maxW, font.width(r.left()) + 8 + font.width(r.right()));
        }
        if (footer != null) {
            maxW = Math.max(maxW, font.width(footer));
        }

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int cardH = PADDING + 12 + 4 + ROW_HEIGHT + (BAR_HEIGHT + 4) + extraRows.size() * ROW_HEIGHT
                + (footer != null ? ROW_HEIGHT - 1 : 0) + PADDING - 2;

        CardLayout.CardPos pos = CardLayout.computePosition(ttX, ttY, ttW, ttH, cardW, cardH, g.guiWidth(), g.guiHeight());
        int x = pos.x();
        int y = pos.y();
        int innerW = cardW - PADDING * 2;

        beginCardPass(g);
        try {
            drawCardBackground(g, CARD_WEAPON_TEX, x, y, cardW, cardH);

            int cy = y + PADDING;
            drawIcon(g, 0, x + PADDING, cy - 1);
            g.drawString(font, title, x + PADDING + 12, cy, COLOR_WEAPON_TITLE, true);
            if (cmp.isEquipped()) {
                g.drawString(font, badge, x + cardW - PADDING - font.width(badge), cy, COLOR_TEXT_EQUIPPED, true);
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_WEAPON_DIVIDER_L, COLOR_WEAPON_DIVIDER_R);
            cy += 4;

            drawSplitRow(g, font, dpsLabel, dpsVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;

            double eqDps = cmp.equippedMetrics() != null ? cmp.equippedMetrics().sustainedDps() : -1.0;
            double dpsScale = Math.max(20.0, Math.max(gen.sustainedDps(), Math.max(0.0, eqDps)) * 1.15);
            drawSegmentedBar(
                    g,
                    x + PADDING,
                    cy,
                    innerW,
                    CardLayout.computeBarSegments(gen.sustainedDps(), eqDps, dpsScale, BAR_SEGMENTS),
                    COLOR_BAR_WEAPON_BASE
            );
            cy += BAR_HEIGHT + 4;

            for (CardRow r : extraRows) {
                drawSplitRow(g, font, r.left(), r.right(), x + PADDING, cy, innerW, r.leftColor(), r.rightColor());
                cy += ROW_HEIGHT;
            }
            if (footer != null) {
                g.drawString(font, footer, x + PADDING, cy, COLOR_TEXT_MUTED, false);
            }
        } finally {
            endCardPass(g);
        }
    }

    private static void renderArmorCard(
            GuiGraphics g,
            Font font,
            GearComparison.ArmorComparison cmp,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.ArmorMetrics m = cmp.candidateSetMetrics();
        Component title = Component.translatable("gearinsight.card.title.armor");
        Component badge = cmp.isEquipped()
                ? Component.literal("[").append(Component.translatable("gearinsight.card.equipped")).append("]")
                : Component.empty();

        double candRedPct = m.totalReductionRatio() * 100.0;
        double eqRedPct = cmp.equippedSetMetrics() != null ? cmp.equippedSetMetrics().totalReductionRatio() * 100.0 : -1.0;

        Component redLabel = Component.translatable("gearinsight.metric.reduction_short");
        Component redVal = Component.literal(fmt(candRedPct) + "%")
                .append(deltaComp(cmp.reductionPercentPointDelta(), true, false));

        Component ehpLabel = Component.translatable("gearinsight.metric.ehp_short");
        Component ehpVal = Component.literal(fmt(m.effectiveHealth()))
                .append(deltaComp(cmp.ehpDelta(), false, true));

        Component specNote = cmp.pieceSpecializedProtLevel() > 0
                ? Component.translatable("gearinsight.metric.specialized_prot", cmp.pieceSpecializedProtLevel())
                : null;
        Component footer = cmp.ehpDelta() != null ? Component.translatable("gearinsight.card.set_swap") : null;

        int maxW = 22 + font.width(title) + (cmp.isEquipped() ? 4 + font.width(badge) : 0);
        maxW = Math.max(maxW, font.width(redLabel) + 8 + font.width(redVal));
        maxW = Math.max(maxW, font.width(ehpLabel) + 8 + font.width(ehpVal));
        if (specNote != null) {
            maxW = Math.max(maxW, font.width(specNote));
        }
        if (footer != null) {
            maxW = Math.max(maxW, font.width(footer));
        }

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int cardH = PADDING + 12 + 4
                + (ROW_HEIGHT - 1 + BAR_HEIGHT + 4) * 2
                + (specNote != null ? ROW_HEIGHT : 0)
                + (footer != null ? ROW_HEIGHT - 1 : 0)
                + PADDING - 2;

        CardLayout.CardPos pos = CardLayout.computePosition(ttX, ttY, ttW, ttH, cardW, cardH, g.guiWidth(), g.guiHeight());
        int x = pos.x();
        int y = pos.y();
        int innerW = cardW - PADDING * 2;

        beginCardPass(g);
        try {
            drawCardBackground(g, CARD_ARMOR_TEX, x, y, cardW, cardH);

            int cy = y + PADDING;
            drawIcon(g, 32, x + PADDING, cy - 1);
            drawIcon(g, 16, x + PADDING + 10, cy - 1);
            g.drawString(font, title, x + PADDING + 22, cy, COLOR_ARMOR_TITLE, true);
            if (cmp.isEquipped()) {
                g.drawString(font, badge, x + cardW - PADDING - font.width(badge), cy, COLOR_TEXT_EQUIPPED, true);
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_ARMOR_DIVIDER_L, COLOR_ARMOR_DIVIDER_R);
            cy += 4;

            drawSplitRow(g, font, redLabel, redVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            drawSegmentedBar(
                    g,
                    x + PADDING,
                    cy,
                    innerW,
                    CardLayout.computeBarSegments(candRedPct, eqRedPct, 100.0, BAR_SEGMENTS),
                    COLOR_BAR_ARMOR_RED
            );
            cy += BAR_HEIGHT + 4;

            drawSplitRow(g, font, ehpLabel, ehpVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            double eqEhp = cmp.equippedSetMetrics() != null ? cmp.equippedSetMetrics().effectiveHealth() : -1.0;
            double ehpScale = Math.max(100.0, Math.max(m.effectiveHealth(), Math.max(0.0, eqEhp)) * 1.15);
            drawSegmentedBar(
                    g,
                    x + PADDING,
                    cy,
                    innerW,
                    CardLayout.computeBarSegments(m.effectiveHealth(), eqEhp, ehpScale, BAR_SEGMENTS),
                    COLOR_BAR_ARMOR_EHP
            );
            cy += BAR_HEIGHT + 4;

            if (specNote != null) {
                g.drawString(font, specNote, x + PADDING, cy, COLOR_TEXT_MUTED, false);
                cy += ROW_HEIGHT;
            }
            if (footer != null) {
                g.drawString(font, footer, x + PADDING, cy, COLOR_TEXT_MUTED, false);
            }
        } finally {
            endCardPass(g);
        }
    }

    private static void beginCardPass(GuiGraphics g) {
        g.flush();
        g.pose().pushPose();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void endCardPass(GuiGraphics g) {
        g.flush();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        g.pose().popPose();
    }

    private static void drawCardBackground(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h) {
        g.pose().translate(0.0F, 0.0F, Z_SHADOW);
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, COLOR_SHADOW);
        g.flush();

        g.pose().translate(0.0F, 0.0F, 1.0F);
        drawNineSlice(g, tex, x, y, w, h, SLICE_BORDER, TEX_SIZE);

        g.pose().translate(0.0F, 0.0F, 1.0F);
    }

    private static void drawNineSlice(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, int b, int texSize) {
        int midW = Math.max(0, w - b * 2);
        int midH = Math.max(0, h - b * 2);
        int srcMid = texSize - b * 2;
        int rightU = texSize - b;
        int bottomV = texSize - b;

        // Corners
        g.blit(tex, x, y, b, b, 0, 0, b, b, texSize, texSize);
        g.blit(tex, x + w - b, y, b, b, rightU, 0, b, b, texSize, texSize);
        g.blit(tex, x, y + h - b, b, b, 0, bottomV, b, b, texSize, texSize);
        g.blit(tex, x + w - b, y + h - b, b, b, rightU, bottomV, b, b, texSize, texSize);

        // Edges & center
        if (midW > 0) {
            g.blit(tex, x + b, y, midW, b, b, 0, srcMid, b, texSize, texSize);
            g.blit(tex, x + b, y + h - b, midW, b, b, bottomV, srcMid, b, texSize, texSize);
        }
        if (midH > 0) {
            g.blit(tex, x, y + b, b, midH, 0, b, b, srcMid, texSize, texSize);
            g.blit(tex, x + w - b, y + b, b, midH, rightU, b, b, srcMid, texSize, texSize);
        }
        if (midW > 0 && midH > 0) {
            g.blit(tex, x + b, y + b, midW, midH, b, b, srcMid, srcMid, texSize, texSize);
        }
    }

    private static void drawIcon(GuiGraphics g, int uOffset, int x, int y) {
        g.blit(ICONS_TEX, x, y, 10, 10, uOffset, 0, 16, 16, ICONS_TEX_W, ICONS_TEX_H);
    }

    private static void drawSplitRow(
            GuiGraphics g,
            Font font,
            Component left,
            Component right,
            int x,
            int y,
            int width,
            int leftColor,
            int rightColor
    ) {
        g.drawString(font, left, x, y, leftColor, true);
        int rightW = font.width(right);
        g.drawString(font, right, x + width - rightW, y, rightColor, true);
    }

    private static void drawSegmentedBar(GuiGraphics g, int x, int y, int width, CardLayout.BarSegments segs, int baseColor) {
        g.fill(x, y, x + width, y + BAR_HEIGHT, COLOR_BAR_BORDER);
        g.fill(x + 1, y + 1, x + width - 1, y + BAR_HEIGHT - 1, COLOR_BAR_WELL);

        int n = segs.totalSegments();
        if (n <= 0) {
            return;
        }
        int innerLeft = x + 2;
        int innerW = Math.max(n, width - 4);
        int gap = 1;
        int totalGaps = (n - 1) * gap;
        int segW = Math.max(1, (innerW - totalGaps) / n);
        int extra = Math.max(0, innerW - totalGaps - segW * n);

        int sx = innerLeft;
        for (int i = 0; i < n; i++) {
            int w = segW + (i < extra ? 1 : 0);
            int color;
            if (i < segs.baseFilled()) {
                color = baseColor;
            } else if (i < segs.baseFilled() + segs.gainSegments()) {
                color = COLOR_BAR_GAIN;
            } else if (i < segs.baseFilled() + segs.lossSegments()) {
                color = COLOR_BAR_LOSS;
            } else {
                color = COLOR_BAR_EMPTY;
            }

            g.fill(sx, y + 2, sx + w, y + BAR_HEIGHT - 2, color);
            if (color != COLOR_BAR_EMPTY) {
                g.fill(sx, y + 2, sx + w, y + 3, brighten(color));
            }
            sx += w + gap;
        }
    }

    private static int brighten(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >>> 16) & 0xFF) + 42);
        int g = Math.min(255, ((argb >>> 8) & 0xFF) + 42);
        int b = Math.min(255, (argb & 0xFF) + 42);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static Component deltaComp(CombatMath.Delta delta, boolean percentPointUnit, boolean includePercent) {
        if (delta == null) {
            return Component.empty();
        }
        double diff = delta.flatDiff();
        if (Math.abs(diff) < EPSILON) {
            return Component.literal(" (=)").withStyle(s -> s.withColor(COLOR_DELTA_EQ));
        }

        boolean positive = diff > 0.0;
        int color = positive ? COLOR_DELTA_POS : COLOR_DELTA_NEG;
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
        return Component.literal(sb.toString()).withStyle(s -> s.withColor(color));
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
