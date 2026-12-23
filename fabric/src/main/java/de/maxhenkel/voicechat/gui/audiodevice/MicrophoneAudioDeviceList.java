package de.maxhenkel.voicechat.gui.audiodevice;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.ScreenBase;
import de.maxhenkel.voicechat.gui.widgets.MicTestButton;
import de.maxhenkel.voicechat.voice.client.microphone.MicrophoneManager;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;
import java.util.function.Supplier;

public class MicrophoneAudioDeviceList extends AudioDeviceList {

    public static final Identifier MICROPHONE_ICON = new Identifier(Voicechat.MODID, "textures/icons/microphone.png");
    public static final Text DEFAULT_MICROPHONE = new TranslatableText("message.voicechat.default_microphone");

    private final MicTestButton micTestButton;

    public MicrophoneAudioDeviceList(ScreenBase screen, int width, int height, int top) {
        super(width, height, top);
        defaultDeviceText = DEFAULT_MICROPHONE;
        icon = MICROPHONE_ICON;
        configEntry = VoicechatClient.CLIENT_CONFIG.microphone;

        micTestButton = new MicTestButton(10000, 0, 0, true);

        setAudioDevices(MicrophoneManager.deviceNames());
    }

    @Override
    public void render(int mouseXIn, int mouseYIn, float partialTicks) {
        super.render(mouseXIn, mouseYIn, partialTicks);
        micTestButton.updateLastRender();
    }

    @Override
    public AudioDeviceEntry createAudioDeviceEntry(String device, Text name, @Nullable Identifier icon, Supplier<Boolean> isSelected) {
        return new MicrophoneAudioDeviceEntry(device, name, icon, isSelected, micTestButton);
    }

}
