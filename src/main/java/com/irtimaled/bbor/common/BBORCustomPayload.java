package com.irtimaled.bbor.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BBORCustomPayload(FriendlyByteBuf byteBuf, ResourceLocation id) implements CustomPacketPayload {

    public BBORCustomPayload(ResourceLocation identifier, FriendlyByteBuf buf) {
        this(new FriendlyByteBuf(buf.readBytes(buf.readableBytes())), identifier);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return new Type<BBORCustomPayload>(id);
    }
}
