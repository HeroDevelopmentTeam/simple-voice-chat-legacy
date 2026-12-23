package de.maxhenkel.voicechat.voice.server;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.PlayerManager;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ServerWorld;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public class ServerPlayerManager {

    public static final ServerPlayerManager INSTANCE = new ServerPlayerManager();

    public static void init() {
        if (!Voicechat.SERVER_CONFIG.threadedServerSupport.get()) {
            return;
        }
        CommonCompatibilityManager.INSTANCE.onPlayerLoggedIn(INSTANCE::onPlayerLoggedIn);
        CommonCompatibilityManager.INSTANCE.onPlayerLoggedOut(INSTANCE::onPlayerLoggedOut);
    }

    private volatile Set<UUID> players;

    private ServerPlayerManager() {
        players = Collections.emptySet();
    }

    private synchronized void onPlayerLoggedIn(ServerPlayerEntity player) {
        Set<UUID> newPlayers = getOnlinePlayers(player);
        newPlayers.add(player.getUuid());
        players = newPlayers;
    }

    private synchronized void onPlayerLoggedOut(ServerPlayerEntity player) {
        Set<UUID> newPlayers = getOnlinePlayers(player);
        newPlayers.remove(player.getUuid());
        players = newPlayers;
    }

    private static Set<UUID> getOnlinePlayers(ServerPlayerEntity player) {
        Set<UUID> onlinePlayers = new HashSet<>();
        for (ServerPlayerEntity onlinePlayer : player.server.getPlayerManager().getPlayers()) {
            onlinePlayers.add(onlinePlayer.getUuid());
        }
        return onlinePlayers;
    }

    public static Collection<ServerPlayerEntity> getPlayersInRange(ServerWorld level, Vec3d pos, double range, @Nullable Predicate<ServerPlayerEntity> filter) {
        return INSTANCE.getPlayersInRangeInternal(level, pos, range, filter);
    }

    private Collection<ServerPlayerEntity> getPlayersInRangeInternal(ServerWorld level, Vec3d pos, double range, @Nullable Predicate<ServerPlayerEntity> filter) {
        if (!Voicechat.SERVER_CONFIG.threadedServerSupport.get()) {
            return getPlayersInRangeDirect(level, pos, range, filter);
        }
        List<ServerPlayerEntity> nearbyPlayers = new ArrayList<>();
        PlayerManager playerList = level.getServer().getPlayerManager();
        for (UUID uuid : players) {
            ServerPlayerEntity player = playerList.getPlayer(uuid);
            if (player == null || player.world != level) {
                continue;
            }
            if (isInRange(player.getPos(), pos, range) && (filter == null || filter.test(player))) {
                nearbyPlayers.add(player);
            }
        }
        return nearbyPlayers;
    }

    private static Collection<ServerPlayerEntity> getPlayersInRangeDirect(ServerWorld level, Vec3d pos, double range, @Nullable Predicate<ServerPlayerEntity> filter) {
        List<ServerPlayerEntity> nearbyPlayers = new ArrayList<>();
        List<PlayerEntity> levelPlayers = level.playerEntities;
        for (int i = 0; i < levelPlayers.size(); i++) {
            ServerPlayerEntity player = (ServerPlayerEntity) levelPlayers.get(i);
            if (isInRange(player.getPos(), pos, range) && (filter == null || filter.test(player))) {
                nearbyPlayers.add(player);
            }
        }
        return nearbyPlayers;
    }

    public static boolean isInRange(Vec3d pos1, Vec3d pos2, double range) {
        return pos1.squaredDistanceTo(pos2) <= range * range;
    }

}
