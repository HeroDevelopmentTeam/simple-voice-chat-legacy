package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentTranslation;

import java.util.ArrayList;
import java.util.List;

public class MuteTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final ChatComponentTranslation MUTE_UNMUTED = new ChatComponentTranslation("message.voicechat.mute.disabled");
    public static final ChatComponentTranslation MUTE_MUTED = new ChatComponentTranslation("message.voicechat.mute.enabled");
    public static final ChatComponentTranslation MUTE_DISABLED_PTT = new ChatComponentTranslation("message.voicechat.mute.disabled_ptt");

    private GuiScreen screen;
    private ClientPlayerStateManager stateManager;

    public MuteTooltipSupplier(GuiScreen screen, ClientPlayerStateManager stateManager) {
        this.screen = screen;
        this.stateManager = stateManager;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (!canMuteMic()) {
            tooltip.add(MUTE_DISABLED_PTT.getUnformattedText());
        } else if (stateManager.isMuted()) {
            tooltip.add(MUTE_MUTED.getUnformattedText());
        } else {
            tooltip.add(MUTE_UNMUTED.getUnformattedText());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

    public static boolean canMuteMic() {
        return VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.VOICE);
    }

}
