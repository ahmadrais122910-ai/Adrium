package com.adrium.opt;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class AdriumConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("adrium.json");

    private static AdriumConfig config = new AdriumConfig();

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                    AdriumConfig loaded = GSON.fromJson(reader, AdriumConfig.class);
                    if (loaded != null) {
                        config = loaded;
                    }
                }
            }
            sanitize();
            save();
        } catch (Exception ignored) {
            config = new AdriumConfig();
            sanitize();
        }
    }

    public static void sanitize() {
        if (config.maxParticleDistance < 2.0) config.maxParticleDistance = 2.0;
        if (config.maxParticleDistance > 64.0) config.maxParticleDistance = 64.0;

        if (config.shaderActiveMaxParticleDistance < 1.0) config.shaderActiveMaxParticleDistance = 1.0;
        if (config.shaderActiveMaxParticleDistance > config.maxParticleDistance) {
            config.shaderActiveMaxParticleDistance = config.maxParticleDistance;
        }

        if (config.irisMaxShadowDistance < 8) config.irisMaxShadowDistance = 8;
        if (config.irisMaxShadowDistance > 256) config.irisMaxShadowDistance = 256;

        if (config.sodiumRenderAheadLimit < 0) config.sodiumRenderAheadLimit = 0;
        if (config.sodiumRenderAheadLimit > 9) config.sodiumRenderAheadLimit = 9;

        if (config.shaderMaxRenderDistanceChunks < 4) config.shaderMaxRenderDistanceChunks = 4;
        if (config.shaderMaxRenderDistanceChunks > 32) config.shaderMaxRenderDistanceChunks = 32;
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception ignored) {
        }
    }

    public static AdriumConfig get() {
        return config;
    }
}
