package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

public class LeaveGroupPacket implements Packet<LeaveGroupPacket> {

    public static final Identifier LEAVE_GROUP = new Identifier(NetManager.CHANNEL, "leave_group");

    public LeaveGroupPacket() {

    }

    @Override
    public Identifier getIdentifier() {
        return LEAVE_GROUP;
    }

    @Override
    public LeaveGroupPacket fromBytes(PacketByteBuf buf) {
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {

    }

}
