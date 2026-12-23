package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

public class MuteTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslatableText MUTE_UNMUTED = new TranslatableText("message.voicechat.mute.disabled");
    public static final TranslatableText MUTE_MUTED = new TranslatableText("message.voicechat.mute.active");
    public static final TranslatableText MUTE_DISABLED_PTT = new TranslatableText("message.voicechat.mute.disabled_ptt");

    private Screen screen;
    private ClientPlayerStateManager stateManager;

    public MuteTooltipSupplier(Screen screen, ClientPlayerStateManager stateManager) {
        this.screen = screen;
        this.stateManager = stateManager;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (!canMuteMic()) {
            tooltip.add(MUTE_DISABLED_PTT.asUnformattedString());
        } else if (stateManager.isMuted()) {
            tooltip.add(MUTE_MUTED.asUnformattedString());
        } else {
            tooltip.add(MUTE_UNMUTED.asUnformattedString());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

    public static boolean canMuteMic() {
        return VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.VOICE);
    }

}
