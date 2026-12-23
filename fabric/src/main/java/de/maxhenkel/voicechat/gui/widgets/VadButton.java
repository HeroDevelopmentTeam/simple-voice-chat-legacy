package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class VadButton extends BooleanConfigButton {

    private static final Text AUTO = new TranslatableText("message.voicechat.voice_activation_detection.auto");
    private static final Text MANUAL = new TranslatableText("message.voicechat.voice_activation_detection.manual");

    public VadButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.vad, e -> {
            return new TranslatableText("message.voicechat.voice_activation_detection", e ? AUTO : MANUAL);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            active = false;
            message = component.apply(false).asFormattedString();
        }
    }

}
