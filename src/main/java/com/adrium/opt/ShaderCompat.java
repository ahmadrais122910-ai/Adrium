package com.adrium.opt;

public final class ShaderCompat {
    private static boolean checked = false;
    private static boolean available = false;
    private static Object irisApiInstance = null;
    private static java.lang.reflect.Method isShaderPackInUseMethod = null;

    private ShaderCompat() {
    }

    public static boolean isShaderActive() {
        if (!checked) {
            initReflection();
            checked = true;
        }

        if (!available || irisApiInstance == null || isShaderPackInUseMethod == null) {
            return false;
        }

        try {
            Object result = isShaderPackInUseMethod.invoke(irisApiInstance);
            return result instanceof Boolean b && b;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void initReflection() {
        try {
            Class<?> irisApiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            java.lang.reflect.Method getInstanceMethod = irisApiClass.getMethod("getInstance");
            irisApiInstance = getInstanceMethod.invoke(null);
            if (irisApiInstance != null) {
                isShaderPackInUseMethod = irisApiClass.getMethod("isShaderPackInUse");
                available = true;
            }
        } catch (Throwable ignored) {
            available = false;
        }
    }
}
