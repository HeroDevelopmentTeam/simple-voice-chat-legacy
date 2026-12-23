package de.maxhenkel.voicechat.gui.audiodevice;

import de.maxhenkel.voicechat.gui.widgets.MicTestButton;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.IChatComponent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class MicrophoneAudioDeviceEntry extends AudioDeviceEntry {

    private final MicTestButton testButton;

    public MicrophoneAudioDeviceEntry(String device, IChatComponent name, @Nullable ResourceLocation icon, Supplier<Boolean> isSelected, MicTestButton testButton) {
        super(device, name, icon, isSelected);
        this.testButton = testButton;
    }

    @Override
    public void drawEntry(int slotIndex, int left, int top, int width, int height, int mouseX, int mouseY, boolean hovered) {
        super.drawEntry(slotIndex, left, top, width, height, mouseX, mouseY, hovered);
        boolean selected = isSelected.get();
        if (selected && (hovered || testButton.isMicActive())) {
            testButton.xPosition = left + (width - testButton.width - PADDING);
            testButton.yPosition = top + (height - testButton.height) / 2;
            testButton.drawButton(Minecraft.getMinecraft(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mousePressed(int slotIndex, int mouseX, int mouseY, int mouseEvent, int relativeX, int relativeY) {
        if (testButton.mousePressed(minecraft, mouseX, mouseY)) {
            testButton.onPress();
            return true;
        }
        return super.mousePressed(slotIndex, mouseX, mouseY, mouseEvent, relativeX, relativeY);
    }

}
