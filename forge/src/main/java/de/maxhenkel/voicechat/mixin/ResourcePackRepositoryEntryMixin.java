package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.resourcepacks.VoiceChatResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourcePackRepository.Entry.class)
public class ResourcePackRepositoryEntryMixin {

    @Shadow
    private IResourcePack reResourcePack;

    @Inject(method = "updateResourcePack", at = @At("HEAD"), cancellable = true)
    private void updateResourcePack(CallbackInfo ci) {
        if (reResourcePack instanceof VoiceChatResourcePack) {
            ci.cancel();
        }
    }

}
