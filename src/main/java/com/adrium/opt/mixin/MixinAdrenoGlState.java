package com.adrium.opt.mixin;

import com.adrium.opt.AdriumConfigManager;
import com.mojang.blaze3d.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GlStateManager.class, remap = false)
public class MixinAdrenoGlState {
    @Unique
    private static int adrium$lastProgram = -1;

    @Unique
    private static boolean adrium$lastDepthMaskValid = false;

    @Unique
    private static boolean adrium$lastDepthMask = true;

    @Inject(method = "_glUseProgram", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adrium$dedupProgram(int program, CallbackInfo ci) {
        if (!AdriumConfigManager.get().enableAdrenoStateCache) return;
        if (program > 0 && program == adrium$lastProgram) {
            ci.cancel();
            return;
        }
        adrium$lastProgram = program;
    }

    @Inject(method = "_depthMask", at = @At("HEAD"), cancellable = true, require = 0)
    private static void adrium$dedupDepthMask(boolean flag, CallbackInfo ci) {
        if (!AdriumConfigManager.get().enableAdrenoStateCache) return;
        if (adrium$lastDepthMaskValid && flag == adrium$lastDepthMask) {
            ci.cancel();
            return;
        }
        adrium$lastDepthMask = flag;
        adrium$lastDepthMaskValid = true;
    }
}
