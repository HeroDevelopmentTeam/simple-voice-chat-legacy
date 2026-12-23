package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.ForgeClientCompatibilityManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/FMLCommonHandler;fireMouseInput()V", shift = At.Shift.AFTER, remap = false))
    public void onMouseInput(CallbackInfo info) {
        ((ForgeClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onTickMouse();
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/FMLCommonHandler;fireKeyInput()V", shift = At.Shift.AFTER, remap = false))
    public void onKeyInput(CallbackInfo info) {
        ((ForgeClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onTickKey();
    }

    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    public void loadWorld(WorldClient world, String msg, CallbackInfo info) {
        if (world == null) {
            ((ForgeClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onDisconnect();
        }
    }

}
