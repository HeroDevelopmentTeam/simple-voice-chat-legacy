package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class DenoiserButton extends BooleanConfigButton {

    private static final Text ENABLED = new TranslatableText("message.voicechat.denoiser.on");
    private static final Text DISABLED = new TranslatableText("message.voicechat.denoiser.off");

    public DenoiserButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.denoiser, enabled -> {
            return new TranslatableText("message.voicechat.denoiser", enabled ? ENABLED : DISABLED);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            active = false;
            message = component.apply(false).asFormattedString();
        }
    }

}
