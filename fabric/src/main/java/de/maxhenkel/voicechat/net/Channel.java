package de.maxhenkel.voicechat.net;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;

import org.jetbrains.annotations.Nullable;

public class Channel<T extends Packet<T>> {

    @Nullable
    private NetManager.ServerReceiver<T> serverListener;

    public Channel() {

    }

    public void setServerListener(NetManager.ServerReceiver<T> packetReceiver) {
        serverListener = packetReceiver;
    }

    public void onServerPacket(MinecraftServer server, ServerPlayerEntity player, ServerPlayNetworkHandler handler, T packet) {
        if (!Voicechat.SERVER.getRateLimiter().allow(player.getUuid())) {
            Voicechat.LOGGER.warn("Player {} exceeded packet rate limit", player.getName());
            player.networkHandler.disconnect("Kicked for exceeding packet rate limit");
            return;
        }
        CommonCompatibilityManager.INSTANCE.execute(server, () -> {
            if (serverListener != null) {
                serverListener.onPacket(server, player, handler, packet);
            }
        });
    }

}
