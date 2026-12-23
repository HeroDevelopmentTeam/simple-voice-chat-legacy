package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class TestSpeakerSupplier implements ImageButton.TooltipSupplier {

    public static final Text TEST_SPEAKER = new TranslatableText("message.voicechat.test_speaker");

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if (screen == null) {
            return;
        }
        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, java.util.Collections.singletonList(TEST_SPEAKER.asUnformattedString()), mouseX, mouseY);
    }
}
