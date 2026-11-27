package com.irtimaled.bbor.mixin.access;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import net.minecraft.client.KeyMapping;

@Mixin(KeyMapping.class)
public interface IKeyBinding {

    @Accessor
    static Map<String, Integer> getCATEGORY_SORT_ORDER() {
        throw new AbstractMethodError();
    }

}
