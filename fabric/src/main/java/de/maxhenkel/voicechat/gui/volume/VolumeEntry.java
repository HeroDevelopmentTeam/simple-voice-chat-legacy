package de.maxhenkel.voicechat.gui.volume;


import net.minecraft.client.gui.DrawableHelper;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class VolumeEntry extends ListScreenEntryBase {

    protected static final Text OTHER_VOLUME = new TranslatableText("message.voicechat.other_volume");
    protected static final Text OTHER_VOLUME_DESCRIPTION = new TranslatableText("message.voicechat.other_volume.description");
    protected static final Identifier OTHER_VOLUME_ICON = new Identifier(Voicechat.MODID, "textures/icons/other_volume.png");

    protected static final int SKIN_SIZE = 24;
    protected static final int PADDING = 4;
    protected static final int BG_FILL = VoiceChatScreenBase.color(255, 74, 74, 74);
    protected static final int PLAYER_NAME_COLOR = VoiceChatScreenBase.color(255, 255, 255, 255);

    protected final MinecraftClient minecraft;
    protected final AdjustVolumesScreen screen;
    protected final AdjustVolumeSlider volumeSlider;

    public VolumeEntry(AdjustVolumesScreen screen, AdjustVolumeSlider.AdjustVolumeEntry entry) {
        this.minecraft = MinecraftClient.getInstance();
        this.screen = screen;
        this.volumeSlider = new AdjustVolumeSlider(0, 0, 0, 100, 20, entry);
        this.children.add(volumeSlider);
    }

    @Override
    public void render(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        selected = isSelected;
        int skinX = x + PADDING;
        int skinY = y + (slotHeight - SKIN_SIZE) / 2;
        int textX = skinX + SKIN_SIZE + PADDING;
        int textY = y + (slotHeight - minecraft.textRenderer.fontHeight) / 2;

        DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL);

        renderElement(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected, 0F, skinX, skinY, textX, textY);

        volumeSlider.x = x + (listWidth - volumeSlider.getWidth() - PADDING);
        volumeSlider.y = y + (slotHeight - volumeSlider.getHeight()) / 2;
        volumeSlider.render(minecraft, mouseX, mouseY);
    }

    public abstract void renderElement(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected, float partialTicks, int skinX, int skinY, int textX, int textY);

}
