package com.adrium.opt;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IrisSodiumBridge {
    public static void applyTuning() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableIrisSodiumBridge) return;

        Path configDir = FabricLoader.getInstance().getConfigDir();
        tuneIrisProperties(configDir.resolve("iris.properties"));
        tuneSodiumOptions(configDir.resolve("sodium-options.json"), cfg.sodiumRenderAheadLimit);
    }

    private static void tuneIrisProperties(Path irisProps) {
        try {
            if (!Files.exists(irisProps)) return;
            List<String> lines = Files.readAllLines(irisProps, StandardCharsets.UTF_8);
            List<String> updated = new ArrayList<>();
            boolean setDebugFalse = false;

            for (String line : lines) {
                if (line.startsWith("enableDebugOptions=")) {
                    updated.add("enableDebugOptions=false");
                    setDebugFalse = true;
                } else {
                    updated.add(line);
                }
            }
            if (!setDebugFalse) {
                updated.add("enableDebugOptions=false");
            }
            Files.write(irisProps, updated, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private static void tuneSodiumOptions(Path sodiumJson, int renderAheadLimit) {
        try {
            if (!Files.exists(sodiumJson)) return;
            String content = Files.readString(sodiumJson, StandardCharsets.UTF_8);
            content = content.replaceAll("\"cpu_render_ahead_limit\"\\s*:\\s*\\d+",
                    "\"cpu_render_ahead_limit\": " + renderAheadLimit);
            Files.writeString(sodiumJson, content, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}
