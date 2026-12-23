package de.maxhenkel.voicechat.intercompatibility;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.net.FabricNetManager;
import de.maxhenkel.voicechat.net.NetManager;
import de.maxhenkel.voicechat.permission.FabricPermissionManager;
import de.maxhenkel.voicechat.permission.PermissionManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class FabricCommonCompatibilityManager extends CommonCompatibilityManager {

    private final List<Consumer<MinecraftServer>> serverStartingEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<MinecraftServer>> serverStoppingEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<ServerPlayerEntity>> playerLoggedInEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<ServerPlayerEntity>> playerLoggedOutEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<ServerPlayerEntity>> voicechatConnectEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<ServerPlayerEntity>> voicechatCompatibilityCheckSucceededEvents = new CopyOnWriteArrayList<>();
    private final List<Consumer<UUID>> voicechatDisconnectEvents = new CopyOnWriteArrayList<>();
    private FabricNetManager netManager;

    public void onServerStarted(MinecraftServer server) {
        serverStartingEvents.forEach(consumer -> consumer.accept(server));
    }

    public void onServerStopping(MinecraftServer server) {
        serverStoppingEvents.forEach(consumer -> consumer.accept(server));
    }

    public void onPlayerLoggedIn(ServerPlayerEntity player) {
        playerLoggedInEvents.forEach(consumer -> consumer.accept(player));
    }

    public void onPlayerLoggedOut(ServerPlayerEntity player) {
        playerLoggedOutEvents.forEach(consumer -> consumer.accept(player));
    }

    @Override
    public String getModVersion() {
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(Voicechat.MODID);
        return mod.map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("N/A");
    }

    @Override
    public String getModName() {
        Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(Voicechat.MODID);
        return mod.map(m -> m.getMetadata().getName()).orElse("Simple Voice Chat");
    }

    @Override
    public Path getGameDirectory() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public void emitServerVoiceChatConnectedEvent(ServerPlayerEntity player) {
        voicechatConnectEvents.forEach(consumer -> consumer.accept(player));
    }

    @Override
    public void emitServerVoiceChatDisconnectedEvent(UUID clientID) {
        voicechatDisconnectEvents.forEach(consumer -> consumer.accept(clientID));
    }

    @Override
    public void emitPlayerCompatibilityCheckSucceeded(ServerPlayerEntity player) {
        voicechatCompatibilityCheckSucceededEvents.forEach(consumer -> consumer.accept(player));
    }

    @Override
    public void onServerVoiceChatConnected(Consumer<ServerPlayerEntity> onVoiceChatConnected) {
        voicechatConnectEvents.add(onVoiceChatConnected);
    }

    @Override
    public void onServerVoiceChatDisconnected(Consumer<UUID> onVoiceChatDisconnected) {
        voicechatDisconnectEvents.add(onVoiceChatDisconnected);
    }

    @Override
    public void onServerStarting(Consumer<MinecraftServer> onServerStarting) {
        serverStartingEvents.add(onServerStarting);
    }

    @Override
    public void onServerStopping(Consumer<MinecraftServer> onServerStopping) {
        serverStoppingEvents.add(onServerStopping);
    }

    @Override
    public void onPlayerLoggedIn(Consumer<ServerPlayerEntity> onPlayerLoggedIn) {
        playerLoggedInEvents.add(onPlayerLoggedIn);
    }

    @Override
    public void onPlayerLoggedOut(Consumer<ServerPlayerEntity> onPlayerLoggedOut) {
        playerLoggedOutEvents.add(onPlayerLoggedOut);
    }

    @Override
    public void onPlayerHide(BiConsumer<ServerPlayerEntity, ServerPlayerEntity> onPlayerHide) {
        // Not used in 1.8.9
    }

    @Override
    public void onPlayerShow(BiConsumer<ServerPlayerEntity, ServerPlayerEntity> onPlayerShow) {
        // Not used in 1.8.9
    }

    @Override
    public void onPlayerCompatibilityCheckSucceeded(Consumer<ServerPlayerEntity> onPlayerCompatibilityCheckSucceeded) {
        voicechatCompatibilityCheckSucceededEvents.add(onPlayerCompatibilityCheckSucceeded);
    }

    @Override
    public NetManager getNetManager() {
        if (netManager == null) {
            netManager = new FabricNetManager();
        }
        return netManager;
    }

    @Override
    public boolean isDevEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public boolean isDedicatedServer() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    }

    @Override
    public List<VoicechatPlugin> loadPlugins() {
        return FabricLoader.getInstance().getEntrypoints("voicechat", VoicechatPlugin.class);
    }

    @Override
    public PermissionManager createPermissionManager() {
        return new FabricPermissionManager();
    }

    @Override
    public boolean canSee(ServerPlayerEntity player, ServerPlayerEntity other) {
        return true;
    }

}
