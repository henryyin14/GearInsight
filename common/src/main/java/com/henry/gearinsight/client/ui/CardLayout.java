package com.henry.gearinsight.client.ui;

/**
 * Pure, dependency-free layout and fractional progress-bar math for {@link GearCardRenderer}.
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
     * Exact normalized fill ratios in {@code [0.0, 1.0]} for a comparative bar.
     *
     * @param baseRatio    Normalized end ratio of the base fill.
     * @param gainEndRatio Normalized end ratio of any green upgrade gain ({@code >= baseRatio}).
     * @param lossEndRatio Normalized end ratio of any red downgrade loss ({@code >= baseRatio}).
     */
    public record BarFill(double baseRatio, double gainEndRatio, double lossEndRatio) {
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
     * Computes the true-proportion maximum scale for a comparative metric bar.
     * When comparing against an equipped baseline, the stronger value defines 100% of the bar width.
     *
     * @param candidate          Candidate metric value.
     * @param equippedOrNegative Equipped baseline metric, or negative when standalone.
     * @param standaloneMinScale Minimum reference scale used when no baseline is active.
     * @return Positive scale maximum.
     */
    public static double computeBarScale(double candidate, double equippedOrNegative, double standaloneMinScale) {
        double safeCand = sanitizeNonNegative(candidate);
        if (Double.isFinite(equippedOrNegative) && equippedOrNegative >= 0.0) {
            return Math.max(1e-6, Math.max(safeCand, equippedOrNegative));
        }
        return Math.max(Math.max(1e-6, standaloneMinScale), safeCand);
    }

    /**
     * Computes exact normalized ratios for continuous/partial-cell comparative bar rendering.
     *
     * @param candidate          Candidate metric value.
     * @param equippedOrNegative Equipped baseline metric, or negative when no baseline applies.
     * @param scaleMax           Positive reference value representing 100% fill.
     * @return Normalized {@link BarFill} in {@code [0.0, 1.0]}.
     */
    public static BarFill computeBarFill(double candidate, double equippedOrNegative, double scaleMax) {
        double safeScale = Double.isFinite(scaleMax) && scaleMax > 1e-6 ? scaleMax : 1e-6;
        double candRatio = clamp01(sanitizeNonNegative(candidate) / safeScale);

        if (!Double.isFinite(equippedOrNegative) || equippedOrNegative < 0.0) {
            return new BarFill(candRatio, candRatio, candRatio);
        }

        double eqRatio = clamp01(sanitizeNonNegative(equippedOrNegative) / safeScale);
        if (candRatio >= eqRatio) {
            return new BarFill(eqRatio, candRatio, candRatio);
        }
        return new BarFill(candRatio, candRatio, eqRatio);
    }

    private static double sanitizeNonNegative(double value) {
        return Double.isFinite(value) ? Math.max(0.0, value) : 0.0;
    }

    private static double clamp01(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
}
