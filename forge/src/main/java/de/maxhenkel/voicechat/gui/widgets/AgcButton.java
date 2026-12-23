package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.SpeexManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ChatComponentTranslation;

import java.util.function.Consumer;

public class AgcButton extends BooleanConfigButton {

    private static final IChatComponent AUTO = new ChatComponentTranslation("message.voicechat.gain.auto");
    private static final IChatComponent MANUAL = new ChatComponentTranslation("message.voicechat.gain.manual").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));
    private static final IChatComponent MANUAL_WARNING = new ChatComponentTranslation("message.voicechat.gain.manual.warning").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));

    private final Consumer<Boolean> onChange;
    private final GuiScreen parent;

    public AgcButton(int id, GuiScreen parent, int x, int y, int width, int height, Consumer<Boolean> onChange) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.agc, enabled -> {
            ChatComponentTranslation translatable = new ChatComponentTranslation("message.voicechat.gain", enabled ? AUTO : MANUAL);
            if (!enabled) {
                translatable.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));
            }
            return translatable;
        });
        this.parent = parent;
        this.onChange = onChange;
        if (!SpeexManager.canUseAgc()) {
            enabled = false;
            onChange.accept(false);
        } else {
            onChange.accept(entry.get());
        }
    }

    @Override
    public void onPress() {
        super.onPress();
        onChange.accept(entry.get());
    }

    @Override
    public void renderTooltips(int mouseX, int mouseY, float delta) {
        super.renderTooltips(mouseX, mouseY, delta);
        if (!isMouseOver()) {
            return;
        }
        if (!entry.get()) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(parent, Minecraft.getMinecraft().fontRendererObj.listFormattedStringToWidth(MANUAL_WARNING.getFormattedText(), 200), mouseX, mouseY);
        }
    }

}
