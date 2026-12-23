package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.gui.audiodevice.AudioDeviceList;
import de.maxhenkel.voicechat.gui.audiodevice.SpeakerAudioDeviceList;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class SpeakerOnboardingScreen extends DeviceOnboardingScreen {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.speaker").setStyle(new Style().setBold(true));

    public SpeakerOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
    }

    @Override
    public AudioDeviceList createAudioDeviceList(int width, int height, int top) {
        return new SpeakerAudioDeviceList(width, height, top);
    }

    @Override
    public Screen getNextScreen() {
        return new MicOnboardingScreen(this);
    }

}
