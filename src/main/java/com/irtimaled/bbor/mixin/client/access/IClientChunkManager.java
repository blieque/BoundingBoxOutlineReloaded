package com.irtimaled.bbor.mixin.client.access;

import net.minecraft.client.multiplayer.ClientChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientChunkCache.class)
public interface IClientChunkManager {

    @Accessor
    ClientChunkCache.Storage getStorage();

}
