package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.resourcepacks.VoiceChatResourcePack;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.resource.ResourcePack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourcePackLoader.Entry.class)
public class ResourcePackLoaderEntryMixin {

    @Shadow
    private ResourcePack resourcePack;

    @Inject(method = "loadIcon", at = @At("HEAD"), cancellable = true)
    private void loadIcon(CallbackInfo ci) {
        if (resourcePack instanceof VoiceChatResourcePack) {
            ci.cancel();
        }
    }

}
