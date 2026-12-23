package de.maxhenkel.voicechat.resourcepacks;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import de.maxhenkel.voicechat.Voicechat;
import net.minecraft.client.texture.TextureUtil;
import net.minecraft.resource.ResourcePack;
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.util.MetadataSerializer;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import org.apache.commons.io.IOUtils;

import org.jetbrains.annotations.Nullable;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class VoiceChatResourcePack implements ResourcePack {

    protected String path;
    protected Text name;

    public VoiceChatResourcePack(String path, Text name) {
        this.path = path;
        this.name = name;
    }

    private String getPath() {
        return "/packs/" + path + "/";
    }

    private String getAssetsPath() {
        return "/packs/" + path + "/assets/" + Voicechat.MODID + "/";
    }

    @Nullable
    private InputStream get(String name) {
        return Voicechat.class.getResourceAsStream(getPath() + name);
    }

    @Nullable
    private InputStream getAsset(String name) {
        return Voicechat.class.getResourceAsStream(getAssetsPath() + name);
    }

    @Override
    public InputStream open(Identifier location) throws IOException {
        if (!location.getNamespace().equals(Voicechat.MODID)) {
            throw new FileNotFoundException("Resource " + location + " does not exist");
        }
        InputStream resourceAsStream = getAsset(location.getPath());
        if (resourceAsStream == null) {
            throw new FileNotFoundException("Resource " + location + " does not exist");
        }
        return resourceAsStream;
    }

    @Override
    public boolean contains(Identifier location) {
        if (!location.getNamespace().equals(Voicechat.MODID)) {
            return false;
        }
        try {
            return getAsset(location.getPath()) != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces() {
        return ImmutableSet.of(Voicechat.MODID);
    }

    private static <T extends ResourceMetadataProvider> T readMetadata(MetadataSerializer metadataSerializer, InputStream inputStream, String sectionName) {
        JsonObject jsonobject;
        BufferedReader bufferedreader = null;
        try {
            bufferedreader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            jsonobject = (new JsonParser()).parse(bufferedreader).getAsJsonObject();
        } catch (RuntimeException runtimeexception) {
            throw new JsonParseException(runtimeexception);
        } finally {
            IOUtils.closeQuietly(bufferedreader);
        }
        return metadataSerializer.fromJson(sectionName, jsonobject);
    }

    @Nullable
    @Override
    public <T extends ResourceMetadataProvider> T parseMetadata(MetadataSerializer metadataSerializer, String metadataSectionName) throws IOException {
        InputStream inputStream = get("pack.mcmeta");
        if (inputStream == null) {
            throw new FileNotFoundException("pack.mcmeta does not exist");
        }
        return readMetadata(metadataSerializer, inputStream, metadataSectionName);
    }

    @Override
    public BufferedImage getIcon() throws IOException {
        InputStream inputStream = get("pack.png");
        if (inputStream == null) {
            throw new FileNotFoundException("pack.png does not exist");
        }
        return TextureUtil.create(inputStream);
    }

    @Override
    public String getName() {
        return name.asFormattedString();
    }

}
