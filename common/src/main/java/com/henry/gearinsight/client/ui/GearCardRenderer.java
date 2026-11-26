package com.henry.gearinsight.client.ui;

import com.henry.gearinsight.Constants;
import com.henry.gearinsight.calc.CombatMath;
import com.henry.gearinsight.calc.EnchantmentBonusExtractor;
import com.henry.gearinsight.calc.GearComparison;
import com.henry.gearinsight.calc.GearExtractor;
import com.henry.gearinsight.client.GearInsightState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Renders GearInsight's vibrant RPG pixel-art comparison side card next to vanilla tooltips,
 * supporting melee weapons, bows/crossbows, armor, mining tools, and utility equipment
 * with chunky 10-cell partial-fill true-ratio bars and Shift-expandable enchantment details.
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
    private static final int MIN_CARD_WIDTH = 132;
    private static final int ROW_HEIGHT = 11;
    private static final int BAR_HEIGHT = 7;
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
    private static final int COLOR_GRID_LINE = 0x448A99B0;

    private static final int COLOR_TEXT_MAIN = 0xFFF2F5FA;
    private static final int COLOR_TEXT_LABEL = 0xFFB0BAC9;
    private static final int COLOR_TEXT_MUTED = 0xFF7B8798;
    private static final int COLOR_TEXT_EQUIPPED = 0xFF5CE688;
    private static final int COLOR_TEXT_TARGET = 0xFF5CEEE6;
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
        if (guiGraphics == null || font == null || stack == null || stack.isEmpty() || player == null
                || !GearInsightState.isCardEnabled()) {
            return;
        }

        try {
            boolean showDetails = Screen.hasShiftDown();
            switch (GearExtractor.classify(stack, player)) {
                case WEAPON -> renderWeaponCard(
                        guiGraphics, font, stack,
                        GearComparison.compareWeapon(stack, player, GearInsightState.getActiveTarget()),
                        showDetails, tooltipX, tooltipY, tooltipW, tooltipH
                );
                case RANGED -> renderRangedCard(
                        guiGraphics, font, stack,
                        GearComparison.compareRanged(stack, player),
                        showDetails, tooltipX, tooltipY, tooltipW, tooltipH
                );
                case ARMOR -> {
                    GearComparison.ArmorComparison comparison = GearComparison.compareArmor(stack, player);
                    if (comparison != null) {
                        renderArmorCard(guiGraphics, font, stack, comparison, showDetails, tooltipX, tooltipY, tooltipW, tooltipH);
                    }
                }
                case TOOL -> renderToolCard(
                        guiGraphics, font, stack,
                        GearComparison.compareTool(stack, player),
                        showDetails, tooltipX, tooltipY, tooltipW, tooltipH
                );
                case UTILITY -> renderUtilityCard(
                        guiGraphics, font, stack, player, showDetails, tooltipX, tooltipY, tooltipW, tooltipH
                );
                case NONE -> {
                    // Non-equipment items display no side card.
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
            ItemStack stack,
            GearComparison.WeaponComparison cmp,
            boolean showDetails,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.WeaponMetrics active = cmp.activeMetrics();
        Component title = Component.translatable("gearinsight.card.title.weapon");
        Component headerTag;
        int headerTagColor;
        if (cmp.activeTarget() != CombatMath.TargetType.GENERAL) {
            headerTag = targetBadge(cmp.activeTarget());
            headerTagColor = COLOR_TEXT_TARGET;
        } else if (cmp.isEquipped()) {
            headerTag = equippedBadge();
            headerTagColor = COLOR_TEXT_EQUIPPED;
        } else if (cmp.dpsDelta() != null) {
            headerTag = Component.translatable("gearinsight.card.vs_mainhand");
            headerTagColor = COLOR_TEXT_MUTED;
        } else {
            headerTag = Component.empty();
            headerTagColor = COLOR_TEXT_MUTED;
        }

        Component normalHdr = Component.translatable("gearinsight.col.normal");
        Component critHdr = Component.translatable("gearinsight.col.crit");
        Component normalHit = Component.translatable("gearinsight.unit.hit_val", fmt(active.hitDamage()));
        Component critHit = Component.translatable("gearinsight.unit.hit_val", fmt(active.critDamage()));
        Component normalDps = Component.literal(fmt(active.sustainedDps()) + " DPS");
        Component critDps = Component.literal(fmt(active.critDps()) + " DPS");

        boolean hasDeltas = cmp.dpsDelta() != null && cmp.critDpsDelta() != null;
        Component normalDelta = hasDeltas ? numericDeltaComp(cmp.dpsDelta(), false) : Component.empty();
        Component critDelta = hasDeltas ? numericDeltaComp(cmp.critDpsDelta(), false) : Component.empty();

        List<EnchantmentBonusExtractor.EnchantBonus> bonuses = EnchantmentBonusExtractor.extractWeaponBonuses(stack);
        Component enchantTitle = Component.translatable("gearinsight.card.enchant_bonuses");
        Component shiftHint = Component.translatable("gearinsight.hint.shift_weapon");

        int colContentW = Math.max(
                Math.max(font.width(normalHdr), font.width(critHdr)),
                Math.max(
                        Math.max(font.width(normalHit), font.width(critHit)),
                        Math.max(
                                Math.max(font.width(normalDps), font.width(critDps)),
                                Math.max(font.width(normalDelta), font.width(critDelta))
                        )
                )
        );
        int tableW = Math.max(58, colContentW + 8) * 2 + 1;
        int headerW = 12 + font.width(title) + (headerTag.getString().isEmpty() ? 0 : 6 + font.width(headerTag));
        int maxW = Math.max(headerW, Math.max(tableW, measureBonusWidth(font, bonuses, showDetails, enchantTitle, shiftHint)));

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int colRowsH = (hasDeltas ? 4 : 3) * (ROW_HEIGHT - 1) + 2;
        int bottomH = measureBonusHeight(bonuses, showDetails, true);
        int cardH = PADDING + 11 + 4 + colRowsH + 3 + BAR_HEIGHT + bottomH + PADDING - 1;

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
            if (!headerTag.getString().isEmpty()) {
                g.drawString(font, headerTag, x + cardW - PADDING - font.width(headerTag), cy, headerTagColor,
                        cmp.isEquipped() || cmp.activeTarget() != CombatMath.TargetType.GENERAL);
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_WEAPON_DIVIDER_L, COLOR_WEAPON_DIVIDER_R);
            cy += 4;

            int leftColCenter = x + PADDING + innerW / 4;
            int dividerX = x + PADDING + innerW / 2;
            int rightColCenter = x + PADDING + (innerW * 3) / 4;

            g.fill(dividerX, cy, dividerX + 1, cy + colRowsH - 2, COLOR_GRID_LINE);

            drawCentered(g, font, normalHdr, leftColCenter, cy, COLOR_TEXT_LABEL);
            drawCentered(g, font, critHdr, rightColCenter, cy, COLOR_TEXT_LABEL);
            cy += ROW_HEIGHT - 1;

            drawCentered(g, font, normalHit, leftColCenter, cy, COLOR_TEXT_MAIN);
            drawCentered(g, font, critHit, rightColCenter, cy, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;

            drawCentered(g, font, normalDps, leftColCenter, cy, COLOR_WEAPON_TITLE);
            drawCentered(g, font, critDps, rightColCenter, cy, COLOR_WEAPON_TITLE);
            cy += ROW_HEIGHT - 1;

            if (hasDeltas) {
                drawCentered(g, font, normalDelta, leftColCenter, cy, COLOR_TEXT_MAIN);
                drawCentered(g, font, critDelta, rightColCenter, cy, COLOR_TEXT_MAIN);
                cy += ROW_HEIGHT - 1;
            }
            cy += 3;

            double eqDps = cmp.equippedMetrics() != null ? cmp.equippedMetrics().sustainedDps() : -1.0;
            double dpsScale = CardLayout.computeBarScale(active.sustainedDps(), eqDps, 24.0);
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(active.sustainedDps(), eqDps, dpsScale), COLOR_BAR_WEAPON_BASE);
            cy += BAR_HEIGHT;

            drawBonusSection(g, font, bonuses, showDetails, true, enchantTitle, shiftHint, x, cy, cardW, innerW);
        } finally {
            endCardPass(g);
        }
    }

    private static void renderRangedCard(
            GuiGraphics g,
            Font font,
            ItemStack stack,
            GearComparison.RangedComparison cmp,
            boolean showDetails,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.RangedMetrics m = cmp.metrics();
        Component title = Component.translatable("gearinsight.card.title.ranged");
        Component headerTag = cmp.isEquipped()
                ? equippedBadge()
                : (cmp.dpsDelta() != null ? Component.translatable("gearinsight.card.vs_mainhand") : Component.empty());
        int headerTagColor = cmp.isEquipped() ? COLOR_TEXT_EQUIPPED : COLOR_TEXT_MUTED;

        Component shotHdr = Component.translatable("gearinsight.col.shot");
        Component tempoHdr = Component.translatable("gearinsight.col.charge");
        Component shotBase = Component.translatable("gearinsight.unit.hit_val", fmt(m.baseHit()));
        Component shotCrit = m.arrowCount() > 1
                ? Component.translatable("gearinsight.unit.crit_multi", fmt(m.avgCritHit()), m.arrowCount())
                : Component.translatable("gearinsight.unit.crit_val", fmt(m.avgCritHit()));
        Component drawVal = Component.translatable("gearinsight.unit.seconds", fmtTrim(m.drawSeconds()));
        Component dpsVal = Component.literal(fmt(m.dps()) + " DPS");

        boolean hasDeltas = cmp.dpsDelta() != null && cmp.shotDelta() != null;
        Component shotDelta = hasDeltas ? numericDeltaComp(cmp.shotDelta(), false) : Component.empty();
        Component dpsDelta = hasDeltas ? numericDeltaComp(cmp.dpsDelta(), false) : Component.empty();

        List<EnchantmentBonusExtractor.EnchantBonus> bonuses = EnchantmentBonusExtractor.extractRangedBonuses(stack);
        Component enchantTitle = Component.translatable("gearinsight.card.enchant_bonuses");
        Component shiftHint = Component.translatable("gearinsight.hint.shift_weapon");

        int colContentW = Math.max(
                Math.max(font.width(shotHdr), font.width(tempoHdr)),
                Math.max(
                        Math.max(font.width(shotBase), font.width(drawVal)),
                        Math.max(
                                Math.max(font.width(shotCrit), font.width(dpsVal)),
                                Math.max(font.width(shotDelta), font.width(dpsDelta))
                        )
                )
        );
        int tableW = Math.max(58, colContentW + 8) * 2 + 1;
        int headerW = 12 + font.width(title) + (headerTag.getString().isEmpty() ? 0 : 6 + font.width(headerTag));
        int maxW = Math.max(headerW, Math.max(tableW, measureBonusWidth(font, bonuses, showDetails, enchantTitle, shiftHint)));

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int colRowsH = (hasDeltas ? 4 : 3) * (ROW_HEIGHT - 1) + 2;
        int bottomH = measureBonusHeight(bonuses, showDetails, true);
        int cardH = PADDING + 11 + 4 + colRowsH + 3 + BAR_HEIGHT + bottomH + PADDING - 1;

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
            if (!headerTag.getString().isEmpty()) {
                g.drawString(font, headerTag, x + cardW - PADDING - font.width(headerTag), cy, headerTagColor, cmp.isEquipped());
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_WEAPON_DIVIDER_L, COLOR_WEAPON_DIVIDER_R);
            cy += 4;

            int leftColCenter = x + PADDING + innerW / 4;
            int dividerX = x + PADDING + innerW / 2;
            int rightColCenter = x + PADDING + (innerW * 3) / 4;
            g.fill(dividerX, cy, dividerX + 1, cy + colRowsH - 2, COLOR_GRID_LINE);

            drawCentered(g, font, shotHdr, leftColCenter, cy, COLOR_TEXT_LABEL);
            drawCentered(g, font, tempoHdr, rightColCenter, cy, COLOR_TEXT_LABEL);
            cy += ROW_HEIGHT - 1;

            drawCentered(g, font, shotBase, leftColCenter, cy, COLOR_TEXT_MAIN);
            drawCentered(g, font, drawVal, rightColCenter, cy, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;

            drawCentered(g, font, shotCrit, leftColCenter, cy, COLOR_WEAPON_TITLE);
            drawCentered(g, font, dpsVal, rightColCenter, cy, COLOR_WEAPON_TITLE);
            cy += ROW_HEIGHT - 1;

            if (hasDeltas) {
                drawCentered(g, font, shotDelta, leftColCenter, cy, COLOR_TEXT_MAIN);
                drawCentered(g, font, dpsDelta, rightColCenter, cy, COLOR_TEXT_MAIN);
                cy += ROW_HEIGHT - 1;
            }
            cy += 3;

            double eqDps = cmp.equippedMetrics() != null ? cmp.equippedMetrics().dps() : -1.0;
            double dpsScale = CardLayout.computeBarScale(m.dps(), eqDps, 20.0);
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(m.dps(), eqDps, dpsScale), COLOR_BAR_WEAPON_BASE);
            cy += BAR_HEIGHT;

            drawBonusSection(g, font, bonuses, showDetails, true, enchantTitle, shiftHint, x, cy, cardW, innerW);
        } finally {
            endCardPass(g);
        }
    }

    private static void renderArmorCard(
            GuiGraphics g,
            Font font,
            ItemStack stack,
            GearComparison.ArmorComparison cmp,
            boolean showDetails,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.ArmorMetrics m = cmp.candidateSetMetrics();
        Component title = Component.translatable("gearinsight.card.title.armor");
        Component headerTag = cmp.isEquipped()
                ? equippedBadge()
                : Component.translatable("gearinsight.card.set_swap");
        int headerTagColor = cmp.isEquipped() ? COLOR_TEXT_EQUIPPED : COLOR_TEXT_MUTED;

        double candRedPct = m.totalReductionRatio() * 100.0;
        double eqRedPct = cmp.equippedSetMetrics() != null ? cmp.equippedSetMetrics().totalReductionRatio() * 100.0 : -1.0;

        Component redLabel = Component.translatable("gearinsight.metric.reduction_short");
        Component redVal = Component.literal(fmt(candRedPct) + "%")
                .append(numericDeltaComp(cmp.reductionPercentPointDelta(), true));

        Component ehpLabel = Component.translatable("gearinsight.metric.ehp_short");
        Component ehpVal = Component.literal(fmt(m.effectiveHealth()))
                .append(numericDeltaComp(cmp.ehpDelta(), false));

        List<EnchantmentBonusExtractor.EnchantBonus> bonuses = EnchantmentBonusExtractor.extractArmorBonuses(stack);
        Component shiftHint = Component.translatable("gearinsight.hint.shift_armor");

        Component armorHdr = Component.translatable("gearinsight.stat.armor");
        Component toughHdr = Component.translatable("gearinsight.stat.toughness");
        Component protHdr = Component.translatable("gearinsight.stat.protection");
        Component armorNum = Component.literal(fmtIntOrOne(cmp.candidateSetStats().armor()));
        Component toughNum = Component.literal(fmtIntOrOne(cmp.candidateSetStats().toughness()));
        Component protNum = Component.literal(String.valueOf(cmp.candidateSetStats().protectionLevel()));

        int headerW = 22 + font.width(title) + 6 + font.width(headerTag);
        int summaryColW = Math.max(
                Math.max(font.width(armorHdr), font.width(armorNum)),
                Math.max(
                        Math.max(font.width(toughHdr), font.width(toughNum)),
                        Math.max(font.width(protHdr), font.width(protNum))
                )
        ) + 6;
        int maxW = Math.max(headerW, Math.max(font.width(redLabel) + 8 + font.width(redVal), font.width(ehpLabel) + 8 + font.width(ehpVal)));
        if (showDetails) {
            maxW = Math.max(maxW, summaryColW * 3 + 2);
            for (EnchantmentBonusExtractor.EnchantBonus b : bonuses) {
                maxW = Math.max(maxW, font.width(b.label()) + 10 + font.width(b.effect()));
            }
        } else {
            maxW = Math.max(maxW, font.width(shiftHint));
        }

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int detailsH = showDetails
                ? (4 + (ROW_HEIGHT - 1) * 2 + 3 + (bonuses.isEmpty() ? 0 : 4 + bonuses.size() * ROW_HEIGHT))
                : (3 + ROW_HEIGHT - 1);
        int cardH = PADDING + 11 + 4
                + (ROW_HEIGHT - 1 + BAR_HEIGHT + 4) * 2
                + detailsH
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
            g.drawString(font, headerTag, x + cardW - PADDING - font.width(headerTag), cy, headerTagColor, cmp.isEquipped());
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_ARMOR_DIVIDER_L, COLOR_ARMOR_DIVIDER_R);
            cy += 4;

            drawSplitRow(g, font, redLabel, redVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(candRedPct, eqRedPct, 100.0), COLOR_BAR_ARMOR_RED);
            cy += BAR_HEIGHT + 4;

            drawSplitRow(g, font, ehpLabel, ehpVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            double eqEhp = cmp.equippedSetMetrics() != null ? cmp.equippedSetMetrics().effectiveHealth() : -1.0;
            double ehpScale = CardLayout.computeBarScale(m.effectiveHealth(), eqEhp, 200.0);
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(m.effectiveHealth(), eqEhp, ehpScale), COLOR_BAR_ARMOR_EHP);
            cy += BAR_HEIGHT + 4;

            if (showDetails) {
                g.fill(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_GRID_LINE);
                cy += 3;

                int div1 = x + PADDING + innerW / 3;
                int div2 = x + PADDING + (innerW * 2) / 3;
                int c1 = x + PADDING + innerW / 6;
                int c2 = x + PADDING + innerW / 2;
                int c3 = x + PADDING + (innerW * 5) / 6;
                int sumH = (ROW_HEIGHT - 1) * 2;
                g.fill(div1, cy, div1 + 1, cy + sumH, COLOR_GRID_LINE);
                g.fill(div2, cy, div2 + 1, cy + sumH, COLOR_GRID_LINE);

                drawCentered(g, font, armorHdr, c1, cy, COLOR_TEXT_LABEL);
                drawCentered(g, font, toughHdr, c2, cy, COLOR_TEXT_LABEL);
                drawCentered(g, font, protHdr, c3, cy, COLOR_TEXT_LABEL);
                cy += ROW_HEIGHT - 1;

                drawCentered(g, font, armorNum, c1, cy, COLOR_TEXT_MAIN);
                drawCentered(g, font, toughNum, c2, cy, COLOR_TEXT_MAIN);
                drawCentered(g, font, protNum, c3, cy, COLOR_TEXT_MAIN);
                cy += ROW_HEIGHT - 1;

                if (!bonuses.isEmpty()) {
                    cy += 2;
                    g.fill(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_GRID_LINE);
                    cy += 3;
                    for (EnchantmentBonusExtractor.EnchantBonus bonus : bonuses) {
                        drawSplitRow(g, font, bonus.label(), bonus.effect(), x + PADDING, cy, innerW,
                                bonus.labelColor(), bonus.effectColor());
                        cy += ROW_HEIGHT;
                    }
                }
            } else {
                drawCentered(g, font, shiftHint, x + cardW / 2, cy, COLOR_TEXT_MUTED);
            }
        } finally {
            endCardPass(g);
        }
    }

    private static void renderToolCard(
            GuiGraphics g,
            Font font,
            ItemStack stack,
            GearComparison.ToolComparison cmp,
            boolean showDetails,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        CombatMath.ToolMetrics m = cmp.metrics();
        Component title = Component.translatable("gearinsight.card.title.tool");
        Component headerTag = cmp.isEquipped()
                ? equippedBadge()
                : (cmp.speedDelta() != null ? Component.translatable("gearinsight.card.vs_mainhand") : Component.empty());
        int headerTagColor = cmp.isEquipped() ? COLOR_TEXT_EQUIPPED : COLOR_TEXT_MUTED;

        Component spdLabel = Component.translatable("gearinsight.metric.mining_speed");
        Component spdVal = Component.literal(fmt(m.effectiveMiningSpeed()))
                .append(numericDeltaComp(cmp.speedDelta(), false));

        Component durLabel = Component.translatable("gearinsight.metric.eff_durability");
        Component durVal = Component.literal(String.valueOf(Math.round(m.effectiveRemainingDurability())));

        List<EnchantmentBonusExtractor.EnchantBonus> bonuses = EnchantmentBonusExtractor.extractToolBonuses(stack);
        Component enchantTitle = Component.translatable("gearinsight.card.enchant_bonuses");
        Component shiftHint = Component.translatable("gearinsight.hint.shift_weapon");

        int headerW = 12 + font.width(title) + (headerTag.getString().isEmpty() ? 0 : 6 + font.width(headerTag));
        int rowsW = Math.max(font.width(spdLabel) + 8 + font.width(spdVal), font.width(durLabel) + 8 + font.width(durVal));
        int maxW = Math.max(headerW, Math.max(rowsW, measureBonusWidth(font, bonuses, showDetails, enchantTitle, shiftHint)));

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int bottomH = measureBonusHeight(bonuses, showDetails, true);
        int cardH = PADDING + 11 + 4 + (ROW_HEIGHT - 1 + BAR_HEIGHT + 4) * 2 + bottomH + PADDING - 2;

        CardLayout.CardPos pos = CardLayout.computePosition(ttX, ttY, ttW, ttH, cardW, cardH, g.guiWidth(), g.guiHeight());
        int x = pos.x();
        int y = pos.y();
        int innerW = cardW - PADDING * 2;

        beginCardPass(g);
        try {
            drawCardBackground(g, CARD_ARMOR_TEX, x, y, cardW, cardH);

            int cy = y + PADDING;
            drawIcon(g, 16, x + PADDING, cy - 1);
            g.drawString(font, title, x + PADDING + 12, cy, COLOR_ARMOR_TITLE, true);
            if (!headerTag.getString().isEmpty()) {
                g.drawString(font, headerTag, x + cardW - PADDING - font.width(headerTag), cy, headerTagColor, cmp.isEquipped());
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_ARMOR_DIVIDER_L, COLOR_ARMOR_DIVIDER_R);
            cy += 4;

            drawSplitRow(g, font, spdLabel, spdVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            double eqSpd = cmp.equippedMetrics() != null ? cmp.equippedMetrics().effectiveMiningSpeed() : -1.0;
            double spdScale = CardLayout.computeBarScale(m.effectiveMiningSpeed(), eqSpd, 35.0);
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(m.effectiveMiningSpeed(), eqSpd, spdScale), COLOR_BAR_ARMOR_RED);
            cy += BAR_HEIGHT + 4;

            drawSplitRow(g, font, durLabel, durVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            double durScale = Math.max(1.0, m.effectiveMaxDurability());
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(m.effectiveRemainingDurability(), -1.0, durScale), COLOR_BAR_ARMOR_EHP);
            cy += BAR_HEIGHT + 1;

            drawBonusSection(g, font, bonuses, showDetails, true, enchantTitle, shiftHint, x, cy, cardW, innerW);
        } finally {
            endCardPass(g);
        }
    }

    private static void renderUtilityCard(
            GuiGraphics g,
            Font font,
            ItemStack stack,
            Player player,
            boolean showDetails,
            int ttX,
            int ttY,
            int ttW,
            int ttH
    ) {
        Item item = stack.getItem();
        CombatMath.ToolStats stats = GearExtractor.extractToolStats(stack);
        CombatMath.ToolMetrics metrics = CombatMath.calculateToolMetrics(stats);

        boolean isElytra = item instanceof ElytraItem;
        boolean isShield = item instanceof ShieldItem;
        boolean isRod = item instanceof FishingRodItem;

        Component title = Component.translatable(
                isElytra ? "gearinsight.card.title.elytra"
                        : (isShield ? "gearinsight.card.title.shield" : "gearinsight.card.title.utility")
        );
        boolean isEquipped = stack == player.getMainHandItem() || stack == player.getOffhandItem()
                || stack == player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        Component headerTag = isEquipped ? equippedBadge() : Component.empty();

        Component primaryLabel = Component.translatable("gearinsight.metric.eff_durability");
        Component primaryVal = Component.literal(String.valueOf(Math.round(metrics.effectiveRemainingDurability())));

        Component secondaryLabel;
        Component secondaryVal;
        if (isElytra) {
            secondaryLabel = Component.translatable("gearinsight.metric.glide_time");
            secondaryVal = Component.translatable("gearinsight.unit.minutes", fmt(metrics.effectiveRemainingDurability() / 60.0));
        } else if (isShield) {
            secondaryLabel = Component.translatable("gearinsight.metric.block_power");
            secondaryVal = Component.translatable("gearinsight.unit.full_block");
        } else if (isRod) {
            int lure = GearExtractor.getEnchantmentLevel(stack, Enchantments.LURE);
            int maxWait = Math.max(5, 30 - lure * 5);
            secondaryLabel = Component.translatable("gearinsight.metric.bite_wait");
            secondaryVal = Component.literal("5-" + maxWait + "s");
        } else {
            secondaryLabel = Component.empty();
            secondaryVal = Component.empty();
        }

        List<EnchantmentBonusExtractor.EnchantBonus> bonuses = EnchantmentBonusExtractor.extractUtilityBonuses(stack);
        Component enchantTitle = Component.translatable("gearinsight.card.enchant_bonuses");
        Component shiftHint = Component.translatable("gearinsight.hint.shift_weapon");

        int headerW = 12 + font.width(title) + (headerTag.getString().isEmpty() ? 0 : 6 + font.width(headerTag));
        int rowsW = Math.max(
                font.width(primaryLabel) + 8 + font.width(primaryVal),
                secondaryLabel.getString().isEmpty() ? 0 : font.width(secondaryLabel) + 8 + font.width(secondaryVal)
        );
        int maxW = Math.max(headerW, Math.max(rowsW, measureBonusWidth(font, bonuses, showDetails, enchantTitle, shiftHint)));

        int cardW = Math.max(MIN_CARD_WIDTH, maxW + PADDING * 2);
        int bottomH = measureBonusHeight(bonuses, showDetails, true);
        int cardH = PADDING + 11 + 4 + (ROW_HEIGHT - 1 + BAR_HEIGHT + 4)
                + (secondaryLabel.getString().isEmpty() ? 0 : ROW_HEIGHT + 2)
                + bottomH + PADDING - 2;

        CardLayout.CardPos pos = CardLayout.computePosition(ttX, ttY, ttW, ttH, cardW, cardH, g.guiWidth(), g.guiHeight());
        int x = pos.x();
        int y = pos.y();
        int innerW = cardW - PADDING * 2;

        beginCardPass(g);
        try {
            drawCardBackground(g, CARD_ARMOR_TEX, x, y, cardW, cardH);

            int cy = y + PADDING;
            drawIcon(g, 16, x + PADDING, cy - 1);
            g.drawString(font, title, x + PADDING + 12, cy, COLOR_ARMOR_TITLE, true);
            if (!headerTag.getString().isEmpty()) {
                g.drawString(font, headerTag, x + cardW - PADDING - font.width(headerTag), cy, COLOR_TEXT_EQUIPPED, true);
            }
            cy += 11;
            g.fillGradient(x + PADDING, cy, x + cardW - PADDING, cy + 1, COLOR_ARMOR_DIVIDER_L, COLOR_ARMOR_DIVIDER_R);
            cy += 4;

            drawSplitRow(g, font, primaryLabel, primaryVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_TEXT_MAIN);
            cy += ROW_HEIGHT - 1;
            double durScale = Math.max(1.0, metrics.effectiveMaxDurability());
            drawPartialChunkyBar(g, x + PADDING, cy, innerW,
                    CardLayout.computeBarFill(metrics.effectiveRemainingDurability(), -1.0, durScale), COLOR_BAR_ARMOR_EHP);
            cy += BAR_HEIGHT + 4;

            if (!secondaryLabel.getString().isEmpty()) {
                drawSplitRow(g, font, secondaryLabel, secondaryVal, x + PADDING, cy, innerW, COLOR_TEXT_LABEL, COLOR_ARMOR_TITLE);
                cy += ROW_HEIGHT;
            }

            drawBonusSection(g, font, bonuses, showDetails, true, enchantTitle, shiftHint, x, cy, cardW, innerW);
        } finally {
            endCardPass(g);
        }
    }

    private static int measureBonusWidth(
            Font font,
            List<EnchantmentBonusExtractor.EnchantBonus> bonuses,
            boolean showDetails,
            Component title,
            Component hint
    ) {
        if (bonuses.isEmpty()) {
            return 0;
        }
        if (!showDetails) {
            return font.width(hint);
        }
        int w = font.width(title);
        for (EnchantmentBonusExtractor.EnchantBonus b : bonuses) {
            w = Math.max(w, font.width(b.label()) + 10 + font.width(b.effect()));
        }
        return w;
    }

    private static int measureBonusHeight(
            List<EnchantmentBonusExtractor.EnchantBonus> bonuses,
            boolean showDetails,
            boolean showTitle
    ) {
        if (bonuses.isEmpty()) {
            return 0;
        }
        if (!showDetails) {
            return 3 + ROW_HEIGHT - 1;
        }
        return 5 + (showTitle ? ROW_HEIGHT : 0) + bonuses.size() * ROW_HEIGHT;
    }

    private static void drawBonusSection(
            GuiGraphics g,
            Font font,
            List<EnchantmentBonusExtractor.EnchantBonus> bonuses,
            boolean showDetails,
            boolean showTitle,
            Component title,
            Component hint,
            int cardX,
            int cy,
            int cardW,
            int innerW
    ) {
        if (bonuses.isEmpty()) {
            return;
        }
        if (showDetails) {
            cy += 3;
            g.fill(cardX + PADDING, cy, cardX + cardW - PADDING, cy + 1, COLOR_GRID_LINE);
            cy += 3;
            if (showTitle) {
                drawCentered(g, font, title, cardX + cardW / 2, cy, COLOR_TEXT_MUTED);
                cy += ROW_HEIGHT;
            }
            for (EnchantmentBonusExtractor.EnchantBonus bonus : bonuses) {
                drawSplitRow(g, font, bonus.label(), bonus.effect(), cardX + PADDING, cy, innerW,
                        bonus.labelColor(), bonus.effectColor());
                cy += ROW_HEIGHT;
            }
        } else {
            cy += 3;
            drawCentered(g, font, hint, cardX + cardW / 2, cy, COLOR_TEXT_MUTED);
        }
    }

    private static Component equippedBadge() {
        return Component.literal("[").append(Component.translatable("gearinsight.card.equipped")).append("]");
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

        g.blit(tex, x, y, b, b, 0, 0, b, b, texSize, texSize);
        g.blit(tex, x + w - b, y, b, b, rightU, 0, b, b, texSize, texSize);
        g.blit(tex, x, y + h - b, b, b, 0, bottomV, b, b, texSize, texSize);
        g.blit(tex, x + w - b, y + h - b, b, b, rightU, bottomV, b, b, texSize, texSize);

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

    private static void drawCentered(GuiGraphics g, Font font, Component text, int centerX, int y, int color) {
        int w = font.width(text);
        g.drawString(font, text, centerX - w / 2, y, color, true);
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

    private static void drawPartialChunkyBar(GuiGraphics g, int x, int y, int width, CardLayout.BarFill fill, int baseColor) {
        g.fill(x, y, x + width, y + BAR_HEIGHT, COLOR_BAR_BORDER);
        g.fill(x + 1, y + 1, x + width - 1, y + BAR_HEIGHT - 1, COLOR_BAR_WELL);

        int innerLeft = x + 2;
        int innerW = Math.max(BAR_SEGMENTS * 2, width - 4);
        int gap = 1;
        int totalGaps = (BAR_SEGMENTS - 1) * gap;
        int usableW = Math.max(BAR_SEGMENTS, innerW - totalGaps);
        int cellWBase = usableW / BAR_SEGMENTS;
        int extra = usableW % BAR_SEGMENTS;

        int baseEndPx = (int) Math.round(fill.baseRatio() * usableW);
        int gainEndPx = (int) Math.round(fill.gainEndRatio() * usableW);
        int lossEndPx = (int) Math.round(fill.lossEndRatio() * usableW);

        int sx = innerLeft;
        int accumPx = 0;
        int topY = y + 2;
        int botY = y + BAR_HEIGHT - 2;

        for (int i = 0; i < BAR_SEGMENTS; i++) {
            int cw = cellWBase + (i < extra ? 1 : 0);
            int cellStart = accumPx;
            int cellEnd = accumPx + cw;

            g.fill(sx, topY, sx + cw, botY, COLOR_BAR_EMPTY);

            fillSlice(g, sx, topY, botY, cellStart, cellEnd, 0, baseEndPx, baseColor);
            if (gainEndPx > baseEndPx) {
                fillSlice(g, sx, topY, botY, cellStart, cellEnd, baseEndPx, gainEndPx, COLOR_BAR_GAIN);
            }
            if (lossEndPx > baseEndPx) {
                fillSlice(g, sx, topY, botY, cellStart, cellEnd, baseEndPx, lossEndPx, COLOR_BAR_LOSS);
            }

            sx += cw + gap;
            accumPx = cellEnd;
        }
    }

    private static void fillSlice(
            GuiGraphics g,
            int cellScreenX,
            int topY,
            int botY,
            int cellStart,
            int cellEnd,
            int rangeStart,
            int rangeEnd,
            int color
    ) {
        int s = Math.max(cellStart, rangeStart);
        int e = Math.min(cellEnd, rangeEnd);
        if (e <= s) {
            return;
        }
        int x1 = cellScreenX + (s - cellStart);
        int x2 = cellScreenX + (e - cellStart);
        g.fill(x1, topY, x2, botY, color);
        g.fill(x1, topY, x2, topY + 1, brighten(color));
    }

    private static int brighten(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, ((argb >>> 16) & 0xFF) + 42);
        int g = Math.min(255, ((argb >>> 8) & 0xFF) + 42);
        int b = Math.min(255, (argb & 0xFF) + 42);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static Component numericDeltaComp(CombatMath.Delta delta, boolean percentUnit) {
        if (delta == null) {
            return Component.empty();
        }
        double diff = delta.flatDiff();
        if (Math.abs(diff) < EPSILON) {
            return Component.literal(percentUnit ? " (=)" : "=").withStyle(s -> s.withColor(COLOR_DELTA_EQ));
        }

        boolean positive = diff > 0.0;
        int color = positive ? COLOR_DELTA_POS : COLOR_DELTA_NEG;
        String prefix = percentUnit ? (positive ? " ▲ +" : " ▼ ") : (positive ? "▲ +" : "▼ ");
        String unit = percentUnit ? "%" : "";

        return Component.literal(prefix + fmt(diff) + unit).withStyle(s -> s.withColor(color));
    }

    private static Component targetBadge(CombatMath.TargetType target) {
        return switch (target) {
            case UNDEAD -> Component.translatable("gearinsight.target.badge.undead");
            case ARTHROPOD -> Component.translatable("gearinsight.target.badge.arthropod");
            case AQUATIC -> Component.translatable("gearinsight.target.badge.aquatic");
            case GENERAL -> Component.empty();
        };
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static String fmtTrim(double value) {
        String s = String.format(Locale.ROOT, "%.2f", value);
        if (s.indexOf('.') >= 0) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s;
    }

    private static String fmtIntOrOne(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.05) {
            return String.valueOf((long) Math.rint(value));
        }
        return fmt(value);
    }
}
