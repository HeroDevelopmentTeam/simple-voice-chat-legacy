package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class RemovePlayerStatePacket implements Packet<RemovePlayerStatePacket> {

    public static final Identifier REMOVE_PLAYER_STATE = new Identifier(NetManager.CHANNEL, "remove_state");

    private UUID id;

    public RemovePlayerStatePacket() {

    }

    public RemovePlayerStatePacket(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    @Override
    public Identifier getIdentifier() {
        return REMOVE_PLAYER_STATE;
    }

    @Override
    public RemovePlayerStatePacket fromBytes(PacketByteBuf buf) {
        id = buf.readUuid();
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeUUID(id);
    }

}
