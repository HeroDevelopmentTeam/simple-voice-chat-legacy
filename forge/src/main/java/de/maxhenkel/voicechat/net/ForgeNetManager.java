package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.Voicechat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ForgeNetManager extends NetManager {

    @Override
    public <T extends Packet<T>> Channel<T> registerReceiver(Class<T> packetType, boolean toClient, boolean toServer) {
        ClientServerChannel<T> c = new ClientServerChannel<>();
        try {
            T dummyPacket = packetType.getDeclaredConstructor().newInstance();

            if (toServer) {
                ForgeNetworkEvents.registerServerPacket(dummyPacket.getIdentifier(), (packet, player) -> {
                    PacketBuffer raw = packet.getBufferData();
                    PacketBuffer copy = new PacketBuffer(raw.copy(0, raw.writerIndex()));
                    try {
                        if (!Voicechat.SERVER.isCompatible(player) && !packetType.equals(RequestSecretPacket.class)) {
                            return;
                        }
                        T vcPacket = packetType.getDeclaredConstructor().newInstance();
                        vcPacket.fromBytes(copy);
                        c.onServerPacket(player.mcServer, player, player.playerNetServerHandler, vcPacket);
                    } catch (Exception e) {
                        Voicechat.LOGGER.error("Failed to process packet", e);
                    } finally {
                        copy.release();
                    }
                });
            }

            if (toClient) {
                ForgeNetworkEvents.registerClientPacket(dummyPacket.getIdentifier(), payload -> {
                    PacketBuffer raw = payload.getBufferData();
                    PacketBuffer copy = new PacketBuffer(raw.copy(0, raw.writerIndex()));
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

    @SideOnly(Side.CLIENT)
    private <T extends Packet<T>> void onClientPacket(ClientServerChannel<T> channel, T packet) {
        channel.onClientPacket(Minecraft.getMinecraft(), Minecraft.getMinecraft().getNetHandler(), packet);
    }

}
