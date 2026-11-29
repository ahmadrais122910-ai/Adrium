package com.adrium.opt.mixin;

import com.adrium.opt.IrisSodiumBridge;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinAdriumMinecraft {
    @Inject(method = "tick", at = @At("TAIL"), require = 0)
    private void adrium$onClientTick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        IrisSodiumBridge.onClientTick(mc);
    }

    @Inject(method = "clearClientLevel", at = @At("HEAD"), require = 0)
    private void adrium$onClearLevel(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        IrisSodiumBridge.onWorldJoinOrLeave(mc, false);
    }
}
