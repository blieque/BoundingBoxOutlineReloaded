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
import net.minecraft.resources.Identifier;

public class PayloadBuilder {
    private static final Map<String, Identifier> packetNames = new ConcurrentHashMap<>();

    public static PayloadBuilder clientBound(String name) {
        return new PayloadBuilder(packetNames.computeIfAbsent(name, Identifier::tryParse), ((identifier, byteBuf) -> new ClientboundCustomPayloadPacket(new BBORCustomPayload(byteBuf, identifier))));
    }

    public static PayloadBuilder serverBound(String name) {
        return new PayloadBuilder(packetNames.computeIfAbsent(name, Identifier::tryParse), ((identifier, byteBuf) -> new ServerboundCustomPayloadPacket(new BBORCustomPayload(byteBuf, identifier))));
    }

    private final Identifier name;
    private final BiFunction<Identifier, FriendlyByteBuf, Packet<?>> packetBuilder;
    private final FriendlyByteBuf buffer;

    private PayloadBuilder(Identifier name, BiFunction<Identifier, FriendlyByteBuf, Packet<?>> packetBuilder) {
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
        buffer.writeIdentifier(dimensionId.getValue());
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
