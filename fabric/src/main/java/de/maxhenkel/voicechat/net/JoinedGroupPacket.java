package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public class JoinedGroupPacket implements Packet<JoinedGroupPacket> {

    public static final Identifier JOINED_GROUP = new Identifier(NetManager.CHANNEL, "joined_group");

    @Nullable
    private UUID group;
    private boolean wrongPassword;

    public JoinedGroupPacket() {

    }

    public JoinedGroupPacket(@Nullable UUID group, boolean wrongPassword) {
        this.group = group;
        this.wrongPassword = wrongPassword;
    }

    @Nullable
    public UUID getGroup() {
        return group;
    }

    public boolean isWrongPassword() {
        return wrongPassword;
    }

    @Override
    public Identifier getIdentifier() {
        return JOINED_GROUP;
    }

    @Override
    public JoinedGroupPacket fromBytes(PacketByteBuf buf) {
        if (buf.readBoolean()) {
            group = buf.readUuid();
        }
        wrongPassword = buf.readBoolean();
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeBoolean(group != null);
        if (group != null) {
            buf.writeUUID(group);
        }
        buf.writeBoolean(wrongPassword);
    }

}
