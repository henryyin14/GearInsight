package com.henry.gearinsight;

import com.henry.gearinsight.client.GearTooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;

/**
 * Fabric client mod entrypoint for GearInsight.
 */
public class GearInsightFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GearInsightClient.init();
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) ->
                GearTooltipHandler.appendTooltip(stack, Minecraft.getInstance().player, lines)
        );
    }
}
