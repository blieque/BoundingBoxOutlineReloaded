package com.irtimaled.bbor.mixin.server.network;

import com.irtimaled.bbor.common.BBORCustomPayload;
import com.irtimaled.bbor.common.interop.CommonInterop;
import com.irtimaled.bbor.common.messages.SubscribeToServer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class MixinServerPlayNetworkHandler {

    @Inject(method = "handleCustomPayload", at = @At(value = "HEAD"), cancellable = true)
    private void onCustomPayload(ServerboundCustomPayloadPacket packet, CallbackInfo ci) {
        if (((Object) this) instanceof ServerGamePacketListenerImpl handler) {
            if (packet.payload() instanceof BBORCustomPayload payload) {
                switch (payload.id().toString()) {
                    case SubscribeToServer.NAME -> {
                        CommonInterop.playerSubscribed(handler.player);
                    }
                }
                ci.cancel();
            }
        }
    }
}
