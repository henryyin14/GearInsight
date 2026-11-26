package com.henry.gearinsight;

import net.fabricmc.api.ClientModInitializer;

public class GearInsightFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GearInsightClient.init();
    }
}
