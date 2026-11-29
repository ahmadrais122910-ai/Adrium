package com.adrium.opt.mixin;

import com.adrium.opt.AdriumConfig;
import com.adrium.opt.AdriumConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class MixinParticleLod {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true, require = 0)
    private void adrium$limitFarParticle(Particle particle, CallbackInfo ci) {
        AdriumConfig cfg = AdriumConfigManager.get();
        if (!cfg.enabled || !cfg.enableParticleDistanceLimit) return;
        if (particle == null || particle.getBoundingBox() == null) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null || mc.gameRenderer.getMainCamera() == null) return;

        var camPos = mc.gameRenderer.getMainCamera().position();
        var center = particle.getBoundingBox().getCenter();
        double dx = center.x - camPos.x;
        double dy = center.y - camPos.y;
        double dz = center.z - camPos.z;
        double maxDist = cfg.maxParticleDistance;

        if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
