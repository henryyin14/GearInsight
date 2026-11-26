package com.henry.gearinsight.mixin;

import com.henry.gearinsight.client.GearInsightKeys;
import com.henry.gearinsight.client.ui.GearCardContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Captures the hovered slot {@link net.minecraft.world.item.ItemStack} when container screens
 * render item tooltips and handles GearInsight hotkeys while inspecting items.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    @Shadow
    protected Slot hoveredSlot;

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At("HEAD"))
    private void gearinsight$beforeRenderTooltip(GuiGraphics guiGraphics, int x, int y, CallbackInfo ci) {
        if (this.menu != null && this.menu.getCarried().isEmpty()
                && this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            GearCardContext.setActiveStack(this.hoveredSlot.getItem());
        }
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V", at = @At("RETURN"))
    private void gearinsight$afterRenderTooltip(GuiGraphics guiGraphics, int x, int y, CallbackInfo ci) {
        GearCardContext.clear();
    }

    @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true)
    private void gearinsight$onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        Screen self = (Screen) (Object) this;
        if (self.getFocused() instanceof EditBox box && box.canConsumeInput()) {
            return;
        }
        if (GearInsightKeys.handleContainerKeyPressed(keyCode, scanCode)) {
            cir.setReturnValue(true);
        }
    }
}
