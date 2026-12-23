package de.maxhenkel.voicechat.util;

import io.netty.handler.codec.DecoderException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;
import com.mojang.blaze3d.platform.GlStateManager;

import java.util.List;

public class LegacyCompat {

    public static void sendStatusMessage(ServerPlayerEntity player, Text message, boolean actionBar) {
        if (actionBar) {
            player.networkHandler.sendPacket(new ChatMessageS2CPacket(message, (byte) 2));
        } else {
            player.sendMessage(message);
        }
    }

    public static void sendClientStatusMessage(Text message, boolean actionBar) {
        if (actionBar) {
            MinecraftClient.getInstance().inGameHud.setOverlayMessage(message.asFormattedString(), false);
        } else if (MinecraftClient.getInstance().player != null) {
            MinecraftClient.getInstance().player.sendMessage(message);
        }
    }

    public static void drawHoveringText(Screen screen, List<String> textLines, int x, int y) {
        if (textLines == null || textLines.isEmpty()) {
            return;
        }
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int maxWidth = 0;
        for (String line : textLines) {
            int w = font.getStringWidth(line);
            if (w > maxWidth) {
                maxWidth = w;
            }
        }
        int drawX = x + 12;
        int drawY = y - 12;
        int totalHeight = 8;
        if (textLines.size() > 1) {
            totalHeight += 2 + (textLines.size() - 1) * 10;
        }
        if (drawX + maxWidth > screen.width) {
            drawX -= 28 + maxWidth;
        }
        if (drawY + totalHeight + 6 > screen.height) {
            drawY = screen.height - totalHeight - 6;
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableLighting();
        GlStateManager.disableDepthTest();
        int bg = 0xF0100010;
        int borderTop = 0x505000FF;
        int borderBottom = 0x5028007F;
        DrawableHelper.fill(drawX - 3, drawY - 4, drawX + maxWidth + 3, drawY - 3, bg);
        DrawableHelper.fill(drawX - 3, drawY + totalHeight + 3, drawX + maxWidth + 3, drawY + totalHeight + 4, bg);
        DrawableHelper.fill(drawX - 3, drawY - 3, drawX + maxWidth + 3, drawY + totalHeight + 3, bg);
        DrawableHelper.fill(drawX - 4, drawY - 3, drawX - 3, drawY + totalHeight + 3, bg);
        DrawableHelper.fill(drawX + maxWidth + 3, drawY - 3, drawX + maxWidth + 4, drawY + totalHeight + 3, bg);
        DrawableHelper.fill(drawX - 3, drawY - 3 + 1, drawX - 3 + 1, drawY + totalHeight + 3 - 1, borderTop);
        DrawableHelper.fill(drawX + maxWidth + 2, drawY - 3 + 1, drawX + maxWidth + 3, drawY + totalHeight + 3 - 1, borderTop);
        DrawableHelper.fill(drawX - 3, drawY - 3, drawX + maxWidth + 3, drawY - 3 + 1, borderTop);
        DrawableHelper.fill(drawX - 3, drawY + totalHeight + 2, drawX + maxWidth + 3, drawY + totalHeight + 3, borderBottom);
        for (int i = 0; i < textLines.size(); i++) {
            font.drawWithShadow(textLines.get(i), drawX, drawY, -1);
            if (i == 0) {
                drawY += 2;
            }
            drawY += 10;
        }
        GlStateManager.enableDepthTest();
        GlStateManager.enableRescaleNormal();
    }

    public static byte[] readByteArray(PacketByteBuf buf, int maxSize) {
        int i = buf.readVarInt();
        if (i > maxSize) {
            throw new DecoderException("ByteArray with size " + i + " is bigger than allowed " + maxSize);
        }
        if (i < 0) {
            throw new DecoderException("ByteArray with negative size " + i);
        }
        byte[] bytes = new byte[i];
        buf.readBytes(bytes);
        return bytes;
    }

}
