package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

public class HideGroupHudTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslatableText SHOW_GROUP_HUD_ENABLED = new TranslatableText("message.voicechat.show_group_hud.active");
    public static final TranslatableText SHOW_GROUP_HUD_DISABLED = new TranslatableText("message.voicechat.show_group_hud.disabled");


    private final Screen screen;

    public HideGroupHudTooltipSupplier(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        List<String> tooltip = new ArrayList<>();

        if (VoicechatClient.CLIENT_CONFIG.showGroupHud.get()) {
            tooltip.add(SHOW_GROUP_HUD_ENABLED.asUnformattedString());
        } else {
            tooltip.add(SHOW_GROUP_HUD_DISABLED.asUnformattedString());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
