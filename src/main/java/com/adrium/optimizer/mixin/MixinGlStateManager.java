package com.adrium.optimizer.mixin;

import com.adrium.optimizer.gpu.AdrenoDetector;
import com.mojang.blaze3d.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GlStateManager.class, remap = false)
public class MixinGlStateManager {

    @Unique
    private static int adrium$lastBoundProgram = -1;

    @Unique
    private static boolean adrium$lastDepthMask = true;

    @Inject(method = "_glUseProgram", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onUseProgram(int program, CallbackInfo ci) {
        if (!AdrenoDetector.isAdrenoActive()) return;
        if (program == adrium$lastBoundProgram) {
            ci.cancel();
        } else {
            adrium$lastBoundProgram = program;
        }
    }

    @Inject(method = "_depthMask", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onDepthMask(boolean flag, CallbackInfo ci) {
        if (!AdrenoDetector.isAdrenoActive()) return;
        if (flag == adrium$lastDepthMask) {
            ci.cancel();
        } else {
            adrium$lastDepthMask = flag;
        }
    }
}
