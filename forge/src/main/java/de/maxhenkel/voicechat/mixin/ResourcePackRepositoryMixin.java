package de.maxhenkel.voicechat.mixin;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.resourcepacks.VoiceChatResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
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

@Mixin(ResourcePackRepository.class)
public class ResourcePackRepositoryMixin {

    @Shadow
    private List<ResourcePackRepository.Entry> repositoryEntriesAll;

    @Shadow
    @Final
    public IMetadataSerializer rprMetadataSerializer;

    @Shadow
    @Final
    public IResourcePack rprDefaultResourcePack;

    @Inject(method = "updateRepositoryEntriesAll", at = @At("HEAD"))
    public void updateRepositoryEntriesAllHead(CallbackInfo info) {
        addResourcePack(VoicechatClient.CLASSIC_ICONS, "classic_icons");
        addResourcePack(VoicechatClient.WHITE_ICONS, "white_icons");
        addResourcePack(VoicechatClient.BLACK_ICONS, "black_icons");
    }

    @Inject(method = "updateRepositoryEntriesAll", at = @At("RETURN"))
    public void updateRepositoryEntriesAllReturn(CallbackInfo info) {
        addResourcePack(VoicechatClient.CLASSIC_ICONS, "classic_icons");
        addResourcePack(VoicechatClient.WHITE_ICONS, "white_icons");
        addResourcePack(VoicechatClient.BLACK_ICONS, "black_icons");
    }

    private void addResourcePack(IResourcePack resourcePack, String id) {
        if (resourcePack == null) {
            return;
        }
        ResourcePackRepository.Entry entry = createEntry(resourcePack, id);
        if (entry == null) {
            return;
        }
        if (!repositoryEntriesAll.contains(entry)) {
            repositoryEntriesAll.add(entry);
        }
    }

    private ResourcePackRepository.Entry createEntry(IResourcePack resourcePack, String id) {
        try {
            Constructor<ResourcePackRepository.Entry> constructor = ResourcePackRepository.Entry.class.getDeclaredConstructor(ResourcePackRepository.class, File.class);
            constructor.setAccessible(true);
            ResourcePackRepository.Entry entry = constructor.newInstance((ResourcePackRepository) (Object) this, new File("voicechat_" + id));

            PackMetadataSection metadata = resourcePack.getPackMetadata(rprMetadataSerializer, "pack");
            BufferedImage icon = null;
            try {
                icon = resourcePack.getPackImage();
            } catch (Exception ignored) {
            }
            if (icon == null) {
                icon = rprDefaultResourcePack.getPackImage();
            }

            setField(entry, "reResourcePack", "field_110524_c", resourcePack);
            setField(entry, "rePackMetadataSection", "field_110521_d", metadata);
            setField(entry, "texturePackIcon", "field_110522_e", icon);
            return entry;
        } catch (Exception e) {
            Voicechat.LOGGER.error("Failed to create resource pack entry for {}", id, e);
            return null;
        }
    }

    private static void setField(Object target, String mcpName, String srgName, Object value) throws Exception {
        Field f;
        try {
            f = target.getClass().getDeclaredField(mcpName);
        } catch (NoSuchFieldException e) {
            f = target.getClass().getDeclaredField(srgName);
        }
        f.setAccessible(true);
        f.set(target, value);
    }

}
