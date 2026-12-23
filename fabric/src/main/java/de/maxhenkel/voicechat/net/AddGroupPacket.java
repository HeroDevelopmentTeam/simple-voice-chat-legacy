package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

public class AddGroupPacket implements Packet<AddGroupPacket> {

    public static final Identifier ADD_ADD_GROUP = new Identifier(NetManager.CHANNEL, "add_group");

    private ClientGroup group;

    public AddGroupPacket() {

    }

    public AddGroupPacket(ClientGroup group) {
        this.group = group;
    }

    public ClientGroup getGroup() {
        return group;
    }

    @Override
    public Identifier getIdentifier() {
        return ADD_ADD_GROUP;
    }

    @Override
    public AddGroupPacket fromBytes(PacketByteBuf buf) {
        group = ClientGroup.fromBytes(buf);
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        group.toBytes(buf);
    }

}
