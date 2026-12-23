package de.maxhenkel.voicechat.voice.common;

import net.minecraft.util.PacketByteBuf;

public interface Packet<T extends Packet> {

    T fromBytes(PacketByteBuf buf);

    void toBytes(PacketByteBuf buf);

    default long getTTL() {
        return 10_000L;
    }

}
