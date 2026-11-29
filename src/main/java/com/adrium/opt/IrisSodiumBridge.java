package com.adrium.opt;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class IrisSodiumBridge {
    private static volatile boolean shaderPackActive = false;
    private static volatile boolean shaderApiResolved = false;
    private static Object irisApiInstance;
    private static Method irisIsShaderPackInUseMethod;

    private static Integer savedRenderDistanceChunks = null;
    private static boolean appliedShaderRenderScale = false;
    private static int tickCounter = 0;
    private static Object lastLevelRef = null;

    public static void applyTuning() {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableIrisSodiumBridge) return;

        Path configDir = FabricLoader.getInstance().getConfigDir();
        tuneIrisProperties(configDir.resolve("iris.properties"), cfg.irisMaxShadowDistance);
        tuneSodiumOptions(configDir.resolve("sodium-options.json"), cfg.sodiumRenderAheadLimit);
        refreshShaderState();
    }

    public static void onClientTick(Minecraft mc) {
        if (mc == null) return;
        AdriumConfig cfg = AdriumConfigManager.get();

        Object currentLevel = mc.level;
        if (currentLevel != lastLevelRef) {
            boolean joining = currentLevel != null;
            lastLevelRef = currentLevel;
            onWorldJoinOrLeave(mc, joining);
        }

        if (!cfg.enabled) {
            restoreRenderDistanceIfNeeded(mc);
            return;
        }

        if (++tickCounter % 40 == 0) {
            refreshShaderState();
            applyShaderRenderDistanceScale(mc, cfg);
        }
    }

    public static void onWorldJoinOrLeave(Minecraft mc, boolean joining) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!joining) {
            restoreRenderDistanceIfNeeded(mc);
            if (cfg.enabled && cfg.cleanMemoryOnWorldChange) {
                System.gc();
            }
            return;
        }

        if (cfg.enabled && cfg.enableIrisSodiumBridge) {
            applyTuning();
            applyShaderRenderDistanceScale(mc, cfg);
        }
    }

    private static void applyShaderRenderDistanceScale(Minecraft mc, AdriumConfig cfg) {
        if (mc == null || mc.options == null) return;

        if (!cfg.enableShaderRenderDistanceScale || !shaderPackActive) {
            restoreRenderDistanceIfNeeded(mc);
            return;
        }

        try {
            int currentDist = mc.options.renderDistance().get();
            if (!appliedShaderRenderScale) {
                savedRenderDistanceChunks = currentDist;
                if (currentDist > cfg.shaderMaxRenderDistanceChunks) {
                    mc.options.renderDistance().set(cfg.shaderMaxRenderDistanceChunks);
                    appliedShaderRenderScale = true;
                }
            } else if (currentDist > cfg.shaderMaxRenderDistanceChunks) {
                mc.options.renderDistance().set(cfg.shaderMaxRenderDistanceChunks);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreRenderDistanceIfNeeded(Minecraft mc) {
        if (!appliedShaderRenderScale || savedRenderDistanceChunks == null) return;
        try {
            if (mc != null && mc.options != null) {
                mc.options.renderDistance().set(savedRenderDistanceChunks);
            }
        } catch (Throwable ignored) {
        } finally {
            savedRenderDistanceChunks = null;
            appliedShaderRenderScale = false;
        }
    }

    public static void refreshShaderState() {
        try {
            if (!shaderApiResolved) {
                Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                irisApiInstance = irisApiClass.getMethod("getInstance").invoke(null);
                if (irisApiInstance != null) {
                    irisIsShaderPackInUseMethod = irisApiInstance.getClass().getMethod("isShaderPackInUse");
                }
                shaderApiResolved = true;
            }
            if (irisApiInstance != null && irisIsShaderPackInUseMethod != null) {
                Object result = irisIsShaderPackInUseMethod.invoke(irisApiInstance);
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
            boolean changed = false;

            for (String line : lines) {
                if (line.startsWith("enableDebugOptions=")) {
                    if (!"enableDebugOptions=false".equals(line)) changed = true;
                    updated.add("enableDebugOptions=false");
                    setDebugFalse = true;
                } else if (line.startsWith("shadowDistance=")) {
                    String targetVal = "shadowDistance=" + maxShadowDistance;
                    try {
                        int current = Integer.parseInt(line.substring("shadowDistance=".length()).trim());
                        int next = Math.min(current, maxShadowDistance);
                        targetVal = "shadowDistance=" + next;
                    } catch (NumberFormatException ignored) {
                    }
                    if (!targetVal.equals(line)) changed = true;
                    updated.add(targetVal);
                    setShadowDist = true;
                } else {
                    updated.add(line);
                }
            }
            if (!setDebugFalse) {
                updated.add("enableDebugOptions=false");
                changed = true;
            }
            if (!setShadowDist) {
                updated.add("shadowDistance=" + maxShadowDistance);
                changed = true;
            }
            if (changed) {
                Files.write(irisProps, updated, StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {
        }
    }

    private static void tuneSodiumOptions(Path sodiumJson, int renderAheadLimit) {
        try {
            if (!Files.exists(sodiumJson)) return;
            String content = Files.readString(sodiumJson, StandardCharsets.UTF_8);
            String updated = content.replaceAll("\"cpu_render_ahead_limit\"\\s*:\\s*\\d+",
                    "\"cpu_render_ahead_limit\": " + renderAheadLimit);
            if (!updated.equals(content)) {
                Files.writeString(sodiumJson, updated, StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {
        }
    }
}
