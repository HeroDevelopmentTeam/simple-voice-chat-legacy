package de.maxhenkel.voicechat.intercompatibility;

import de.maxhenkel.voicechat.voice.client.ClientVoicechatConnection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.network.ClientConnection;
import org.apache.commons.lang3.ArrayUtils;

import java.net.SocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class FabricClientCompatibilityManager extends ClientCompatibilityManager {

    private final MinecraftClient minecraft = MinecraftClient.getInstance();

    private final List<RenderNameplateEvent> renderNameplateEvents = new CopyOnWriteArrayList<>();
    private final List<RenderHUDEvent> renderHUDEvents = new CopyOnWriteArrayList<>();
    private final List<KeyboardEvent> keyboardEvents = new CopyOnWriteArrayList<>();
    private final List<MouseEvent> mouseEvents = new CopyOnWriteArrayList<>();
    private final List<Runnable> renderTickEvents = new CopyOnWriteArrayList<>();
    private final List<Runnable> inputEvents = new CopyOnWriteArrayList<>();
    private final List<Runnable> disconnectEvents = new CopyOnWriteArrayList<>();
    private final List<Runnable> joinWorldEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<ClientVoicechatConnection>> voicechatConnectEvents = new CopyOnWriteArrayList<>();
    private final List<Runnable> voicechatDisconnectEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<Integer>> publishServerEvents = new CopyOnWriteArrayList<>();
    private boolean changingServer;

    public void onRenderName(Entity entity, String str, double x, double y, double z, int maxDistance) {
        if (minecraft.player == null) {
            return;
        }
        renderNameplateEvents.forEach(e -> e.render(entity, str, x, y, z, maxDistance));
    }

    public void onRenderOverlay(float tickDelta) {
        renderHUDEvents.forEach(e -> e.render(tickDelta));
    }

    public void onTickKey() {
        keyboardEvents.forEach(KeyboardEvent::onKeyboardEvent);
    }

    public void onTickMouse() {
        mouseEvents.forEach(MouseEvent::onMouseEvent);
    }

    public void onClientTick() {
        inputEvents.forEach(Runnable::run);
    }

    public void onRenderTickEvent() {
        renderTickEvents.forEach(Runnable::run);
    }

    public void onDisconnect() {
        disconnectEvents.forEach(Runnable::run);
    }

    public void onJoinWorld() {
        joinWorldEvents.forEach(Runnable::run);
    }

    public void onRespawn() {
        if (changingServer) {
            changingServer = false;
            onJoinWorld();
        }
    }

    public void markChangingServer() {
        if (minecraft.player != null) {
            changingServer = true;
        }
    }

    public void onOpenPort(int port) {
        publishServerEvents.forEach(consumer -> consumer.accept(port));
    }

    @Override
    public void onRenderNamePlate(RenderNameplateEvent onRenderNamePlate) {
        renderNameplateEvents.add(onRenderNamePlate);
    }

    @Override
    public void onRenderHUD(RenderHUDEvent onRenderHUD) {
        renderHUDEvents.add(onRenderHUD);
    }

    @Override
    public void onKeyboardEvent(KeyboardEvent onKeyboardEvent) {
        keyboardEvents.add(onKeyboardEvent);
    }

    @Override
    public void onMouseEvent(MouseEvent onMouseEvent) {
        mouseEvents.add(onMouseEvent);
    }

    @Override
    public void onRenderTick(Runnable onRenderTick) {
        renderTickEvents.add(onRenderTick);
    }

    @Override
    public int getBoundKeyOf(KeyBinding keyBinding) {
        return keyBinding.getCode();
    }

    @Override
    public void onHandleKeyBinds(Runnable onHandleKeyBinds) {
        inputEvents.add(onHandleKeyBinds);
    }

    @Override
    public KeyBinding registerKeyBinding(KeyBinding keyBinding) {
        if (minecraft.options != null) {
            minecraft.options.allKeys = ArrayUtils.add(minecraft.options.allKeys, keyBinding);
        }
        return keyBinding;
    }

    @Override
    public void emitVoiceChatConnectedEvent(ClientVoicechatConnection client) {
        voicechatConnectEvents.forEach(consumer -> consumer.accept(client));
    }

    @Override
    public void emitVoiceChatDisconnectedEvent() {
        voicechatDisconnectEvents.forEach(Runnable::run);
    }

    @Override
    public void onVoiceChatConnected(Consumer<ClientVoicechatConnection> onVoiceChatConnected) {
        voicechatConnectEvents.add(onVoiceChatConnected);
    }

    @Override
    public void onVoiceChatDisconnected(Runnable onVoiceChatDisconnected) {
        voicechatDisconnectEvents.add(onVoiceChatDisconnected);
    }

    @Override
    public void emitDisconnectedEvent() {
        disconnectEvents.forEach(Runnable::run);
    }

    @Override
    public void onDisconnect(Runnable onDisconnect) {
        disconnectEvents.add(onDisconnect);
    }

    @Override
    public void onJoinWorld(Runnable onJoinWorld) {
        joinWorldEvents.add(onJoinWorld);
    }

    @Override
    public void onPublishServer(Consumer<Integer> onPublishServer) {
        publishServerEvents.add(onPublishServer);
    }

    @Override
    public SocketAddress getSocketAddress(ClientConnection connection) {
        return connection.getAddress();
    }

}
