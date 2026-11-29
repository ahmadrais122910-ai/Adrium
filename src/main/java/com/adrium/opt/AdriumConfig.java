package com.adrium.opt;

public class AdriumConfig {
    public boolean enabled = true;

    // Batas partikel jauh untuk mengurangi overdraw saat shader aktif
    public boolean enableParticleDistanceLimit = true;
    public double maxParticleDistance = 14.0;

    // Penyelarasan otomatis konfigurasi Iris & Sodium
    public boolean enableIrisSodiumBridge = true;
    public int irisMaxShadowDistance = 64;
    public int sodiumRenderAheadLimit = 2;
}
