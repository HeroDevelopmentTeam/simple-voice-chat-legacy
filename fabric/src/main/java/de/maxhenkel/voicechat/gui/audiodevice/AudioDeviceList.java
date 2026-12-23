package de.maxhenkel.voicechat.gui.audiodevice;

import de.maxhenkel.configbuilder.entry.ConfigEntry;
import de.maxhenkel.voicechat.gui.widgets.ListScreenListBase;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import de.maxhenkel.voicechat.voice.client.SoundManager;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;

import org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.Collectors;

public abstract class AudioDeviceList extends ListScreenListBase<AudioDeviceEntry> {

    public static final int CELL_HEIGHT = 36;

    @Nullable
    protected Identifier icon;
    @Nullable
    protected Text defaultDeviceText;

    @Nullable
    protected ConfigEntry<String> configEntry;

    public AudioDeviceList(int width, int height, int top) {
        super(width, height, top, CELL_HEIGHT);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        for (AudioDeviceEntry entry : children()) {
            if (!entry.isSelected()) {
                continue;
            }
            client.getSoundManager().play(PositionedSoundInstance.master(new Identifier("gui.button.press"), 1.0F));
            onSelect(entry);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected void onSelect(AudioDeviceEntry entry) {
        if (configEntry != null) {
            configEntry.set(entry.device).save();
        }
        ClientVoicechat client = ClientManager.getClient();
        if (client != null) {
            client.reloadAudio();
        }
    }

    @Override
    public void replaceEntries(Collection<AudioDeviceEntry> entries) {
        super.replaceEntries(entries);
    }

    public void setAudioDevices(Collection<String> entries) {
        replaceEntries(
                Stream.concat(Stream.of(""), entries.stream())
                        .map(s -> createAudioDeviceEntry(s, getVisibleName(s), icon, () -> isSelected(s)))
                        .collect(Collectors.toList()
                        ));
    }

    public abstract AudioDeviceEntry createAudioDeviceEntry(String device, Text name, @Nullable Identifier icon, Supplier<Boolean> isSelected);

    public boolean isSelected(String name) {
        if (configEntry == null) {
            return false;
        }
        return configEntry.get().equals(name);
    }

    public Text getVisibleName(String device) {
        if (device.isEmpty() && defaultDeviceText != null) {
            return defaultDeviceText;
        }
        return new LiteralText(SoundManager.cleanDeviceName(device));
    }

    public boolean isEmpty() {
        return children().isEmpty();
    }

}
