package de.maxhenkel.voicechat.gui.audiodevice;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

import javax.annotation.Nullable;

public class SelectMicrophoneScreen extends SelectDeviceScreen {

    public static final IChatComponent TITLE = new ChatComponentTranslation("gui.voicechat.select_microphone.title");
    public static final IChatComponent NO_MICROPHONE = new ChatComponentTranslation("message.voicechat.no_microphone").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY));

    public SelectMicrophoneScreen(@Nullable GuiScreen parent) {
        super(TITLE, parent);
    }

    @Override
    public IChatComponent getEmptyListComponent() {
        return NO_MICROPHONE;
    }

    @Override
    public AudioDeviceList createAudioDeviceList(int width, int height, int top) {
        return new MicrophoneAudioDeviceList(this, width, height, top);
    }

}
