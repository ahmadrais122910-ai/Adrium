package com.adrium.opt;

import net.fabricmc.api.ClientModInitializer;

public class AdriumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AdriumConfigManager.load();
        IrisSodiumBridge.applyTuning();
    }
}
