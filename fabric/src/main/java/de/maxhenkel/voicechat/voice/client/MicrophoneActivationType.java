package de.maxhenkel.voicechat.voice.client;

import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum MicrophoneActivationType {

    PTT(new TranslatableText("message.voicechat.activation_type.ptt")), VOICE(new TranslatableText("message.voicechat.activation_type.voice"));

    private final Text component;

    MicrophoneActivationType(Text component) {
        this.component = component;
    }

    public Text getText() {
        return component;
    }
}
