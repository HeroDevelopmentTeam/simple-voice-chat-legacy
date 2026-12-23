package de.maxhenkel.voicechat.api.internal.events;

import de.maxhenkel.voicechat.api.events.ClientEvent;
import net.minecraft.util.Vec3;

/**
 * <b>For internal use only! Do not use this!</b>
 */
public interface UpdateCameraPositionEvent extends ClientEvent {

    void setCameraPosition(Vec3 pos, Vec3 forward, Vec3 up);

}
