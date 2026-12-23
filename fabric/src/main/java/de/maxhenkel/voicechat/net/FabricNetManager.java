package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.Voicechat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.PacketByteBuf;

public class FabricNetManager extends NetManager {

    @Override
    public <T extends Packet<T>> Channel<T> registerReceiver(Class<T> packetType, boolean toClient, boolean toServer) {
        ClientServerChannel<T> c = new ClientServerChannel<>();
        try {
            T dummyPacket = packetType.getDeclaredConstructor().newInstance();

            if (toServer) {
                FabricNetworkEvents.registerServerPacket(dummyPacket.getIdentifier(), (packet, player) -> {
                    PacketByteBuf raw = packet.getPayload();
                    PacketByteBuf copy = new PacketByteBuf(raw.copy(0, raw.writerIndex()));
                    try {
                        if (!Voicechat.SERVER.isCompatible(player) && !packetType.equals(RequestSecretPacket.class)) {
                            return;
                        }
                        T vcPacket = packetType.getDeclaredConstructor().newInstance();
                        vcPacket.fromBytes(copy);
                        c.onServerPacket(player.server, player, player.networkHandler, vcPacket);
                    } catch (Exception e) {
                        Voicechat.LOGGER.error("Failed to process packet", e);
                    } finally {
                        copy.release();
                    }
                });
            }

            if (toClient) {
                FabricNetworkEvents.registerClientPacket(dummyPacket.getIdentifier(), payload -> {
                    PacketByteBuf raw = payload.getPayload();
                    PacketByteBuf copy = new PacketByteBuf(raw.copy(0, raw.writerIndex()));
                    try {
                        T packet = packetType.getDeclaredConstructor().newInstance();
                        packet.fromBytes(copy);
                        onClientPacket(c, packet);
                    } catch (Exception e) {
                        Voicechat.LOGGER.error("Failed to process packet", e);
                    } finally {
                        copy.release();
                    }
                });
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
        return c;
    }

    private <T extends Packet<T>> void onClientPacket(ClientServerChannel<T> channel, T packet) {
        channel.onClientPacket(MinecraftClient.getInstance(), MinecraftClient.getInstance().getNetworkHandler(), packet);
    }

}
