package com.henry.gearinsight;

import com.henry.gearinsight.client.GearInsightKeys;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

/**
 * Fabric client mod entrypoint for GearInsight.
 */
public class GearInsightFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GearInsightClient.init();
        GearInsightKeys.all().forEach(KeyBindingHelper::registerKeyBinding);
    }
}
