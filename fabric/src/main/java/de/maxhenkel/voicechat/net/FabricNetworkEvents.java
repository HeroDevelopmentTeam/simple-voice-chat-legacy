package de.maxhenkel.voicechat.net;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FabricNetworkEvents {

    private static final Map<String, ServerCustomPayloadEvent> serverPackets = new ConcurrentHashMap<>();
    private static final Map<String, ClientCustomPayloadEvent> clientPackets = new ConcurrentHashMap<>();

    public static void registerServerPacket(Identifier channel, ServerCustomPayloadEvent event) {
        serverPackets.put(channel.toString(), event);
        serverPackets.put("vc:" + channel.getPath(), event);
        serverPackets.put("voicechat:" + channel.getPath(), event);
    }

    public static void registerClientPacket(Identifier channel, ClientCustomPayloadEvent event) {
        clientPackets.put(channel.toString(), event);
        clientPackets.put("vc:" + channel.getPath(), event);
        clientPackets.put("voicechat:" + channel.getPath(), event);
    }

    public static boolean onCustomPayloadServer(CustomPayloadC2SPacket packet, ServerPlayerEntity player) {
        ServerCustomPayloadEvent event = serverPackets.get(packet.getChannel());
        if (event != null) {
            event.onCustomPayload(packet, player);
            return true;
        }
        return false;
    }

    public static boolean onCustomPayloadClient(CustomPayloadS2CPacket packet) {
        ClientCustomPayloadEvent event = clientPackets.get(packet.getChannel());
        if (event != null) {
            event.onCustomPayload(packet);
            return true;
        }
        return false;
    }

    public interface ServerCustomPayloadEvent {
        void onCustomPayload(CustomPayloadC2SPacket packet, ServerPlayerEntity player);
    }

    public interface ClientCustomPayloadEvent {
        void onCustomPayload(CustomPayloadS2CPacket packet);
    }

}
