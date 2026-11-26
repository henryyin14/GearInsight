package com.henry.gearinsight.client;

import com.henry.gearinsight.calc.CombatMath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GearInsightStateTest {

    @BeforeEach
    void resetState() {
        GearInsightState.reset();
    }

    @Test
    void togglesCardEnabledCleanly() {
        assertTrue(GearInsightState.isCardEnabled());
        assertFalse(GearInsightState.toggleCardEnabled());
        assertFalse(GearInsightState.isCardEnabled());
        assertTrue(GearInsightState.toggleCardEnabled());
        assertTrue(GearInsightState.isCardEnabled());
    }

    @Test
    void cyclesTargetThroughAllFourModesAndWraps() {
        assertEquals(CombatMath.TargetType.GENERAL, GearInsightState.getActiveTarget());
        assertEquals(CombatMath.TargetType.UNDEAD, GearInsightState.cycleTarget());
        assertEquals(CombatMath.TargetType.ARTHROPOD, GearInsightState.cycleTarget());
        assertEquals(CombatMath.TargetType.AQUATIC, GearInsightState.cycleTarget());
        assertEquals(CombatMath.TargetType.GENERAL, GearInsightState.cycleTarget());
    }
}
