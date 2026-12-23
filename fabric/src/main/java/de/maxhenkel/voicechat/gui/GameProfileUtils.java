package de.maxhenkel.voicechat.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class GameProfileUtils {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static Identifier getSkin(UUID uuid) {
        ClientPlayNetworkHandler connection = mc.getNetworkHandler();
        if (connection == null) {
            return DefaultSkinHelper.getTexture(uuid);
        }
        PlayerListEntry playerInfo = connection.getPlayerListEntry(uuid);
        if (playerInfo == null) {
            return DefaultSkinHelper.getTexture(uuid);
        }
        return playerInfo.getSkinTexture();
    }

}
