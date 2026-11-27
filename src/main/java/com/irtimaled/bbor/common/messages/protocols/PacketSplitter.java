/*
 *
 * This file is a part of QuickCarpet, originally licensed under the MIT License (MIT).
 * https://github.com/QuickCarpet/QuickCarpet
 *
 */

package com.irtimaled.bbor.common.messages.protocols;

import com.irtimaled.bbor.common.BBORCustomPayload;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class PacketSplitter {
    public static final int MAX_TOTAL_PER_PACKET_S2C = 1048576;
    public static final int MAX_PAYLOAD_PER_PACKET_S2C = MAX_TOTAL_PER_PACKET_S2C - 5;
    public static final int MAX_TOTAL_PER_PACKET_C2S = 32767;
    public static final int MAX_PAYLOAD_PER_PACKET_C2S = MAX_TOTAL_PER_PACKET_C2S - 5;
    public static final int DEFAULT_MAX_RECEIVE_SIZE_C2S = 1048576;
    public static final int DEFAULT_MAX_RECEIVE_SIZE_S2C = 67108864;

    private static final Map<Pair<PacketListener, ResourceLocation>, ReadingSession> readingSessions = new ConcurrentHashMap<>();

    public static void send(ServerGamePacketListenerImpl networkHandler, ResourceLocation channel, FriendlyByteBuf packet) {
        send(packet, MAX_PAYLOAD_PER_PACKET_S2C, buf -> networkHandler.send(new ClientboundCustomPayloadPacket(new BBORCustomPayload(channel, buf))));
    }

    @Environment(EnvType.CLIENT)
    public static void send(ClientPacketListener networkHandler, ResourceLocation channel, FriendlyByteBuf packet) {
        send(packet, MAX_PAYLOAD_PER_PACKET_C2S, buf -> networkHandler.send(new ServerboundCustomPayloadPacket(new BBORCustomPayload(channel, buf))));
    }

    public static void send(FriendlyByteBuf packet, int payloadLimit, Consumer<FriendlyByteBuf> sender) {
        int len = packet.writerIndex();
        packet.resetReaderIndex();
        for (int offset = 0; offset < len; offset += payloadLimit) {
            int thisLen = Math.min(len - offset, payloadLimit);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(thisLen));
            buf.resetWriterIndex();
            if (offset == 0) buf.writeVarInt(len);
            buf.writeBytes(packet, thisLen);
            sender.accept(buf);
        }
        packet.release();
    }

    public static FriendlyByteBuf receive(ServerGamePacketListenerImpl networkHandler, ServerboundCustomPayloadPacket message) {
        return receive(networkHandler, message, DEFAULT_MAX_RECEIVE_SIZE_C2S);
    }

    public static FriendlyByteBuf receive(ServerGamePacketListenerImpl networkHandler, ServerboundCustomPayloadPacket message, int maxLength) {
        if (message.payload() instanceof BBORCustomPayload payload) {
            Pair<PacketListener, ResourceLocation> key = Pair.of(networkHandler, payload.id());
            return readingSessions.computeIfAbsent(key, ReadingSession::new).receive(payload.byteBuf(), maxLength);
        }
        return null;
    }

    public static FriendlyByteBuf receive(ClientGamePacketListener networkHandler, CustomPacketPayload message) {
        return receive(networkHandler, message, DEFAULT_MAX_RECEIVE_SIZE_S2C);
    }

    public static FriendlyByteBuf receive(ClientGamePacketListener networkHandler, CustomPacketPayload message, int maxLength) {
        if (message instanceof BBORCustomPayload payload) {
            Pair<PacketListener, ResourceLocation> key = Pair.of(networkHandler, payload.id());
            return readingSessions.computeIfAbsent(key, ReadingSession::new).receive(payload.byteBuf(), maxLength);
        }
        return null;
    }

    private static class ReadingSession {
        private final Pair<PacketListener, ResourceLocation> key;
        private int expectedSize = -1;
        private FriendlyByteBuf received;

        private ReadingSession(Pair<PacketListener, ResourceLocation> key) {
            this.key = key;
        }

        private FriendlyByteBuf receive(FriendlyByteBuf data, int maxLength) {
            if (expectedSize < 0) {
                expectedSize = data.readVarInt();
                if (expectedSize > maxLength) throw new IllegalArgumentException("Payload too large");
                received = new FriendlyByteBuf(Unpooled.buffer(expectedSize));
            }
            received.writeBytes(data.readBytes(data.readableBytes()));
            if (received.writerIndex() >= expectedSize) {
                readingSessions.remove(key);
                return received;
            }
            return null;
        }
    }
}
