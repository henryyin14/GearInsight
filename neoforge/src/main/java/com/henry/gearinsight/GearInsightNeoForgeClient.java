package com.henry.gearinsight;

import com.henry.gearinsight.client.GearTooltipHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * NeoForge client mod entrypoint for GearInsight.
 */
@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class GearInsightNeoForgeClient {

    /**
     * Initializes shared client logic and registers the NeoForge tooltip listener.
     *
     * @param eventBus Mod-specific event bus provided by NeoForge.
     */
    public GearInsightNeoForgeClient(IEventBus eventBus) {
        GearInsightClient.init();
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) ->
                GearTooltipHandler.appendTooltip(event.getItemStack(), event.getEntity(), event.getToolTip())
        );
    }
}
