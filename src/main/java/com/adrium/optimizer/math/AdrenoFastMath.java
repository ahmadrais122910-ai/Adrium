package com.adrium.optimizer.math;

public final class AdrenoFastMath {
    private static final int SIN_BITS = 12;
    private static final int SIN_MASK = ~(-1 << SIN_BITS);
    private static final int SIN_COUNT = SIN_MASK + 1;
    private static final float RAD_FULL = (float) (Math.PI * 2.0);
    private static final float RAD_TO_INDEX = SIN_COUNT / RAD_FULL;
    private static final float[] SIN_TABLE = new float[SIN_COUNT];

    static {
        for (int i = 0; i < SIN_COUNT; i++) {
            SIN_TABLE[i] = (float) Math.sin((i + 0.5f) / SIN_COUNT * RAD_FULL);
        }
        // Koreksi nilai kardinal agar tidak terjadi drift pada sudut 0, 90, 180, 270 derajat
        for (int i = 0; i < 360; i += 90) {
            SIN_TABLE[(int) (i * (SIN_COUNT / 360.0f)) & SIN_MASK] = (float) Math.sin(Math.toRadians(i));
        }
    }

    public static float sin(float rad) {
        return SIN_TABLE[(int) (rad * RAD_TO_INDEX) & SIN_MASK];
    }

    public static float cos(float rad) {
        return SIN_TABLE[(int) (rad * RAD_TO_INDEX + (SIN_COUNT / 4)) & SIN_MASK];
    }
}
