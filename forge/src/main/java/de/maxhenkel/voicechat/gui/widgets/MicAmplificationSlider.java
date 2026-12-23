package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.voice.client.VolumeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

public class MicAmplificationSlider extends DebouncedSlider {

    public static final int GAIN_WARNING_THRESHOLD = 10;
    private static final IChatComponent GAIN_WARNING = new ChatComponentTranslation("message.voicechat.microphone_gain.warning", GAIN_WARNING_THRESHOLD).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));

    private final GuiScreen parent;

    public MicAmplificationSlider(int id, GuiScreen parent, int xIn, int yIn, int widthIn, int heightIn) {
        super(id, xIn, yIn, widthIn, heightIn, gainToValue(VoicechatClient.CLIENT_CONFIG.microphoneGain.get()));
        this.parent = parent;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        long gain = Math.round(valueToGain(value));
        ChatComponentTranslation message = new ChatComponentTranslation("message.voicechat.microphone_gain", gain);
        if (gain > GAIN_WARNING_THRESHOLD && enabled) {
            message.setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED));
        }
        displayString = message.getFormattedText();
    }

    @Override
    public void renderTooltips(int mouseX, int mouseY, float delta) {
        super.renderTooltips(mouseX, mouseY, delta);
        if (!isMouseOver()) {
            return;
        }
        long gain = Math.round(valueToGain(value));
        if (gain > GAIN_WARNING_THRESHOLD && enabled) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(parent, Minecraft.getMinecraft().fontRendererObj.listFormattedStringToWidth(GAIN_WARNING.getFormattedText(), 200), mouseX, mouseY);
        }
    }

    public void setActive(boolean active) {
        this.enabled = active;
        updateMessage();
    }

    @Override
    public void applyDebounced() {
        VoicechatClient.CLIENT_CONFIG.microphoneGain.set(valueToGain(value)).save();
    }

    private static double gainToValue(double gain) {
        return (gain - VolumeManager.MIN_GAIN) / (VolumeManager.MAX_GAIN - VolumeManager.MIN_GAIN);
    }

    private static double valueToGain(double value) {
        return value * (VolumeManager.MAX_GAIN - VolumeManager.MIN_GAIN) + VolumeManager.MIN_GAIN;
    }

}
