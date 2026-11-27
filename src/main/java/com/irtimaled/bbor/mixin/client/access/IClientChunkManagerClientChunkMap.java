package com.irtimaled.bbor.mixin.client.access;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.world.level.chunk.LevelChunk;

@Mixin(ClientChunkCache.Storage.class)
public interface IClientChunkManagerClientChunkMap {

    @Accessor
    AtomicReferenceArray<LevelChunk> getChunks();

}
