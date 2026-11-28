package com.adrium.optimizer.mixin;

import com.adrium.optimizer.math.AdrenoFastMath;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Mth.class)
public class MixinMth {

    /**
     * @author Adrium
     * @reason Menggunakan L1-cache lookup table untuk mengurangi beban ALU CPU pada Adreno/ARM64
     */
    @Overwrite
    public static float sin(float value) {
        return AdrenoFastMath.sin(value);
    }

    /**
     * @author Adrium
     * @reason Menggunakan L1-cache lookup table untuk mengurangi beban ALU CPU pada Adreno/ARM64
     */
    @Overwrite
    public static float cos(float value) {
        return AdrenoFastMath.cos(value);
    }
}
