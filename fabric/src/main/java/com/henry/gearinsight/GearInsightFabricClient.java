package com.henry.gearinsight;

import net.fabricmc.api.ClientModInitializer;

/**
 * Fabric client mod entrypoint for GearInsight.
 */
public class GearInsightFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GearInsightClient.init();
    }
}
