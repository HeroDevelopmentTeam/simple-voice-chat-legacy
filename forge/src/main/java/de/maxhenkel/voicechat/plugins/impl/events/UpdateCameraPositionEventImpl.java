package de.maxhenkel.voicechat.plugins.impl.events;

import de.maxhenkel.voicechat.api.internal.events.UpdateCameraPositionEvent;
import net.minecraft.util.Vec3;

import javax.annotation.Nullable;

public class UpdateCameraPositionEventImpl extends ClientEventImpl implements UpdateCameraPositionEvent {

    @Nullable
    private Vec3 pos;
    private float yRot;

    @Override
    public boolean isCancellable() {
        return false;
    }

    @Override
    public void setCameraPosition(Vec3 pos, Vec3 forward, Vec3 up) {
        this.pos = pos;
        this.yRot = wrapDegrees((float) Math.toDegrees(Math.atan2(-forward.xCoord, forward.zCoord)));
    }

    public void setPos(@Nullable Vec3 pos) {
        this.pos = pos;
    }

    @Nullable
    public Vec3 getPos() {
        return pos;
    }

    public float getYRot() {
        return yRot;
    }

    public void setYRot(float yRot) {
        this.yRot = yRot;
    }

    public static float wrapDegrees(final float angle) {
        float normalizedAngle = angle % 360F;
        if (normalizedAngle >= 180F) {
            normalizedAngle -= 360F;
        }
        if (normalizedAngle < -180F) {
            normalizedAngle += 360F;
        }
        return normalizedAngle;
    }

}
