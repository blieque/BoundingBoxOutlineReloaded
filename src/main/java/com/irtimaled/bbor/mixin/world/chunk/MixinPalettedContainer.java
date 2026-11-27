package com.irtimaled.bbor.mixin.world.chunk;

import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(PalettedContainer.class)
public class MixinPalettedContainer {

    /**
     * @author ishland
     * @reason removes locking
     */
    @Overwrite
    public void acquire() {
        // no-op
    }

    /**
     * @author ishland
     * @reason removes locking
     */
    @Overwrite
    public void release() {
        // no-op
    }

}
