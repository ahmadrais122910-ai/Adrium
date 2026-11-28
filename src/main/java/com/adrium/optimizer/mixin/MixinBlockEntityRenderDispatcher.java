package com.adrium.optimizer.mixin;

import com.adrium.optimizer.gpu.AdrenoDetector;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class MixinBlockEntityRenderDispatcher {

    private static final double MAX_DIST_SQ = 1296.0; // 36 blok

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void onRenderBlockEntity(
            E blockEntity, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, CallbackInfo ci) {
        
        if (!AdrenoDetector.isAdrenoActive()) return;

        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity != null) {
            if (blockEntity.getBlockPos().distToCenterSqr(cameraEntity.getX(), cameraEntity.getY(), cameraEntity.getZ()) > MAX_DIST_SQ) {
                ci.cancel();
            }
        }
    }
}
