package com.henry.gearinsight.client;

import com.henry.gearinsight.calc.CombatMath;

/**
 * Lightweight client-side UI state for toggling the side card and cycling weapon target types.
 */
public final class GearInsightState {

    private static boolean cardEnabled = true;
    private static CombatMath.TargetType activeTarget = CombatMath.TargetType.GENERAL;

    private GearInsightState() {
    }

    /**
     * Returns whether the GearInsight side card is currently enabled.
     *
     * @return {@code true} if enabled.
     */
    public static boolean isCardEnabled() {
        return cardEnabled;
    }

    /**
     * Toggles the side card visibility and returns the new state.
     *
     * @return New enabled state.
     */
    public static boolean toggleCardEnabled() {
        cardEnabled = !cardEnabled;
        return cardEnabled;
    }

    /**
     * Returns the currently selected combat target profile for weapon comparison.
     *
     * @return Active {@link CombatMath.TargetType}.
     */
    public static CombatMath.TargetType getActiveTarget() {
        return activeTarget;
    }

    /**
     * Cycles to the next {@link CombatMath.TargetType} and returns it.
     *
     * @return Newly active {@link CombatMath.TargetType}.
     */
    public static CombatMath.TargetType cycleTarget() {
        CombatMath.TargetType[] values = CombatMath.TargetType.values();
        activeTarget = values[(activeTarget.ordinal() + 1) % values.length];
        return activeTarget;
    }

    /**
     * Resets state to defaults (enabled, {@link CombatMath.TargetType#GENERAL}).
     */
    public static void reset() {
        cardEnabled = true;
        activeTarget = CombatMath.TargetType.GENERAL;
    }
}
