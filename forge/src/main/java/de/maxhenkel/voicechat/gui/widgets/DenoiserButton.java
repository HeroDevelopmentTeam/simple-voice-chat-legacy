package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.RNNoiseManager;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatComponentTranslation;

public class DenoiserButton extends BooleanConfigButton {

    private static final IChatComponent ENABLED = new ChatComponentTranslation("message.voicechat.denoiser.on");
    private static final IChatComponent DISABLED = new ChatComponentTranslation("message.voicechat.denoiser.off");

    public DenoiserButton(int id, int x, int y, int width, int height) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.denoiser, enabled -> {
            return new ChatComponentTranslation("message.voicechat.denoiser", enabled ? ENABLED : DISABLED);
        });
        if (!RNNoiseManager.canUseDenoiser()) {
            enabled = false;
            displayString = component.apply(false).getFormattedText();
        }
    }

}
