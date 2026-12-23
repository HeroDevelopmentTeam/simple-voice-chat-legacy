package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.ForgeClientCompatibilityManager;
import de.maxhenkel.voicechat.net.ForgeNetworkEvents;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S07PacketRespawn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayClient.class)
public class NetHandlerPlayClientMixin {

    @Inject(method = "handleCustomPayload", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketThreadUtil;checkThreadAndEnqueue(Lnet/minecraft/network/Packet;Lnet/minecraft/network/INetHandler;Lnet/minecraft/util/IThreadListener;)V", shift = At.Shift.AFTER), cancellable = true)
    private void handleCustomPayload(S3FPacketCustomPayload packet, CallbackInfo ci) {
        if (ForgeNetworkEvents.onCustomPayloadClient(packet)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleJoinGame", at = @At("TAIL"))
    private void handleJoinGame(S01PacketJoinGame packetIn, CallbackInfo ci) {
        ((ForgeClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onJoinWorld();
    }

    @Inject(method = "handleRespawn", at = @At("TAIL"))
    private void handleRespawn(S07PacketRespawn packetIn, CallbackInfo ci) {
        ((ForgeClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onRespawn();
    }

}
