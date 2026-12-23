package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.plugins.impl.GroupImpl;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import org.jetbrains.annotations.Nullable;

public class CreateGroupPacket implements Packet<CreateGroupPacket> {

    public static final Identifier CREATE_GROUP = new Identifier(NetManager.CHANNEL, "create_group");

    private String name;
    @Nullable
    private String password;
    private Group.Type type;

    public CreateGroupPacket() {

    }

    public CreateGroupPacket(String name, @Nullable String password, Group.Type type) {
        this.name = name;
        this.password = password;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    @Nullable
    public String getPassword() {
        return password;
    }

    public Group.Type getType() {
        return type;
    }

    @Override
    public Identifier getIdentifier() {
        return CREATE_GROUP;
    }

    @Override
    public CreateGroupPacket fromBytes(PacketByteBuf buf) {
        name = buf.readString(Voicechat.MAX_GROUP_NAME_LENGTH);
        password = null;
        if (buf.readBoolean()) {
            password = buf.readString(Voicechat.MAX_GROUP_NAME_LENGTH);
        }
        type = GroupImpl.TypeImpl.fromInt(buf.readShort());
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeString(name);
        buf.writeBoolean(password != null);
        if (password != null) {
            buf.writeString(password);
        }
        buf.writeShort(GroupImpl.TypeImpl.toInt(type));
    }

}
