package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.gui.audiodevice.AudioDeviceList;
import de.maxhenkel.voicechat.gui.audiodevice.SpeakerAudioDeviceList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChatComponentTranslation;

import javax.annotation.Nullable;

public class SpeakerOnboardingScreen extends DeviceOnboardingScreen {

    private static final IChatComponent TITLE = new ChatComponentTranslation("message.voicechat.onboarding.speaker").setChatStyle(new ChatStyle().setBold(true));

    public SpeakerOnboardingScreen(@Nullable GuiScreen previous) {
        super(TITLE, previous);
    }

    @Override
    public AudioDeviceList createAudioDeviceList(int width, int height, int top) {
        return new SpeakerAudioDeviceList(width, height, top);
    }

    @Override
    public GuiScreen getNextScreen() {
        return new MicOnboardingScreen(this);
    }

}
