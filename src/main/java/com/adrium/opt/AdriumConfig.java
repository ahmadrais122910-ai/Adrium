package com.adrium.opt;

public class AdriumConfig {
    public boolean enabled = true;

    // 1. Particle LOD (normal & saat shader aktif)
    public boolean enableParticleDistanceLimit = true;
    public double maxParticleDistance = 12.0;
    public double shaderActiveMaxParticleDistance = 6.0;

    // 2. Iris & Sodium Bridge + Adaptive Shader Scaling
    public boolean enableIrisSodiumBridge = true;
    public int irisMaxShadowDistance = 32;
    public int sodiumRenderAheadLimit = 2;

    // Menurunkan render distance sementara saat shader aktif agar fillrate/VRAM Adreno tidak jebol
    public boolean enableShaderRenderDistanceScale = true;
    public int shaderMaxRenderDistanceChunks = 8;

    // 3. Pembersihan memori saat pindah world / keluar world (mengurangi stutter lintas sesi)
    public boolean cleanMemoryOnWorldChange = true;
}
