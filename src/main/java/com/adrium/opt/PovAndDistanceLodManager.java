package com.adrium.opt;

public class PovAndDistanceLodManager {
    public static double getEffectiveChunkRenderDistanceBlocks(int renderDistanceChunks) {
        return Math.max(16.0, renderDistanceChunks * 16.0);
    }

    public static boolean isWithinPov(double camX, double camY, double camZ,
                                      double lookX, double lookY, double lookZ,
                                      double targetX, double targetY, double targetZ) {
        return true;
    }

    public static boolean shouldRenderBlockEntity(double x, double y, double z) {
        return true;
    }

    public static boolean shouldRenderParticle(double camX, double camY, double camZ,
                                               double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableParticleDistanceLimit) {
            return true;
        }
        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double maxDist = cfg.maxParticleDistance;
        return (dx * dx + dy * dy + dz * dz) <= (maxDist * maxDist);
    }

    public static boolean shouldRenderShadowCaster(double camX, double camY, double camZ,
                                                   double x, double y, double z) {
        return true;
    }
}
