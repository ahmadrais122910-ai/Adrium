package com.adrium.opt;

public final class AdriumOptimizer {
    private static long lastFrameDurationNanos = 0L;

    private AdriumOptimizer() {
    }

    public static void recordFrameDuration(long durationNanos) {
        if (durationNanos >= 0L) {
            lastFrameDurationNanos = durationNanos;
        }
    }

    public static long getLastFrameDurationNanos() {
        return lastFrameDurationNanos;
    }

    public static int getEffectiveCullingDistance() {
        AdriumConfig cfg = AdriumConfigManager.get();
        cfg.sanitize();

        if (!cfg.entityParticleCulling) {
            return cfg.cullingDistance;
        }

        if (cfg.shaderLoadGuard && ShaderCompat.isShaderActive()) {
            return Math.min(cfg.cullingDistance, cfg.shaderCullingDistance);
        }

        return cfg.cullingDistance;
    }

    public static boolean isWithinDistanceSq(double dx, double dy, double dz, double maxDistance) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.entityParticleCulling && cfg.zeroAllocationHotPath) {
            return true;
        }
        double limit = Math.max(1.0, maxDistance);
        double distSq = (dx * dx) + (dy * dy) + (dz * dz);
        return distSq <= (limit * limit);
    }

    public static boolean shouldThrottleNonCritical(long budgetNanos) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.frameBudgetGuard) {
            return false;
        }
        return lastFrameDurationNanos > budgetNanos;
    }
}
