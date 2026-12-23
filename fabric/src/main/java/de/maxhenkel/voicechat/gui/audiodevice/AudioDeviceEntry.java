package de.maxhenkel.voicechat.gui.audiodevice;


import net.minecraft.client.gui.DrawableHelper;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

import org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;

public class AudioDeviceEntry extends ListScreenEntryBase {

    protected static final Identifier SELECTED = new Identifier(Voicechat.MODID, "textures/icons/device_selected.png");

    protected static final int PADDING = 4;
    protected static final int BG_FILL = VoiceChatScreenBase.color(255, 74, 74, 74);
    protected static final int BG_FILL_HOVERED = VoiceChatScreenBase.color(255, 90, 90, 90);
    protected static final int BG_FILL_SELECTED = VoiceChatScreenBase.color(255, 40, 40, 40);
    protected static final int DEVICE_NAME_COLOR = VoiceChatScreenBase.color(255, 255, 255, 255);

    protected final MinecraftClient minecraft;
    protected final String device;
    protected final Text name;
    @Nullable
    protected final Identifier icon;
    protected final Supplier<Boolean> isSelected;

    public AudioDeviceEntry(String device, Text name, @Nullable Identifier icon, Supplier<Boolean> isSelected) {
        this.device = device;
        this.icon = icon;
        this.isSelected = isSelected;
        this.name = name;
        this.minecraft = MinecraftClient.getInstance();
    }

    @Override
    public void render(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean hovered) {
        
        boolean selected = isSelected.get();
        if (selected) {
            DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL_SELECTED);
        } else if (hovered) {
            DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL_HOVERED);
        } else {
            DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL);
        }
        GlStateManager.color(1F, 1F, 1F, 1F);

        if (icon != null) {
            minecraft.getTextureManager().bindTexture(icon);
            Screen.drawTexture(x + PADDING, y + slotHeight / 2 - 8, 16, 16, 16, 16, 16, 16);
        }
        if (selected) {
            minecraft.getTextureManager().bindTexture(SELECTED);
            Screen.drawTexture(x + PADDING, y + slotHeight / 2 - 8, 16, 16, 16, 16, 16, 16);
        }

        float deviceWidth = MinecraftClient.getInstance().textRenderer.getStringWidth(name.asFormattedString());
        float space = listWidth - PADDING - 16 - PADDING - PADDING;
        float scale = Math.min(space / deviceWidth, 1F);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + PADDING + 16 + PADDING, y + slotHeight / 2 - (MinecraftClient.getInstance().textRenderer.fontHeight * scale) / 2, 0D);
        GlStateManager.scale(scale, scale, 1F);

        MinecraftClient.getInstance().textRenderer.draw(name.asFormattedString(), 0, 0, DEVICE_NAME_COLOR);
        GlStateManager.popMatrix();
    }

    public String getDevice() {
        return device;
    }
}
