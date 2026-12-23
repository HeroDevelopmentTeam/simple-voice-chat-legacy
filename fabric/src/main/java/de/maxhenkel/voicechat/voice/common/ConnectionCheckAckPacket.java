package de.maxhenkel.voicechat.voice.common;

import net.minecraft.util.PacketByteBuf;

public class ConnectionCheckAckPacket implements Packet<ConnectionCheckAckPacket> {

    public ConnectionCheckAckPacket() {

    }

    @Override
    public ConnectionCheckAckPacket fromBytes(PacketByteBuf buf) {
        return new ConnectionCheckAckPacket();
    }

    @Override
    public void toBytes(PacketByteBuf buf) {

    }
}
