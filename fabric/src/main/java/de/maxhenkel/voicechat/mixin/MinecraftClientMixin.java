package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.FabricClientCompatibilityManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTickHead(CallbackInfo ci) {
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onClientTick();
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventButton()I", remap = false))
    private void onMouseEvent(CallbackInfo ci) {
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onTickMouse();
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;handleKeyInput()V"))
    private void onKeyEvent(CallbackInfo ci) {
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onTickKey();
    }

    @Inject(method = "runGameLoop", at = @At("HEAD"))
    private void onRenderTick(CallbackInfo ci) {
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onRenderTickEvent();
    }

    @Inject(method = "connect(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", at = @At("HEAD"))
    private void onConnect(ClientWorld world, String message, CallbackInfo ci) {
        if (world == null) {
            ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onDisconnect();
        }
    }

}
