package com.adrium.optimizer.mixin;

import com.adrium.optimizer.gpu.AdrenoDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class MixinParticleManager {

    private static final double PARTICLE_CULL_DIST_SQ = 576.0; // 24 blok

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void onAddParticle(Particle particle, CallbackInfo ci) {
        if (!AdrenoDetector.isAdrenoActive()) return;

        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity != null) {
            Vec3 center = particle.getBoundingBox().getCenter();
            double dx = center.x - cameraEntity.getX();
            double dy = center.y - cameraEntity.getY();
            double dz = center.z - cameraEntity.getZ();

            if ((dx * dx + dy * dy + dz * dz) > PARTICLE_CULL_DIST_SQ) {
                ci.cancel();
            }
        }
    }
}
