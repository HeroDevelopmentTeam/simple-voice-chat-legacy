package de.maxhenkel.voicechat.gui.audiodevice;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

import org.jetbrains.annotations.Nullable;

public class SelectMicrophoneScreen extends SelectDeviceScreen {

    public static final Text TITLE = new TranslatableText("gui.voicechat.select_microphone.title");
    public static final Text NO_MICROPHONE = new TranslatableText("message.voicechat.no_microphone").setStyle(new Style().setFormatting(Formatting.GRAY));

    public SelectMicrophoneScreen(@Nullable Screen parent) {
        super(TITLE, parent);
    }

    @Override
    public Text getEmptyListComponent() {
        return NO_MICROPHONE;
    }

    @Override
    public AudioDeviceList createAudioDeviceList(int width, int height, int top) {
        return new MicrophoneAudioDeviceList(this, width, height, top);
    }

}
