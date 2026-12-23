package de.maxhenkel.voicechat.gui.tooltips;

import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatComponentTranslation;

public class TestSpeakerSupplier implements ImageButton.TooltipSupplier {

    public static final IChatComponent TEST_SPEAKER = new ChatComponentTranslation("message.voicechat.test_speaker");

    @Override
    public void onTooltip(ImageButton button, int mouseX, int mouseY) {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (screen == null) {
            return;
        }
        de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(screen, java.util.Collections.singletonList(TEST_SPEAKER.getUnformattedText()), mouseX, mouseY);
    }
}
