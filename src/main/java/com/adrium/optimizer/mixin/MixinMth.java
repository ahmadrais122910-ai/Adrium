package com.adrium.optimizer.mixin;

import com.adrium.optimizer.math.AdrenoFastMath;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Mth.class)
public class MixinMth {

    /**
     * @author Adrium
     * @reason Menggunakan L1-cache lookup table (Minecraft 26.1.1 menggunakan parameter double)
     */
    @Overwrite
    public static float sin(double value) {
        return AdrenoFastMath.sin((float) value);
    }

    /**
     * @author Adrium
     * @reason Menggunakan L1-cache lookup table (Minecraft 26.1.1 menggunakan parameter double)
     */
    @Overwrite
    public static float cos(double value) {
        return AdrenoFastMath.cos((float) value);
    }
}
