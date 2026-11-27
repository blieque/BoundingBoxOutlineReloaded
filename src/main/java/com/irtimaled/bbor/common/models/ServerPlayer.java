package com.irtimaled.bbor.common.models;

import com.irtimaled.bbor.common.messages.PayloadBuilder;
import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;

public class ServerPlayer {
    private final DimensionId dimensionId;
    private final Consumer<Packet<?>> packetConsumer;

    public ServerPlayer(net.minecraft.server.level.ServerPlayer player) {
        this.dimensionId = DimensionId.from(player.getCommandSenderWorld().dimension());
        this.packetConsumer = player.connection::send;
    }

    public DimensionId getDimensionId() {
        return dimensionId;
    }

    public void sendPacket(PayloadBuilder payloadBuilder) {
        packetConsumer.accept(payloadBuilder.build());
    }
}
