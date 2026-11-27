package com.irtimaled.bbor.mixin.client.network.play;

import com.irtimaled.bbor.client.events.GameJoin;
import com.irtimaled.bbor.client.interop.ClientInterop;
import com.irtimaled.bbor.common.BBORCustomPayload;
import com.irtimaled.bbor.common.EventBus;
import com.irtimaled.bbor.common.messages.AddBoundingBox;
import com.irtimaled.bbor.common.messages.InitializeClient;
import com.irtimaled.bbor.common.messages.PayloadReader;
import com.irtimaled.bbor.common.messages.StructureListSync;
import com.irtimaled.bbor.common.messages.SubscribeToServer;
import com.irtimaled.bbor.common.messages.protocols.PacketSplitter;
import com.irtimaled.bbor.common.messages.servux.ServuxStructurePackets;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundForgetLevelChunkPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPlayNetHandler {

    @Inject(method = "handleForgetLevelChunk", at = @At("RETURN"))
    private void onChunkUnload(ClientboundForgetLevelChunkPacket packet, CallbackInfo ci) {
        ClientInterop.unloadChunk(packet.pos().x, packet.pos().z);
    }

//    @Inject(method = "onSynchronizeTags", at = @At("RETURN"))
//    private void onSynchronizeTags(SynchronizeTagsS2CPacket packet, CallbackInfo ci) {
//        CommonInterop.loadWorldStructures(this.world);
//    }

    @Inject(method = "handleLogin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/ClientPacketListener;)V"))
    private void onGameJoin(CallbackInfo ci) {
        EventBus.publish(new GameJoin((ClientPacketListener) (Object) this));
    }

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void interceptSendCommand(String command, CallbackInfo ci) {
        if (ClientInterop.interceptCommandUsage(command)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleCustomPayload(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V", at = @At("HEAD"), cancellable = true)
    private void onCustomPayload(CustomPacketPayload customPayload, CallbackInfo ci) {
        if (customPayload instanceof BBORCustomPayload payload) {
            if (payload.id().getNamespace().equals("bbor")) {
                PayloadReader reader = new PayloadReader(payload);
                switch (payload.id().toString()) {
                    case InitializeClient.NAME -> {
                        EventBus.publish(InitializeClient.getEvent(reader));
                        ((ClientPacketListener) (Object) this).send(SubscribeToServer.getPayload().build());
                    }
                    case AddBoundingBox.NAME -> {
                        EventBus.publish(AddBoundingBox.getEvent(reader));
                    }
                    case StructureListSync.NAME -> {
                        StructureListSync.handleEvent(reader);
                    }
                }
                ci.cancel();
            } else if (payload.id().toString().equals("servux:structures")) {
                FriendlyByteBuf data = null;
                try {
                    data = PacketSplitter.receive((ClientGamePacketListener) this, payload);
                    if (data != null) {
                        PayloadReader reader = new PayloadReader(data);
                        ServuxStructurePackets.handleEvent(reader);
                    }
                } finally {
                    if (data != null) {
                        data.release();
                    }
                    // ci.cancel();
                }
            }
        }
    }
}
