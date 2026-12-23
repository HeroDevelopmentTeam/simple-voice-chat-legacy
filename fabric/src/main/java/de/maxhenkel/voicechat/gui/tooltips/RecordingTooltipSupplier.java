package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

import java.util.ArrayList;
import java.util.List;

public class RecordingTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final TranslatableText RECORDING_ENABLED = new TranslatableText("message.voicechat.recording.active");
    public static final TranslatableText RECORDING_DISABLED = new TranslatableText("message.voicechat.recording.disabled");

    private final Screen screen;

    public RecordingTooltipSupplier(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        ClientVoicechat client = ClientManager.getClient();
        if (client == null) {
            return;
        }

        List<String> tooltip = new ArrayList<>();

        if (client.getRecorder() == null) {
            tooltip.add(RECORDING_DISABLED.asUnformattedString());
        } else {
            tooltip.add(RECORDING_ENABLED.asUnformattedString());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
