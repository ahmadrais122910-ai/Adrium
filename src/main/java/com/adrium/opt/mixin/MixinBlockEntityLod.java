package com.adrium.opt.mixin;

import com.adrium.opt.PovAndDistanceLodManager;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public class MixinBlockEntityLod {
    @Inject(method = "tryExtractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
    private void adrium$cullFarBlockEntity(
            BlockEntity blockEntity,
            float partialTick,
            ModelFeatureRenderer.CrumblingOverlay crumblingOverlay,
            CallbackInfoReturnable<Object> cir) {
        if (blockEntity != null && blockEntity.getBlockPos() != null) {
            double x = blockEntity.getBlockPos().getX() + 0.5;
            double y = blockEntity.getBlockPos().getY() + 0.5;
            double z = blockEntity.getBlockPos().getZ() + 0.5;
            if (!PovAndDistanceLodManager.shouldRenderBlockEntity(x, y, z)) {
                cir.setReturnValue(null);
            }
        }
    }
}
