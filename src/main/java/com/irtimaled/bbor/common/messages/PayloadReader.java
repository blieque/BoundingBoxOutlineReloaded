package com.irtimaled.bbor.common.messages;

import com.irtimaled.bbor.common.models.Coords;
import com.irtimaled.bbor.common.models.DimensionId;
import net.minecraft.network.FriendlyByteBuf;
import com.irtimaled.bbor.common.BBORCustomPayload;

public class PayloadReader {
    private final FriendlyByteBuf buffer;

    public PayloadReader(BBORCustomPayload payload) {
        this.buffer = payload.byteBuf();
    }

    public PayloadReader(FriendlyByteBuf buffer) {
        this.buffer = buffer;
    }

    public FriendlyByteBuf handle() {
        return buffer;
    }

    public long readLong() {
        return buffer.readLong();
    }

    public int readInt() {
        return buffer.readInt();
    }

    public int readVarInt() {
        return buffer.readVarInt();
    }

    public boolean isReadable() {
        return buffer.isReadable();
    }

    public boolean isReadable(int count) {
        return buffer.isReadable(count);
    }

    public char readChar() {
        return buffer.readChar();
    }

    public Coords readCoords() {
        int x = readVarInt();
        int y = readVarInt();
        int z = readVarInt();
        return new Coords(x, y, z);
    }

    public DimensionId readDimensionId() {
        return DimensionId.from(buffer.readResourceLocation());
    }

    public String readString() {
        return buffer.readUtf();
    }
}
