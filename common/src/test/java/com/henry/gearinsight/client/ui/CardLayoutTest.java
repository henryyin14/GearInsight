package com.henry.gearinsight.client.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardLayoutTest {

    @Test
    void placesOnRightWhenSpaceIsAvailable() {
        CardLayout.CardPos pos = CardLayout.computePosition(100, 80, 90, 50, 120, 70, 480, 270);
        // ttRight = 100 + 90 + 4 = 194, + 6 gap = 200; ttTop = 80 - 4 = 76
        assertEquals(200, pos.x());
        assertEquals(76, pos.y());
        assertFalse(pos.placedOnLeft());
    }

    @Test
    void flipsToLeftNearRightScreenEdge() {
        CardLayout.CardPos pos = CardLayout.computePosition(340, 80, 100, 50, 120, 70, 480, 270);
        // rightX = 450, overflows 476; ttLeft = 336 -> leftX = 336 - 6 - 120 = 210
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
    void computesSegmentedBarsForBaselineUpgradeAndDowngrade() {
        CardLayout.BarSegments baselineOnly = CardLayout.computeBarSegments(50.0, -1.0, 100.0, 10);
        assertEquals(5, baselineOnly.baseFilled());
        assertEquals(0, baselineOnly.gainSegments());
        assertEquals(0, baselineOnly.lossSegments());

        CardLayout.BarSegments upgrade = CardLayout.computeBarSegments(80.0, 50.0, 100.0, 10);
        assertEquals(5, upgrade.baseFilled());
        assertEquals(3, upgrade.gainSegments());
        assertEquals(0, upgrade.lossSegments());

        CardLayout.BarSegments downgrade = CardLayout.computeBarSegments(30.0, 70.0, 100.0, 10);
        assertEquals(3, downgrade.baseFilled());
        assertEquals(0, downgrade.gainSegments());
        assertEquals(4, downgrade.lossSegments());
    }
}
