package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.client.resource.ResourcePackMetadata;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.MetadataSerializer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

@Mixin(ResourcePackLoader.class)
public class ResourcePackLoaderMixin {

    @Shadow
    private List<ResourcePackLoader.Entry> availableResourcePacks;

    @Shadow
    @Final
    public MetadataSerializer metadataSerializer;

    @Shadow
    @Final
    public ResourcePack defaultResourcePack;

    @Inject(method = "initResourcePacks", at = @At("HEAD"))
    private void initResourcePacksHead(CallbackInfo ci) {
        addResourcePack(VoicechatClient.CLASSIC_ICONS, "classic_icons");
        addResourcePack(VoicechatClient.WHITE_ICONS, "white_icons");
        addResourcePack(VoicechatClient.BLACK_ICONS, "black_icons");
    }

    @Inject(method = "initResourcePacks", at = @At("RETURN"))
    private void initResourcePacksReturn(CallbackInfo ci) {
        addResourcePack(VoicechatClient.CLASSIC_ICONS, "classic_icons");
        addResourcePack(VoicechatClient.WHITE_ICONS, "white_icons");
        addResourcePack(VoicechatClient.BLACK_ICONS, "black_icons");
    }

    private void addResourcePack(ResourcePack resourcePack, String id) {
        if (resourcePack == null) {
            return;
        }
        ResourcePackLoader.Entry entry = createEntry(resourcePack, id);
        if (entry == null) {
            return;
        }
        if (!availableResourcePacks.contains(entry)) {
            availableResourcePacks.add(entry);
        }
    }

    private ResourcePackLoader.Entry createEntry(ResourcePack resourcePack, String id) {
        try {
            Constructor<ResourcePackLoader.Entry> constructor = ResourcePackLoader.Entry.class.getDeclaredConstructor(ResourcePackLoader.class, File.class);
            constructor.setAccessible(true);
            ResourcePackLoader.Entry entry = constructor.newInstance((ResourcePackLoader) (Object) this, new File("voicechat_" + id));

            ResourcePackMetadata metadata = resourcePack.parseMetadata(metadataSerializer, "pack");
            BufferedImage icon = null;
            try {
                icon = resourcePack.getIcon();
            } catch (Exception ignored) {
            }
            if (icon == null) {
                icon = defaultResourcePack.getIcon();
            }

            setField(entry, "resourcePack", "field_110524_c", resourcePack);
            setField(entry, "resourcePackData", "field_110521_d", metadata);
            setField(entry, "image", "field_110522_e", icon);
            return entry;
        } catch (Exception e) {
            Voicechat.LOGGER.error("Failed to create resource pack entry for {}", id, e);
            return null;
        }
    }

    private static void setField(Object target, String namedField, String fallbackField, Object value) throws Exception {
        for (Field f : target.getClass().getDeclaredFields()) {
            if (f.getName().equals(namedField) || f.getName().equals(fallbackField)) {
                f.setAccessible(true);
                f.set(target, value);
                return;
            }
        }
        // Fallback by type for obfuscated intermediary runtime names!
        for (Field f : target.getClass().getDeclaredFields()) {
            if (f.getType().isInstance(value) && !java.lang.reflect.Modifier.isFinal(f.getModifiers())) {
                f.setAccessible(true);
                f.set(target, value);
                return;
            }
        }
        throw new NoSuchFieldException(namedField);
    }

}
