package com.henry.gearinsight.client.ui;

/**
 * Pure, dependency-free layout and segmented progress-bar math for {@link GearCardRenderer}.
 */
public final class CardLayout {

    public static final int TOOLTIP_BORDER_PAD = 4;
    public static final int CARD_GAP = 6;
    public static final int SCREEN_MARGIN = 4;

    /**
     * Computed top-left screen coordinates for the side card.
     *
     * @param x            Screen X coordinate.
     * @param y            Screen Y coordinate.
     * @param placedOnLeft {@code true} when flipped to the left side of the vanilla tooltip.
     */
    public record CardPos(int x, int y, boolean placedOnLeft) {
    }

    /**
     * Segment counts for a comparative RPG progress bar.
     *
     * @param totalSegments Total segments in the bar.
     * @param baseFilled    Baseline segments filled in the primary stat color.
     * @param gainSegments  Additional segments highlighted in green for an upgrade.
     * @param lossSegments  Missing segments highlighted in red for a downgrade.
     */
    public record BarSegments(int totalSegments, int baseFilled, int gainSegments, int lossSegments) {
    }

    private CardLayout() {
    }

    /**
     * Computes the side card position beside a vanilla tooltip, preferring the right side
     * and automatically flipping to the left or clamping when near screen boundaries.
     *
     * @param tooltipX Vanilla tooltip inner text X coordinate.
     * @param tooltipY Vanilla tooltip inner text Y coordinate.
     * @param tooltipW Vanilla tooltip inner text width.
     * @param tooltipH Vanilla tooltip inner text height.
     * @param cardW    Side card outer width.
     * @param cardH    Side card outer height.
     * @param screenW  Current GUI screen width.
     * @param screenH  Current GUI screen height.
     * @return Clamped {@link CardPos}.
     */
    public static CardPos computePosition(
            int tooltipX,
            int tooltipY,
            int tooltipW,
            int tooltipH,
            int cardW,
            int cardH,
            int screenW,
            int screenH
    ) {
        int ttLeft = tooltipX - TOOLTIP_BORDER_PAD;
        int ttRight = tooltipX + tooltipW + TOOLTIP_BORDER_PAD;
        int ttTop = tooltipY - TOOLTIP_BORDER_PAD;

        int rightX = ttRight + CARD_GAP;
        int leftX = ttLeft - CARD_GAP - cardW;

        int cardX;
        boolean onLeft = false;
        if (rightX + cardW <= screenW - SCREEN_MARGIN) {
            cardX = rightX;
        } else if (leftX >= SCREEN_MARGIN) {
            cardX = leftX;
            onLeft = true;
        } else {
            cardX = Math.max(SCREEN_MARGIN, Math.min(rightX, screenW - cardW - SCREEN_MARGIN));
        }

        int maxY = Math.max(SCREEN_MARGIN, screenH - cardH - SCREEN_MARGIN);
        int cardY = Math.max(SCREEN_MARGIN, Math.min(ttTop, maxY));

        return new CardPos(cardX, cardY, onLeft);
    }

    /**
     * Computes segmented RPG bar counts comparing a candidate stat against an optional equipped baseline.
     *
     * @param candidate          Candidate metric value.
     * @param equippedOrNegative Equipped baseline metric, or a negative value when no baseline applies.
     * @param scaleMax           Maximum reference value corresponding to a full bar.
     * @param totalSegments      Total number of segments in the bar.
     * @return Computed {@link BarSegments}.
     */
    public static BarSegments computeBarSegments(
            double candidate,
            double equippedOrNegative,
            double scaleMax,
            int totalSegments
    ) {
        if (totalSegments <= 0) {
            return new BarSegments(0, 0, 0, 0);
        }
        double safeScale = Math.max(1e-6, scaleMax);
        int candSegs = clampSegments(Math.round((candidate / safeScale) * totalSegments), totalSegments);

        if (equippedOrNegative < 0.0) {
            return new BarSegments(totalSegments, candSegs, 0, 0);
        }

        int eqSegs = clampSegments(Math.round((equippedOrNegative / safeScale) * totalSegments), totalSegments);
        if (candSegs > eqSegs) {
            return new BarSegments(totalSegments, eqSegs, candSegs - eqSegs, 0);
        }
        if (candSegs < eqSegs) {
            return new BarSegments(totalSegments, candSegs, 0, eqSegs - candSegs);
        }
        return new BarSegments(totalSegments, candSegs, 0, 0);
    }

    private static int clampSegments(long value, int max) {
        return (int) Math.max(0L, Math.min(max, value));
    }
}
