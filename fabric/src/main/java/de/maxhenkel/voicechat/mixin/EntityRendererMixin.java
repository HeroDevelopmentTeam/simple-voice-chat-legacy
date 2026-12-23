package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.FabricClientCompatibilityManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"))
    private void renderLabelIfPresent(Entity entity, String str, double x, double y, double z, int maxDistance, CallbackInfo ci) {
        if (ci.isCancelled()) {
            return;
        }
        if (!entity.getName().asFormattedString().equals(str)) {
            return;
        }
        ((FabricClientCompatibilityManager) ClientCompatibilityManager.INSTANCE).onRenderName(entity, str, x, y, z, maxDistance);
    }

}
