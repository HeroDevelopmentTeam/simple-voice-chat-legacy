package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

public class HideTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslatableText HIDE_ICONS_ENABLED = new TranslatableText("message.voicechat.hide_icons.active");
    public static final TranslatableText HIDE_ICONS_DISABLED = new TranslatableText("message.voicechat.hide_icons.disabled");

    private final Screen screen;

    public HideTooltipSupplier(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (VoicechatClient.CLIENT_CONFIG.hideIcons.get()) {
            tooltip.add(HIDE_ICONS_ENABLED.asUnformattedString());
        } else {
            tooltip.add(HIDE_ICONS_DISABLED.asUnformattedString());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
