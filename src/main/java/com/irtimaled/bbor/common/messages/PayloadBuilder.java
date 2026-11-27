package com.irtimaled.bbor.common.messages;

import com.irtimaled.bbor.common.models.Coords;
import com.irtimaled.bbor.common.models.DimensionId;
import com.irtimaled.bbor.common.BBORCustomPayload;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;

public class PayloadBuilder {
    private static final Map<String, ResourceLocation> packetNames = new ConcurrentHashMap<>();

    public static PayloadBuilder clientBound(String name) {
        return new PayloadBuilder(packetNames.computeIfAbsent(name, ResourceLocation::tryParse), ((identifier, byteBuf) -> new ClientboundCustomPayloadPacket(new BBORCustomPayload(byteBuf, identifier))));
    }

    public static PayloadBuilder serverBound(String name) {
        return new PayloadBuilder(packetNames.computeIfAbsent(name, ResourceLocation::tryParse), ((identifier, byteBuf) -> new ServerboundCustomPayloadPacket(new BBORCustomPayload(byteBuf, identifier))));
    }

    private final ResourceLocation name;
    private final BiFunction<ResourceLocation, FriendlyByteBuf, Packet<?>> packetBuilder;
    private final FriendlyByteBuf buffer;

    private PayloadBuilder(ResourceLocation name, BiFunction<ResourceLocation, FriendlyByteBuf, Packet<?>> packetBuilder) {
        this.name = name;
        this.buffer = new FriendlyByteBuf(Unpooled.buffer());
        this.packetBuilder = packetBuilder;
    }

    private Packet<?> packet;

    public Packet<?> build() {
        if (packet == null)
            packet = packetBuilder.apply(name, buffer);
        return packet;
    }

    PayloadBuilder writeLong(long value) {
        buffer.writeLong(value);
        packet = null;
        return this;
    }

    PayloadBuilder writeInt(int value) {
        buffer.writeInt(value);
        packet = null;
        return this;
    }

    PayloadBuilder writeVarInt(int value) {
        buffer.writeVarInt(value);
        packet = null;
        return this;
    }

    PayloadBuilder writeChar(char value) {
        buffer.writeChar(value);
        packet = null;
        return this;
    }

    PayloadBuilder writeCoords(Coords coords) {
        return writeVarInt(coords.getX())
                .writeVarInt(coords.getY())
                .writeVarInt(coords.getZ());
    }

    public PayloadBuilder writeDimensionId(DimensionId dimensionId) {
        buffer.writeResourceLocation(dimensionId.getValue());
        packet = null;
        return this;
    }

    public PayloadBuilder writeString(String value) {
        buffer.writeUtf(value);
        packet = null;
        return this;
    }

    public PayloadBuilder writeBytes(byte[] bytes) {
        buffer.writeBytes(bytes);
        packet = null;
        return this;
    }
}
