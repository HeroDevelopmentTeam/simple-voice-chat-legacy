package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatComponentTranslation;

public class VadButton extends BooleanConfigButton {

    private static final IChatComponent AUTO = new ChatComponentTranslation("message.voicechat.voice_activation_detection.auto");
    private static final IChatComponent MANUAL = new ChatComponentTranslation("message.voicechat.voice_activation_detection.manual");

    public VadButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.vad, e -> {
            return new ChatComponentTranslation("message.voicechat.voice_activation_detection", e ? AUTO : MANUAL);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            enabled = false;
            displayString = component.apply(false).getFormattedText();
        }
    }

}
