package com.irtimaled.bbor.client.events;

import net.minecraft.client.multiplayer.ClientPacketListener;

public record GameJoin(ClientPacketListener handler) {
}
