package com.adrium.opt;

public class PovAndDistanceLodManager {
    public enum QualityTier {
        HIGH,
        MEDIUM,
        LOW,
        CULLED
    }

    private static double camX, camY, camZ;
    private static double lookX, lookY, lookZ;
    private static double farDistSq = 64.0 * 64.0;

    public static void updateCamera(double x, double y, double z, float yawDeg, float pitchDeg, int renderDistanceChunks) {
        camX = x;
        camY = y;
        camZ = z;

        double yawRad = Math.toRadians(yawDeg);
        double pitchRad = Math.toRadians(pitchDeg);
        double cosPitch = Math.cos(pitchRad);

        lookX = -Math.sin(yawRad) * cosPitch;
        lookY = -Math.sin(pitchRad);
        lookZ = Math.cos(yawRad) * cosPitch;

        AdriumConfig cfg = AdriumConfigManager.get();
        double effectiveBlocks = Math.max(32.0, renderDistanceChunks * 16.0 * cfg.farChunkRatio);
        farDistSq = effectiveBlocks * effectiveBlocks;
    }

    public static QualityTier evaluate(double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) {
            return QualityTier.HIGH;
        }

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq < 1e-6) {
            return QualityTier.HIGH;
        }

        double invDist = 1.0 / Math.sqrt(distSq);
        double dot = (dx * lookX + dy * lookY + dz * lookZ) * invDist;

        // Di belakang POV kamera dan cukup jauh -> pangkas kualitas paling agresif
        if (dot < cfg.behindPovCosThreshold && distSq > 16.0 * 16.0) {
            return QualityTier.CULLED;
        }

        // Semakin jauh dari kamera -> kualitas turun bertingkat
        if (distSq > farDistSq) {
            return QualityTier.LOW;
        }

        if (dot < 0.25 || distSq > farDistSq * 0.5) {
            return QualityTier.MEDIUM;
        }

        return QualityTier.HIGH;
    }

    public static boolean shouldRenderBlockEntity(double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) return true;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        double maxSq = cfg.maxBlockEntityDistance * cfg.maxBlockEntityDistance;

        if (distSq > maxSq) return false;

        QualityTier tier = evaluate(x, y, z);
        return tier != QualityTier.CULLED && tier != QualityTier.LOW;
    }

    public static boolean shouldRenderParticle(double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) return true;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        double maxSq = cfg.maxParticleDistance * cfg.maxParticleDistance;

        if (distSq > maxSq) return false;
        return evaluate(x, y, z) == QualityTier.HIGH;
    }

    public static boolean shouldCastShadow(double x, double y, double z) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enablePovAndDistanceLod) return true;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        double maxSq = cfg.maxShadowCasterDistance * cfg.maxShadowCasterDistance;

        if (distSq > maxSq) return false;
        return evaluate(x, y, z) != QualityTier.CULLED;
    }
}
