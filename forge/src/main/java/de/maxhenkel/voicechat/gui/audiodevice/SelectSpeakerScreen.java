package de.maxhenkel.voicechat.gui.audiodevice;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;

import javax.annotation.Nullable;

public class SelectSpeakerScreen extends SelectDeviceScreen {

    public static final IChatComponent TITLE = new ChatComponentTranslation("gui.voicechat.select_speaker.title");
    public static final IChatComponent NO_SPEAKER = new ChatComponentTranslation("message.voicechat.no_speaker").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GRAY));

    public SelectSpeakerScreen(@Nullable GuiScreen parent) {
        super(TITLE, parent);
    }

    @Override
    public IChatComponent getEmptyListComponent() {
        return NO_SPEAKER;
    }

    @Override
    public AudioDeviceList createAudioDeviceList(int width, int height, int top) {
        return new SpeakerAudioDeviceList(width, height, top);
    }

}
