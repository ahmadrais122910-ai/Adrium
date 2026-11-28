package com.adrium.opt.mixin;

import com.adrium.opt.PovAndDistanceLodManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class MixinCameraLodUpdater {
    @Inject(method = "setup", at = @At("TAIL"))
    private void adrium$afterCameraSetup(CallbackInfo ci) {
        Camera cam = (Camera) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        int rd = (mc.options != null) ? mc.options.renderDistance().get() : 12;
        PovAndDistanceLodManager.updateCamera(
                cam.position().x,
                cam.position().y,
                cam.position().z,
                cam.yRot(),
                cam.xRot(),
                rd
        );
    }
}
