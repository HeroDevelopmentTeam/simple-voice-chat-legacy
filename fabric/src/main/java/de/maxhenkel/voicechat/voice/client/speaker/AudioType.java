package de.maxhenkel.voicechat.voice.client.speaker;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum AudioType {

    NORMAL(new TranslatableText("message.voicechat.audio_type.normal")), REDUCED(new TranslatableText("message.voicechat.audio_type.reduced")), OFF(new TranslatableText("message.voicechat.audio_type.off"));

    private final Text component;

    AudioType(Text component) {
        this.component = component;
    }

    public Text getText() {
        return component;
    }
}
