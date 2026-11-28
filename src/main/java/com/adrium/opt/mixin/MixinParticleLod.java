package com.adrium.opt.mixin;

import com.adrium.opt.PovAndDistanceLodManager;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class MixinParticleLod {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void adrium$cullFarParticle(Particle particle, CallbackInfo ci) {
        if (particle != null && particle.getBoundingBox() != null) {
            var center = particle.getBoundingBox().getCenter();
            if (!PovAndDistanceLodManager.shouldRenderParticle(center.x, center.y, center.z)) {
                ci.cancel();
            }
        }
    }
}
