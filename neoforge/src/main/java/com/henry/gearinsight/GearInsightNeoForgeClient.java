package com.henry.gearinsight;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class GearInsightNeoForgeClient {

    public GearInsightNeoForgeClient(IEventBus eventBus) {
        GearInsightClient.init();
    }
}
