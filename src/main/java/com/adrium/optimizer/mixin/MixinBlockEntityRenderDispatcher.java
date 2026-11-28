package com.adrium.optimizer.mixin;

import com.adrium.optimizer.gpu.AdrenoDetector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class MixinBlockEntityRenderDispatcher {

    @Shadow
    public Camera camera;

    private static final double MAX_DIST_SQ = 1296.0; // 36 blok

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void onRenderBlockEntity(
            E blockEntity, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, CallbackInfo ci) {
        
        if (!AdrenoDetector.isAdrenoActive() || this.camera == null) return;

        Vec3 camPos = this.camera.getPosition();
        if (blockEntity.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) > MAX_DIST_SQ) {
            ci.cancel();
        }
    }
}
