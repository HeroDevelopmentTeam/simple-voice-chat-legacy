package de.maxhenkel.voicechat.voice.client;

import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.util.*;
import net.minecraft.text.*;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent;

import org.jetbrains.annotations.Nullable;

public class ChatUtils {

    public static void sendModErrorMessage(String translationKey, @Nullable String errorMessage) {
        Style style = new Style().setFormatting(Formatting.RED);
        if (errorMessage != null) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText(errorMessage).setStyle(new Style().setFormatting(Formatting.RED))));
        }
        Text message = wrapInSquareBrackets(new LiteralText(CommonCompatibilityManager.INSTANCE.getModName()))
                .setStyle(new Style().setFormatting(Formatting.GREEN))
                .append(" ")
                .append(new TranslatableText(translationKey).setStyle(style));
        sendPlayerMessage(message);
    }

    private static Text wrapInSquareBrackets(Text component) {
        return new LiteralText("[").append(component).append("]");
    }

    public static void sendModErrorMessage(String translationKey, @Nullable Exception e) {
        sendModErrorMessage(translationKey, e == null ? null : e.getMessage());
    }

    public static void sendModErrorMessage(String translationKey) {
        sendModErrorMessage(translationKey, (String) null);
    }

    public static void sendModMessage(Text message) {
        sendPlayerMessage(createModMessage(message));
    }

    public static Text createModMessage(Text message) {
        return new LiteralText("")
                .append(wrapInSquareBrackets(new LiteralText(CommonCompatibilityManager.INSTANCE.getModName())).setStyle(new Style().setFormatting(Formatting.GREEN)))
                .append(" ")
                .append(message);
    }

    public static void sendPlayerMessage(Text component) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }
        player.sendMessage(component);
    }
}
