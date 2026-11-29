package com.adrium.opt;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IrisSodiumBridge {
    private static volatile boolean shaderPackActive = false;
    private static volatile boolean shaderStateChecked = false;
    private static Method irisIsShaderPackInUseMethod;

    public static void applyTuning() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableIrisSodiumBridge) return;

        Path configDir = FabricLoader.getInstance().getConfigDir();
        tuneIrisProperties(configDir.resolve("iris.properties"), cfg.irisMaxShadowDistance);
        tuneSodiumOptions(configDir.resolve("sodium-options.json"), cfg.sodiumRenderAheadLimit);
        refreshShaderState();
    }

    public static void refreshShaderState() {
        try {
            if (!shaderStateChecked) {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object apiInstance = irisApiClass.getMethod("getInstance").invoke(null);
                irisIsShaderPackInUseMethod = apiInstance.getClass().getMethod("isShaderPackInUse");
                shaderStateChecked = true;
            }
            if (irisIsShaderPackInUseMethod != null) {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object apiInstance = irisApiClass.getMethod("getInstance").invoke(null);
                Object result = irisIsShaderPackInUseMethod.invoke(apiInstance);
                shaderPackActive = (result instanceof Boolean) && (Boolean) result;
            }
        } catch (Throwable ignored) {
            shaderPackActive = false;
        }
    }

    public static boolean isShaderPackActive() {
        return shaderPackActive;
    }

    private static void tuneIrisProperties(Path irisProps, int maxShadowDistance) {
        try {
            if (!Files.exists(irisProps)) return;
            List<String> lines = Files.readAllLines(irisProps, StandardCharsets.UTF_8);
            List<String> updated = new ArrayList<>();
            boolean setDebugFalse = false;
            boolean setShadowDist = false;

            for (String line : lines) {
                if (line.startsWith("enableDebugOptions=")) {
                    updated.add("enableDebugOptions=false");
                    setDebugFalse = true;
                } else if (line.startsWith("shadowDistance=")) {
                    try {
                        int current = Integer.parseInt(line.substring("shadowDistance=".length()).trim());
                        updated.add("shadowDistance=" + Math.min(current, maxShadowDistance));
                    } catch (NumberFormatException e) {
                        updated.add("shadowDistance=" + maxShadowDistance);
                    }
                    setShadowDist = true;
                } else {
                    updated.add(line);
                }
            }
            if (!setDebugFalse) {
                updated.add("enableDebugOptions=false");
            }
            if (!setShadowDist) {
                updated.add("shadowDistance=" + maxShadowDistance);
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
