package com.adrium.opt;

public class AdriumOptimizer {
    public static double getEffectiveBlockEntityDistance() {
        AdriumConfig cfg = AdriumConfigManager.get();
        return cfg.enabled ? cfg.maxParticleDistance : 64.0;
    }

    public static double getEffectiveParticleDistance() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableParticleDistanceLimit) {
            return 32.0;
        }
        return cfg.maxParticleDistance;
    }

    public static boolean isAdrenoStateCacheEnabled() {
        return false;
    }
}
