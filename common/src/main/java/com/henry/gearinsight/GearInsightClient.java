package com.henry.gearinsight;

import com.henry.gearinsight.platform.Services;

/**
 * Shared client-side entrypoint invoked by both Fabric and NeoForge initializers.
 */
public final class GearInsightClient {

    private GearInsightClient() {
    }

    public static void init() {
        Constants.LOG.info(
                "{} initialized on {} ({} environment).",
                Constants.MOD_NAME,
                Services.PLATFORM.getPlatformName(),
                Services.PLATFORM.getEnvironmentName()
        );
    }
}
