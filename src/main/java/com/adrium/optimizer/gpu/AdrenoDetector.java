package com.adrium.optimizer.gpu;

import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AdrenoDetector {
    private static final Logger LOGGER = LoggerFactory.getLogger("Adrium");
    private static boolean detected = false;
    private static boolean isAdreno = false;

    public static void detect() {
        if (detected) return;
        try {
            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            if (renderer != null) {
                String lower = renderer.toLowerCase();
                isAdreno = lower.contains("adreno") || lower.contains("turnip") || lower.contains("freedreno");
                LOGGER.info("[Adrium] GPU Renderer: {} | Profil Adreno Aktif: {}", renderer, isAdreno);
            }
            detected = true;
        } catch (Exception e) {
            isAdreno = true;
            detected = true;
        }
    }

    public static boolean isAdrenoActive() {
        if (!detected) detect();
        return isAdreno;
    }
}
