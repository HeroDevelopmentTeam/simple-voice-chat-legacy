package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

public class DisableTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslatableText DISABLE_ENABLED = new TranslatableText("message.voicechat.disable.active");
    public static final TranslatableText DISABLE_DISABLED = new TranslatableText("message.voicechat.disable.disabled");
    public static final TranslatableText DISABLE_NO_SPEAKER = new TranslatableText("message.voicechat.disable.speaker_unavailable");

    private final Screen screen;
    private final ClientPlayerStateManager stateManager;

    public DisableTooltipSupplier(Screen screen, ClientPlayerStateManager stateManager) {
        this.screen = screen;
        this.stateManager = stateManager;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (!stateManager.canEnable()) {
            tooltip.add(DISABLE_NO_SPEAKER.asUnformattedString());
        } else if (stateManager.isDisabled()) {
            tooltip.add(DISABLE_ENABLED.asUnformattedString());
        } else {
            tooltip.add(DISABLE_DISABLED.asUnformattedString());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
