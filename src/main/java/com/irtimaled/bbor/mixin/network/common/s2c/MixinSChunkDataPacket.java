package com.irtimaled.bbor.mixin.network.common.s2c;

import com.irtimaled.bbor.client.interop.ClientInterop;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundLevelChunkWithLightPacket.class)
public class MixinSChunkDataPacket {
    @Shadow
    private int x;

    @Shadow
    private int z;

    @Inject(method = "handle", at = @At("RETURN"))
    private void processPacket(ClientGamePacketListener netHandlerPlayClient, CallbackInfo ci) {
        ClientInterop.receivedChunk(this.x, this.z);
    }
}
