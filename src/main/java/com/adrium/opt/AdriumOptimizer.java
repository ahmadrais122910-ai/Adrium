package com.adrium.opt;

public class AdriumOptimizer {
    public static double getEffectiveCullingDistance() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) {
            return cfg.maxBlockEntityDistance;
        }
        return cfg.maxBlockEntityDistance;
    }

    public static boolean shouldSkipEntityOrParticle(double x, double y, double z, boolean isParticle) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) {
            return false;
        }
        if (isParticle) {
            return !PovAndDistanceLodManager.shouldRenderParticle(x, y, z);
        }
        return !PovAndDistanceLodManager.shouldRenderBlockEntity(x, y, z);
    }

    public static boolean isAdrenoCacheEnabled() {
        AdriumConfig cfg = AdriumConfigManager.get();
        return cfg.enabled && cfg.enableAdrenoStateCache;
    }
}
