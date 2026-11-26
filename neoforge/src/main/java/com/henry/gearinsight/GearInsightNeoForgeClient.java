package com.henry.gearinsight;

import com.henry.gearinsight.client.GearInsightKeys;
import com.henry.gearinsight.client.ui.GearCardContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * NeoForge client mod entrypoint for GearInsight.
 */
@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class GearInsightNeoForgeClient {

    /**
     * Initializes shared client logic, registers keybindings, and tracks active tooltip item stacks on NeoForge.
     *
     * @param eventBus Mod-specific event bus provided by NeoForge.
     */
    public GearInsightNeoForgeClient(IEventBus eventBus) {
        GearInsightClient.init();
        eventBus.addListener((RegisterKeyMappingsEvent event) -> GearInsightKeys.all().forEach(event::register));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, (RenderTooltipEvent.Pre event) -> {
            if (event.isCanceled() || event.getItemStack().isEmpty()) {
                GearCardContext.clear();
            } else {
                GearCardContext.setActiveStack(event.getItemStack());
            }
        });
    }
}
