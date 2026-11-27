package com.irtimaled.bbor.mixin.client.world;

import com.irtimaled.bbor.client.interop.ClientWorldUpdateTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public class MixinWorldChunk {

    @Shadow @Final private Level level;

    @Inject(method = "setBlockEntity", at = @At("RETURN"))
    private void onSetBlockEntity(BlockEntity blockEntity, CallbackInfo ci) {
        if (this.level.isClientSide) {
            ClientWorldUpdateTracker.addBlockEntity(blockEntity);
        }
    }

    @Inject(method = "removeBlockEntity", at = @At("RETURN"))
    private void onRemoveBlockEntity(BlockPos pos, CallbackInfo ci) {
        if (this.level.isClientSide) {
            ClientWorldUpdateTracker.removeBlockEntity(pos.getX(), pos.getY(), pos.getZ());
        }
    }

}
