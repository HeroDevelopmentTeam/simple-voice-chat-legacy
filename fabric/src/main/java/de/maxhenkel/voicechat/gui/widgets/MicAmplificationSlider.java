package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.voice.client.VolumeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

public class MicAmplificationSlider extends DebouncedSlider {

    public static final int GAIN_WARNING_THRESHOLD = 10;
    private static final Text GAIN_WARNING = new TranslatableText("message.voicechat.microphone_gain.warning", GAIN_WARNING_THRESHOLD).setStyle(new Style().setFormatting(Formatting.RED));

    private final Screen parent;

    public MicAmplificationSlider(int id, Screen parent, int xIn, int yIn, int widthIn, int heightIn) {
        super(id, xIn, yIn, widthIn, heightIn, gainToValue(VoicechatClient.CLIENT_CONFIG.microphoneGain.get()));
        this.parent = parent;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        long gain = Math.round(valueToGain(value));
        TranslatableText message = new TranslatableText("message.voicechat.microphone_gain", gain);
        if (gain > GAIN_WARNING_THRESHOLD && active) {
            message.setStyle(new Style().setFormatting(Formatting.RED));
        }
        this.message = message.asFormattedString();
    }

    @Override
    public void renderTooltips(int mouseX, int mouseY, float delta) {
        super.renderTooltips(mouseX, mouseY, delta);
        if (!isHovered()) {
            return;
        }
        long gain = Math.round(valueToGain(value));
        if (gain > GAIN_WARNING_THRESHOLD && active) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(parent, MinecraftClient.getInstance().textRenderer.wrapLines(GAIN_WARNING.asFormattedString(), 200), mouseX, mouseY);
        }
    }

    public void setActive(boolean active) {
        this.active = active;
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
