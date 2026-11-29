package com.adrium.opt.mixin;

import com.mojang.blaze3d.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlStateManager.class)
public class MixinAdrenoGlState {
    @Inject(method = "_glUseProgram", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adrium$skipRedundantUseProgram(int program, CallbackInfo ci) {
        // Dinonaktifkan agar tidak tumpang tindih dengan state/pipeline Sodium & Iris
    }

    @Inject(method = "_depthMask", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adrium$skipRedundantDepthMask(boolean flag, CallbackInfo ci) {
        // Dinonaktifkan agar tidak tumpang tindih dengan state/pipeline Sodium & Iris
    }
}
