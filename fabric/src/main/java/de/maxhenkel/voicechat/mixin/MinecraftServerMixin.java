package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.command.VoicechatCommand;
import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.FabricCommonCompatibilityManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

    @Inject(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;setupServer()Z", shift = At.Shift.AFTER))
    private void onServerStarted(CallbackInfo ci) {
        MinecraftServer self = (MinecraftServer) (Object) this;
        if (self.getCommandManager() instanceof CommandManager) {
            ((CommandManager) self.getCommandManager()).registerCommand(new VoicechatCommand());
        }
        ((FabricCommonCompatibilityManager) CommonCompatibilityManager.INSTANCE).onServerStarted(self);
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void onServerStopping(CallbackInfo ci) {
        ((FabricCommonCompatibilityManager) CommonCompatibilityManager.INSTANCE).onServerStopping((MinecraftServer) (Object) this);
    }

}
