package de.maxhenkel.voicechat.voice.common;

import net.minecraft.util.PacketByteBuf;

public class ConnectionCheckPacket implements Packet<ConnectionCheckPacket> {

    public ConnectionCheckPacket() {

    }

    @Override
    public ConnectionCheckPacket fromBytes(PacketByteBuf buf) {
        return new ConnectionCheckPacket();
    }

    @Override
    public void toBytes(PacketByteBuf buf) {

    }
}
