package de.maxhenkel.voicechat.net;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;

import org.jetbrains.annotations.Nullable;

public class ClientServerChannel<T extends Packet<T>> extends Channel<T> {

    @Nullable
    private ClientServerNetManager.ClientReceiver<T> clientListener;

    public void setClientListener(ClientServerNetManager.ClientReceiver<T> packetReceiver) {
        clientListener = packetReceiver;
    }

    public void onClientPacket(MinecraftClient client, ClientPlayNetworkHandler handler, T packet) {
        client.submit(() -> {
            if (clientListener != null) {
                clientListener.onPacket(client, handler, packet);
            }
        });
    }

}
