package de.maxhenkel.voicechat.gui.audiodevice;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.tooltips.TestSpeakerSupplier;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.voice.client.TestSoundPlayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

import org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;

public class SpeakerAudioDeviceEntry extends AudioDeviceEntry {

    public static final Identifier SPEAKER_ICON = new Identifier(Voicechat.MODID, "textures/icons/test_speaker.png");

    private ImageButton testButton;

    public SpeakerAudioDeviceEntry(String device, Text name, @Nullable Identifier icon, Supplier<Boolean> isSelected) {
        super(device, name, icon, isSelected);

        testButton = new ImageButton(10000, 0, 0, SPEAKER_ICON, button -> {
            testButton.active = false;
            TestSoundPlayer.playTestSound(() -> {
                testButton.active = true;
            });
        }, new TestSpeakerSupplier());
    }

    @Override
    public void render(int slotIndex, int left, int top, int width, int height, int mouseX, int mouseY, boolean hovered) {
        
        boolean selected = isSelected.get();
        if (selected && hovered) {
            testButton.visible = true;
            testButton.x = left + (width - testButton.getWidth() - PADDING);
            testButton.y = top + (height - testButton.getHeight()) / 2;
            testButton.render(MinecraftClient.getInstance(), mouseX, mouseY);
        } else {
            testButton.visible = false;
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
