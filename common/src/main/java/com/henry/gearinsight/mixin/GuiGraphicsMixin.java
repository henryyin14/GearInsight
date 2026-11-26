package com.henry.gearinsight.mixin;

import com.henry.gearinsight.client.ui.GearCardContext;
import com.henry.gearinsight.client.ui.GearCardRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Hooks vanilla tooltip rendering to draw the GearInsight RPG comparison side card
 * cleanly beside item tooltips on both Fabric and NeoForge.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"))
    private void gearinsight$beforeItemTooltip(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        GearCardContext.setActiveStack(stack);
    }

    @Inject(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("RETURN"))
    private void gearinsight$afterItemTooltip(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        GearCardContext.clear();
    }

    @Inject(
            method = "renderTooltipInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;)V",
            at = @At("TAIL")
    )
    private void gearinsight$afterRenderTooltipInternal(
            Font font,
            List<ClientTooltipComponent> components,
            int mouseX,
            int mouseY,
            ClientTooltipPositioner positioner,
            CallbackInfo ci
    ) {
        ItemStack activeStack = GearCardContext.consumeActiveStack();
        try {
            if (activeStack.isEmpty() || components == null || components.isEmpty()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null) {
                return;
            }

            GuiGraphics self = (GuiGraphics) (Object) this;
            int width = 0;
            int height = components.size() == 1 ? -2 : 0;
            for (ClientTooltipComponent component : components) {
                width = Math.max(width, component.getWidth(font));
                height += component.getHeight();
            }

            Vector2ic pos = positioner.positionTooltip(self.guiWidth(), self.guiHeight(), mouseX, mouseY, width, height);
            GearCardRenderer.renderSideCard(
                    self,
                    font,
                    activeStack,
                    mc.player,
                    pos.x(),
                    pos.y(),
                    width,
                    height
            );
        } catch (Throwable t) {
            GearCardRenderer.logRenderFailureOnce(t);
        } finally {
            GearCardContext.clear();
        }
    }
}
