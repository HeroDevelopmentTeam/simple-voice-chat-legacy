package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.FabricClientCompatibilityManager;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.level.LevelInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(IntegratedServer.class)
public class IntegratedServerMixin {

    @Inject(method = "getPort", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/PlayerManager;setCheatsAllowed(Z)V", shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    private void getPort(LevelInfo.GameMode gamemode, boolean cheatsAllowed, CallbackInfoReturnable<String> cir, int port) {
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onOpenPort(port);
    }

}
