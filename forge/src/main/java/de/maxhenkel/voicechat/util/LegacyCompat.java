package de.maxhenkel.voicechat.util;

import io.netty.handler.codec.DecoderException;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.IChatComponent;

public class LegacyCompat {

    public static void sendStatusMessage(EntityPlayerMP player, IChatComponent message, boolean actionBar) {
        if (actionBar) {
            player.playerNetServerHandler.sendPacket(new S02PacketChat(message, (byte) 2));
        } else {
            player.addChatMessage(message);
        }
    }

    public static void sendClientStatusMessage(IChatComponent message, boolean actionBar) {
        if (actionBar) {
            net.minecraft.client.Minecraft.getMinecraft().ingameGUI.setRecordPlaying(message.getFormattedText(), false);
        } else if (net.minecraft.client.Minecraft.getMinecraft().thePlayer != null) {
            net.minecraft.client.Minecraft.getMinecraft().thePlayer.addChatMessage(message);
        }
    }

    public static void drawHoveringText(GuiScreen screen, java.util.List<String> textLines, int x, int y) {
        if (textLines == null || textLines.isEmpty()) {
            return;
        }
        FontRenderer font = net.minecraft.client.Minecraft.getMinecraft().fontRendererObj;
        net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(textLines, x, y, screen.width, screen.height, -1, font);
        GlStateManager.disableLighting();
        RenderHelper.disableStandardItemLighting();
    }

    public static byte[] readByteArray(PacketBuffer buf, int maxSize) {
        int i = buf.readVarIntFromBuffer();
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
