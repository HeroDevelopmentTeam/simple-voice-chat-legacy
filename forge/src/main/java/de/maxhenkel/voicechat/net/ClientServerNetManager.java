package de.maxhenkel.voicechat.net;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;

public abstract class ClientServerNetManager extends NetManager {

    public static void sendToServer(Packet<?> packet) {
        NetHandlerPlayClient connection = Minecraft.getMinecraft().getNetHandler();
        if (connection != null && connection.getNetworkManager().isChannelOpen()) {
            PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
            packet.toBytes(buffer);
            connection.addToSendQueue(new C17PacketCustomPayload(packet.getIdentifier().toString(), buffer));
        }
    }

    public interface ClientReceiver<T extends Packet<T>> {
        void onPacket(Minecraft client, NetHandlerPlayClient handler, T packet);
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
