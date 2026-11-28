package com.adrium.optimizer.mixin;

import com.adrium.optimizer.gpu.AdrenoDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public class MixinBlockEntityRenderDispatcher {

    private static final double MAX_DIST_SQ = 1296.0; // 36 blok

    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity, S extends BlockEntityRenderState> void onExtractBlockEntityState(
            E blockEntity, float partialTick, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
            CallbackInfoReturnable<S> cir) {
        
        if (!AdrenoDetector.isAdrenoActive()) return;

        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity != null) {
            if (blockEntity.getBlockPos().distToCenterSqr(cameraEntity.getX(), cameraEntity.getY(), cameraEntity.getZ()) > MAX_DIST_SQ) {
                cir.setReturnValue(null);
            }
        }
    }
}
