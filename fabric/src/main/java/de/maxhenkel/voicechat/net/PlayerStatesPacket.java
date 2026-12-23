package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.*;

public class PlayerStatesPacket implements Packet<PlayerStatesPacket> {

    public static final Identifier PLAYER_STATES = new Identifier(NetManager.CHANNEL, "states");

    private Collection<PlayerState> playerStates;

    public PlayerStatesPacket() {

    }

    public PlayerStatesPacket(Collection<PlayerState> playerStates) {
        this.playerStates = playerStates;
    }

    public Collection<PlayerState> getPlayerStates() {
        return playerStates;
    }

    @Override
    public Identifier getIdentifier() {
        return PLAYER_STATES;
    }

    @Override
    public PlayerStatesPacket fromBytes(PacketByteBuf buf) {
        int count = buf.readInt();
        playerStates = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            PlayerState playerState = PlayerState.fromBytes(buf);
            playerStates.add(playerState);
        }

        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeInt(playerStates.size());
        for (PlayerState state : playerStates) {
            state.toBytes(buf);
        }
    }

}
