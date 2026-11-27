package com.irtimaled.bbor.mixin.client.settings;

import com.irtimaled.bbor.client.keyboard.KeyListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Set;
import net.minecraft.client.KeyMapping;

@Mixin(KeyMapping.class)
public class MixinKeyBinding {

    @Shadow @Final private static Set<String> CATEGORIES;

    static {
        CATEGORIES.add(KeyListener.Category);
    }
}
