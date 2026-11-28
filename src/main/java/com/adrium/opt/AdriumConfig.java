package com.adrium.opt;

public class AdriumConfig {
    public boolean enabled = true;

    // POV & Distance LOD (semakin jauh & di luar POV -> kualitas diturunkan bertahap)
    public boolean enablePovAndDistanceLod = true;
    public float farChunkRatio = 0.55f;          // Mulai 55% dari render distance dianggap area jauh
    public float behindPovCosThreshold = -0.20f; // Di belakang arah pandang kamera (> ~101 derajat)
    public double maxBlockEntityDistance = 36.0; // Block entity (peti/banner/sign) di luar jarak ini di-skip
    public double maxParticleDistance = 20.0;    // Partikel di luar jarak ini di-skip agar tidak memenuhi G-Buffer
    public double maxShadowCasterDistance = 24.0;// Batas jarak bayangan detail di Iris

    // Iris & Sodium tuning bridge
    public boolean enableIrisSodiumBridge = true;
    public int sodiumRenderAheadLimit = 2;       // Optimal untuk TBDR Adreno + MobileGlues

    // Adreno / MobileGlues GL state deduplication
    public boolean enableAdrenoStateCache = true;
}
