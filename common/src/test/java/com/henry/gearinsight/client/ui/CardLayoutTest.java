package com.henry.gearinsight.client.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardLayoutTest {

    private static final double TOLERANCE = 1e-4;

    @Test
    void placesOnRightWhenSpaceIsAvailable() {
        CardLayout.CardPos pos = CardLayout.computePosition(100, 80, 90, 50, 120, 70, 480, 270);
        assertEquals(200, pos.x());
        assertEquals(76, pos.y());
        assertFalse(pos.placedOnLeft());
    }

    @Test
    void flipsToLeftNearRightScreenEdge() {
        CardLayout.CardPos pos = CardLayout.computePosition(340, 80, 100, 50, 120, 70, 480, 270);
        assertEquals(210, pos.x());
        assertEquals(76, pos.y());
        assertTrue(pos.placedOnLeft());
    }

    @Test
    void clampsVerticallyNearTopAndBottomEdges() {
        CardLayout.CardPos bottom = CardLayout.computePosition(100, 230, 90, 30, 120, 80, 480, 270);
        assertEquals(270 - 80 - 4, bottom.y());

        CardLayout.CardPos top = CardLayout.computePosition(100, 2, 90, 30, 120, 80, 480, 270);
        assertEquals(4, top.y());
    }

    @Test
    void computesExactFractionalBarFillsAndScales() {
        // Standalone weapon DPS (17.6 against default 24.0 reference scale)
        double standaloneScale = CardLayout.computeBarScale(17.6, -1.0, 24.0);
        assertEquals(24.0, standaloneScale, TOLERANCE);
        CardLayout.BarFill standalone = CardLayout.computeBarFill(17.6, -1.0, standaloneScale);
        assertEquals(17.6 / 24.0, standalone.baseRatio(), TOLERANCE);
        assertEquals(standalone.baseRatio(), standalone.gainEndRatio(), TOLERANCE);
        assertEquals(standalone.baseRatio(), standalone.lossEndRatio(), TOLERANCE);

        // Upgrade comparison: Diamond Sword (11.2 DPS) -> Sharpness V Netherite Sword (17.6 DPS)
        double cmpScale = CardLayout.computeBarScale(17.6, 11.2, 24.0);
        assertEquals(17.6, cmpScale, TOLERANCE);
        CardLayout.BarFill upgrade = CardLayout.computeBarFill(17.6, 11.2, cmpScale);
        assertEquals(11.2 / 17.6, upgrade.baseRatio(), TOLERANCE);
        assertEquals(1.0, upgrade.gainEndRatio(), TOLERANCE);
        assertEquals(1.0, upgrade.lossEndRatio(), TOLERANCE);

        // Downgrade comparison: 17.6 equipped -> 11.2 candidate
        double downScale = CardLayout.computeBarScale(11.2, 17.6, 24.0);
        assertEquals(17.6, downScale, TOLERANCE);
        CardLayout.BarFill downgrade = CardLayout.computeBarFill(11.2, 17.6, downScale);
        assertEquals(11.2 / 17.6, downgrade.baseRatio(), TOLERANCE);
        assertEquals(downgrade.baseRatio(), downgrade.gainEndRatio(), TOLERANCE);
        assertEquals(1.0, downgrade.lossEndRatio(), TOLERANCE);

        // Armor 0-100% scale: 85.7% -> 89.9% leaves 10.1% empty on the right
        CardLayout.BarFill reduction = CardLayout.computeBarFill(89.9, 85.7, 100.0);
        assertEquals(0.857, reduction.baseRatio(), TOLERANCE);
        assertEquals(0.899, reduction.gainEndRatio(), TOLERANCE);
    }

    @Test
    void nonFiniteBarValuesClampSafely() {
        double scale = CardLayout.computeBarScale(Double.NaN, Double.POSITIVE_INFINITY, 24.0);
        assertTrue(Double.isFinite(scale));
        CardLayout.BarFill fill = CardLayout.computeBarFill(Double.NaN, -1.0, Double.NaN);
        assertEquals(0.0, fill.baseRatio(), TOLERANCE);
    }
}
