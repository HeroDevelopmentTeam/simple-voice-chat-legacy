package de.maxhenkel.voicechat.voice.common;

import net.minecraft.util.PacketByteBuf;

public class AuthenticateAckPacket implements Packet<AuthenticateAckPacket> {

    public AuthenticateAckPacket() {

    }

    @Override
    public AuthenticateAckPacket fromBytes(PacketByteBuf buf) {
        return new AuthenticateAckPacket();
    }

    @Override
    public void toBytes(PacketByteBuf buf) {

    }
}
