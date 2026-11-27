package com.irtimaled.bbor.mixin.client.world;

import com.irtimaled.bbor.client.interop.ClientWorldUpdateTracker;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPlayNetworkHandler {
    @Inject(method = "handleLevelChunkWithLight", at = @At("RETURN"))
    private void onChunkLoad(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
        // System.out.println("BBOR: onChunkLoad()");
        ClientWorldUpdateTracker.onChunkLoad(packet.getX(), packet.getZ());
    }

    @Inject(method = "applyLightData", at = @At("RETURN"))
    private void onLightingUpdate(int x, int z, ClientboundLightUpdatePacketData data, boolean __, CallbackInfo ci) {
        // System.out.println("BBOR: onLightingUpdate()");
        ClientWorldUpdateTracker.onLightingUpdate(x, z);
    }

    @Inject(method = "method_38542", at = @At("RETURN"))
    private void onBlockEntityUpdate(ClientboundBlockEntityDataPacket blockEntityUpdateS2CPacket, BlockEntity blockEntity, CallbackInfo ci) {
        System.out.println("BBOR: onBlockEntityUpdate()");
        ClientWorldUpdateTracker.updateBlockEntity(blockEntity);
    }

}
