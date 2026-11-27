package com.irtimaled.bbor.mixin.network.common.s2c;

import com.irtimaled.bbor.client.interop.ClientInterop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundSetDefaultSpawnPositionPacket.class)
public abstract class MixinSSpawnPositionPacket {
    @Shadow
    private BlockPos pos;

    @Inject(method = "handle", at = @At("RETURN"))
    private void afterProcessPacket(CallbackInfo ci) {
        ClientInterop.updateWorldSpawnReceived(pos);
    }
}
