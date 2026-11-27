package com.irtimaled.bbor.mixin.network.common.s2c;

import com.irtimaled.bbor.client.interop.ClientInterop;
import com.irtimaled.bbor.common.TypeHelper;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundCommandsPacket.class)
public class MixinSCommandListPacket {
    @Inject(method = "handle", at = @At("RETURN"))
    private void processPacket(ClientGamePacketListener netHandlerPlayClient, CallbackInfo ci) {
        TypeHelper.doIfType(netHandlerPlayClient, ClientPacketListener.class, handler ->
                ClientInterop.registerClientCommands(handler.getCommands())
        );
    }
}
