package com.adrium.optimizer.gpu;

import org.lwjgl.opengl.GL;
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
            // Pastikan konteks OpenGL sudah aktif sebelum membaca GL_RENDERER
            if (GL.getCapabilities() == null) return;

            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            if (renderer != null && !renderer.isEmpty() && renderer.length() > 3) {
                String lower = renderer.toLowerCase();
                isAdreno = lower.contains("adreno") || lower.contains("turnip") || lower.contains("freedreno");
                detected = true;
                LOGGER.info("[Adrium] GPU Renderer Valid: {} | Profil Adreno Aktif: {}", renderer, isAdreno);
            }
        } catch (Exception ignored) {
            // Tunggu hingga frame render berikutnya jika konteks GL belum siap
        }
    }

    public static boolean isAdrenoActive() {
        if (!detected) detect();
        return isAdreno;
    }
}
