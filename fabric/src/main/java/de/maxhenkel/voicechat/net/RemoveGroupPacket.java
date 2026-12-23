package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class RemoveGroupPacket implements Packet<RemoveGroupPacket> {

    public static final Identifier REMOVE_GROUP = new Identifier(NetManager.CHANNEL, "remove_group");

    private UUID groupId;

    public RemoveGroupPacket() {

    }

    public RemoveGroupPacket(UUID groupId) {
        this.groupId = groupId;
    }

    public UUID getGroupId() {
        return groupId;
    }

    @Override
    public Identifier getIdentifier() {
        return REMOVE_GROUP;
    }

    @Override
    public RemoveGroupPacket fromBytes(PacketByteBuf buf) {
        groupId = buf.readUuid();
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeUUID(groupId);
    }

}
