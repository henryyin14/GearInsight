package com.henry.gearinsight;

import com.henry.gearinsight.client.ui.GearCardContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NeoForge client mod entrypoint for GearInsight.
 */
@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class GearInsightNeoForgeClient {

    /**
     * Initializes shared client logic and tracks active tooltip item stacks on NeoForge.
     *
     * @param eventBus Mod-specific event bus provided by NeoForge.
     */
    public GearInsightNeoForgeClient(IEventBus eventBus) {
        GearInsightClient.init();
        NeoForge.EVENT_BUS.addListener((RenderTooltipEvent.Pre event) -> {
            if (!event.getItemStack().isEmpty()) {
                GearCardContext.setActiveStack(event.getItemStack());
            }
        });
    }
}
