package com.irtimaled.bbor.mixin.server;

import com.irtimaled.bbor.common.interop.CommonInterop;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public class MixinServerChunkLoadingManager {

    @Inject(method = "onChunkReadyToSend", at = @At("HEAD"))
    private void onChunkLoad(ChunkHolder chunkHolder, LevelChunk chunk, CallbackInfo ci) {
        CommonInterop.chunkLoaded(chunk);
    }
}
