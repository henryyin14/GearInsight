package com.henry.gearinsight.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

import java.util.List;

/**
 * Client keybindings for cycling weapon target profiles and toggling the GearInsight card.
 */
public final class GearInsightKeys {

    public static final String CATEGORY = "key.categories.gearinsight";

    public static final KeyMapping TOGGLE_TARGET = new KeyMapping(
            "key.gearinsight.toggle_target",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_G,
            CATEGORY
    );

    public static final KeyMapping TOGGLE_CARD = new KeyMapping(
            "key.gearinsight.toggle_card",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_H,
            CATEGORY
    );

    private GearInsightKeys() {
    }

    /**
     * Returns all GearInsight key mappings for registration by Fabric and NeoForge.
     *
     * @return Immutable list of key mappings.
     */
    public static List<KeyMapping> all() {
        return List.of(TOGGLE_TARGET, TOGGLE_CARD);
    }

    /**
     * Handles key presses inside container/inventory screens.
     *
     * @param keyCode  GLFW key code.
     * @param scanCode Platform scan code.
     * @return {@code true} if handled by GearInsight.
     */
    public static boolean handleContainerKeyPressed(int keyCode, int scanCode) {
        if (TOGGLE_TARGET.matches(keyCode, scanCode)) {
            GearInsightState.cycleTarget();
            return true;
        }
        if (TOGGLE_CARD.matches(keyCode, scanCode)) {
            GearInsightState.toggleCardEnabled();
            return true;
        }
        return false;
    }
}
