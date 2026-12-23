package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentTranslation;

import java.util.ArrayList;
import java.util.List;

public class DisableTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final ChatComponentTranslation DISABLE_ENABLED = new ChatComponentTranslation("message.voicechat.disable.enabled");
    public static final ChatComponentTranslation DISABLE_DISABLED = new ChatComponentTranslation("message.voicechat.disable.disabled");
    public static final ChatComponentTranslation DISABLE_NO_SPEAKER = new ChatComponentTranslation("message.voicechat.disable.speaker_unavailable");

    private final GuiScreen screen;
    private final ClientPlayerStateManager stateManager;

    public DisableTooltipSupplier(GuiScreen screen, ClientPlayerStateManager stateManager) {
        this.screen = screen;
        this.stateManager = stateManager;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (!stateManager.canEnable()) {
            tooltip.add(DISABLE_NO_SPEAKER.getUnformattedText());
        } else if (stateManager.isDisabled()) {
            tooltip.add(DISABLE_ENABLED.getUnformattedText());
        } else {
            tooltip.add(DISABLE_DISABLED.getUnformattedText());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
