package de.maxhenkel.voicechat.net;

import io.netty.buffer.Unpooled;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

public abstract class ClientServerNetManager extends NetManager {

    public static void sendToServer(Packet<?> packet) {
        ClientPlayNetworkHandler connection = MinecraftClient.getInstance().getNetworkHandler();
        if (connection != null && connection.getClientConnection().isOpen()) {
            PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
            packet.toBytes(buffer);
            connection.sendPacket(new CustomPayloadC2SPacket(packet.getIdentifier().toString(), buffer));
        }
    }

    public interface ClientReceiver<T extends Packet<T>> {
        void onPacket(MinecraftClient client, ClientPlayNetworkHandler handler, T packet);
    }

    public static <T extends Packet<T>> void setClientListener(Channel<T> channel, ClientServerNetManager.ClientReceiver<T> packetReceiver) {
        if (channel instanceof ClientServerChannel) {
            ClientServerChannel<T> c = (ClientServerChannel<T>) channel;
            c.setClientListener(packetReceiver);
        } else {
            throw new IllegalStateException("Channel is not a ClientServerChannel");
        }
    }

}
