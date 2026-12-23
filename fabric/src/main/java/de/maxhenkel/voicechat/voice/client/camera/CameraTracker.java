package de.maxhenkel.voicechat.voice.client.camera;

import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.plugins.ClientPluginManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;

public class CameraTracker {

    private final MinecraftClient minecraft;
    private volatile CameraState state;

    public CameraTracker() {
        minecraft = MinecraftClient.getInstance();
        state = CameraState.INITIAL;
        ClientCompatibilityManager.INSTANCE.onRenderTick(this::update);
    }

    private void update() {
        CameraState cameraState = ClientPluginManager.instance().onUpdateCameraPosition();
        if (cameraState != null) {
            state = cameraState;
            return;
        }

        ClientPlayerEntity player = minecraft.player;
        if (player == null) {
            state = CameraState.INITIAL;
            return;
        }
        Entity cameraEntity = minecraft.getCameraEntity();
        state = new CameraState(
                Camera.getPosition().add(player.getPos()),
                player.yaw,
                player.getUuid(),
                player.getCameraPosVec(1F),
                cameraEntity == null ? null : cameraEntity.getUuid(),
                player.isSpectator()
        );
    }

    public CameraState getState() {
        return state;
    }

}
