package de.maxhenkel.voicechat.gui.audiodevice;

import de.maxhenkel.voicechat.gui.widgets.MicTestButton;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

import org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;

public class MicrophoneAudioDeviceEntry extends AudioDeviceEntry {

    private final MicTestButton testButton;

    public MicrophoneAudioDeviceEntry(String device, Text name, @Nullable Identifier icon, Supplier<Boolean> isSelected, MicTestButton testButton) {
        super(device, name, icon, isSelected);
        this.testButton = testButton;
    }

    @Override
    public void render(int slotIndex, int left, int top, int width, int height, int mouseX, int mouseY, boolean hovered) {
        
        boolean selected = isSelected.get();
        if (selected && (hovered || testButton.isMicActive())) {
            testButton.x = left + (width - testButton.getWidth() - PADDING);
            testButton.y = top + (height - testButton.getHeight()) / 2;
            testButton.render(MinecraftClient.getInstance(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(int slotIndex, int mouseX, int mouseY, int mouseEvent, int relativeX, int relativeY) {
        if (testButton.isMouseOver(minecraft, mouseX, mouseY)) {
            testButton.onPress();
            return true;
        }
        return super.mouseClicked(slotIndex, mouseX, mouseY, mouseEvent, relativeX, relativeY);
    }

}
