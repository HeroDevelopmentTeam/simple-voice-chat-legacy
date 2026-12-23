package de.maxhenkel.voicechat.voice.client.speaker;

import net.minecraft.util.math.Vec3d;

import org.jetbrains.annotations.Nullable;

public interface Speaker {

    void open() throws SpeakerException;

    void play(short[] data, float volume, @Nullable Vec3d position, @Nullable String category, float maxDistance);

    default void play(short[] data, float volume, @Nullable String category) {
        play(data, volume, null, category, 0F);
    }

    void close();

}
