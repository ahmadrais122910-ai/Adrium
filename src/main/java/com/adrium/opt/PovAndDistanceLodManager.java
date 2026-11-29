package com.adrium.opt;

public class PovAndDistanceLodManager {
    private static volatile double camX = 0.0;
    private static volatile double camY = 0.0;
    private static volatile double camZ = 0.0;
    private static volatile float yaw = 0.0f;
    private static volatile float pitch = 0.0f;
    private static volatile int renderDistanceChunks = 8;

    public static void updateCamera(double x, double y, double z,
                                    float cameraYaw, float cameraPitch,
                                    int renderDistChunks) {
        camX = x;
        camY = y;
        camZ = z;
        yaw = cameraYaw;
        pitch = cameraPitch;
        renderDistanceChunks = Math.max(2, renderDistChunks);
    }

    public static double getEffectiveParticleDistance() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableParticleDistanceLimit) {
            return 32.0;
        }
        return IrisSodiumBridge.isShaderPackActive()
                ? cfg.shaderActiveMaxParticleDistance
                : cfg.maxParticleDistance;
    }

    public static double getEffectiveChunkRenderDistanceBlocks(int renderDist) {
        return Math.max(16.0, Math.max(2, renderDist) * 16.0);
    }

    public static boolean isWithinPov(double cX, double cY, double cZ,
                                      double lookX, double lookY, double lookZ,
                                      double targetX, double targetY, double targetZ) {
        return true;
    }

    public static boolean shouldRenderBlockEntity(double x, double y, double z) {
        return true;
    }

    public static boolean shouldRenderParticle(double cX, double cY, double cZ,
                                               double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableParticleDistanceLimit) {
            return true;
        }
        double dx = x - cX;
        double dy = y - cY;
        double dz = z - cZ;
        double maxDist = getEffectiveParticleDistance();
        return (dx * dx + dy * dy + dz * dz) <= (maxDist * maxDist);
    }

    public static boolean shouldRenderShadowCaster(double cX, double cY, double cZ,
                                                   double x, double y, double z) {
        return true;
    }
}
