package com.adrium.optimizer;

import com.adrium.optimizer.gpu.AdrenoDetector;
import net.fabricmc.api.ClientModInitializer;

public class AdriumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AdrenoDetector.detect();
    }
}
