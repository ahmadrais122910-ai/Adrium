package com.adrium.opt;

public class AdriumConfig {
    public boolean enabled = true;

    // Batas partikel normal & saat shader aktif (lebih ketat agar fillrate GPU tidak terbuang)
    public boolean enableParticleDistanceLimit = true;
    public double maxParticleDistance = 14.0;
    public double shaderActiveMaxParticleDistance = 8.0;

    // Penyelarasan otomatis konfigurasi Iris & Sodium
    public boolean enableIrisSodiumBridge = true;
    public int irisMaxShadowDistance = 48;
    public int sodiumRenderAheadLimit = 2;
}
