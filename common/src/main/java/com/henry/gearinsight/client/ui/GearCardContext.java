package com.henry.gearinsight.client.ui;

import net.minecraft.world.item.ItemStack;

/**
 * Holds the active hovered {@link ItemStack} during a single client tooltip render pass.
 * Set on tooltip entry points and consumed once by {@code GuiGraphicsMixin}.
 */
public final class GearCardContext {

    private static ItemStack activeStack = ItemStack.EMPTY;

    private GearCardContext() {
    }

    /**
     * Records the {@link ItemStack} whose tooltip is currently being rendered.
     *
     * @param stack Hovered or target item stack.
     */
    public static void setActiveStack(ItemStack stack) {
        activeStack = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
    }

    /**
     * Returns and clears the currently active {@link ItemStack}.
     *
     * @return The active stack, or {@link ItemStack#EMPTY} if none is set.
     */
    public static ItemStack consumeActiveStack() {
        ItemStack stack = activeStack;
        activeStack = ItemStack.EMPTY;
        return stack;
    }

    /**
     * Clears any pending active stack reference.
     */
    public static void clear() {
        activeStack = ItemStack.EMPTY;
    }
}
