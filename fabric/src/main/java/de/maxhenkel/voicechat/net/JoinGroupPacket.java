package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public class JoinGroupPacket implements Packet<JoinGroupPacket> {

    public static final Identifier SET_GROUP = new Identifier(NetManager.CHANNEL, "set_group");

    private UUID group;
    @Nullable
    private String password;

    public JoinGroupPacket() {

    }

    public JoinGroupPacket(UUID group, @Nullable String password) {
        this.group = group;
        this.password = password;
    }

    public UUID getGroup() {
        return group;
    }

    @Nullable
    public String getPassword() {
        return password;
    }

    @Override
    public Identifier getIdentifier() {
        return SET_GROUP;
    }

    @Override
    public JoinGroupPacket fromBytes(PacketByteBuf buf) {
        group = buf.readUuid();
        if (buf.readBoolean()) {
            password = buf.readString(512);
        }
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeUUID(group);
        buf.writeBoolean(password != null);
        if (password != null) {
            buf.writeString(password);
        }
    }

}
