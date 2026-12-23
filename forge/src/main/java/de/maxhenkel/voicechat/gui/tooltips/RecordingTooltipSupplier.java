package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentTranslation;

import java.util.ArrayList;
import java.util.List;

public class RecordingTooltipSupplier implements ImageButton.TooltipSupplier {

    public static final ChatComponentTranslation RECORDING_ENABLED = new ChatComponentTranslation("message.voicechat.recording.enabled");
    public static final ChatComponentTranslation RECORDING_DISABLED = new ChatComponentTranslation("message.voicechat.recording.disabled");

    private final GuiScreen screen;

    public RecordingTooltipSupplier(GuiScreen screen) {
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
            tooltip.add(RECORDING_DISABLED.getUnformattedText());
        } else {
            tooltip.add(RECORDING_ENABLED.getUnformattedText());
        }

        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, tooltip, mouseX, mouseY);
    }

}
