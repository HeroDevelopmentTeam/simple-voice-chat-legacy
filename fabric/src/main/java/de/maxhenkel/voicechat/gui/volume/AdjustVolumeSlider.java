package de.maxhenkel.voicechat.gui.volume;


import net.minecraft.client.gui.DrawableHelper;
import de.maxhenkel.voicechat.gui.widgets.DebouncedSlider;
import de.maxhenkel.voicechat.voice.common.AudioUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class AdjustVolumeSlider extends DebouncedSlider {

    protected static final Text MUTED = new TranslatableText("message.voicechat.muted");

    protected static final double YELLOW_DB = -20D;
    protected static final double RED_DB = -6D;

    protected static final float MAXIMUM = 4F;

    protected final AdjustVolumeEntry volumeConfigEntry;

    public AdjustVolumeSlider(int id, int xIn, int yIn, int widthIn, int heightIn, AdjustVolumeEntry volumeConfigEntry) {
        super(id, xIn, yIn, widthIn, heightIn, volumeConfigEntry.get() / MAXIMUM);
        this.volumeConfigEntry = volumeConfigEntry;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        if (value <= 0D) {
            message = MUTED.asUnformattedString();
            return;
        }
        long amp = Math.round(value * MAXIMUM * 100F - 100F);
        message = new TranslatableText("message.voicechat.volume_amplification", (amp > 0F ? "+" : "") + amp + "%").asUnformattedString();
    }


    @Override
    public void mouseDragged(MinecraftClient mc, int mouseX, int mouseY) {
        super.mouseDragged(mc, mouseX, mouseY);
        double audioLevel = volumeConfigEntry.getAudioLevel();
        if (audioLevel <= AudioUtils.LOWEST_DB) {
            return;
        }
        double adjustedLevel = AudioUtils.linearToDb(getMultiplier());
        int barWidth = (int) ((double) width * AudioUtils.dbToPerc(audioLevel + adjustedLevel));
        double yellowPerc = AudioUtils.dbToPerc(YELLOW_DB);
        double redPerc = AudioUtils.dbToPerc(RED_DB);
        int greenWidth = (int) ((double) width * yellowPerc);
        int yellowWidth = (int) ((double) width * redPerc) - greenWidth;

        DrawableHelper.fill(x, y, x + Math.min(greenWidth, barWidth), y + 1, 0xFF00FF00);
        if (barWidth > greenWidth) {
            DrawableHelper.fill(x + greenWidth, y, x + Math.min(greenWidth + yellowWidth, barWidth), y + 1, 0xFFFFFF00);
            if (barWidth > greenWidth + yellowWidth) {
                DrawableHelper.fill(x + greenWidth + yellowWidth, y, x + Math.min(width, barWidth), y + 1, 0xFFFF0000);
            }
        }
    }

    @Override
    public void applyDebounced() {
        volumeConfigEntry.save(getMultiplier());
    }

    private double getMultiplier() {
        return value * MAXIMUM;
    }

    public interface AdjustVolumeEntry {
        void save(double value);

        double get();

        double getAudioLevel();
    }

}
