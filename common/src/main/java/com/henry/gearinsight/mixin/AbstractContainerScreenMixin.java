package com.henry.gearinsight.mixin;

import com.henry.gearinsight.client.ui.GearCardContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captures the hovered slot {@link net.minecraft.world.item.ItemStack} when container screens
 * render item tooltips on Fabric and NeoForge.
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
}
