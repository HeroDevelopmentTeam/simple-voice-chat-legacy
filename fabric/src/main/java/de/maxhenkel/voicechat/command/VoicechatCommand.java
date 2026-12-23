package de.maxhenkel.voicechat.command;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import de.maxhenkel.voicechat.permission.PermissionManager;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import de.maxhenkel.voicechat.voice.server.ClientConnection;
import de.maxhenkel.voicechat.voice.server.Group;
import de.maxhenkel.voicechat.voice.server.PingManager;
import de.maxhenkel.voicechat.voice.server.Server;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Style;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;

import org.jetbrains.annotations.Nullable;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class VoicechatCommand extends AbstractCommand {

    public static final String VOICECHAT_COMMAND = "voicechat";

    @Override
    public String getCommandName() {
        return VOICECHAT_COMMAND;
    }

    @Override
    public String getUsageTranslationKey(CommandSource sender) {
        return "/voicechat <help|test|invite|join|leave>";
    }

    @Override
    public boolean isAccessible(CommandSource sender) {
        return true;
    }

    @Override
    public void execute(CommandSource commandSender, String[] args) throws CommandException {
        if (checkNoVoicechat(commandSender)) {
            return;
        }
        if (!(commandSender instanceof ServerPlayerEntity)) {
            return;
        }

        ServerPlayerEntity sender = (ServerPlayerEntity) commandSender;

        if (args.length >= 1) {
            if (args[0].equalsIgnoreCase("help")) {
                helpCommand(sender, args);
                return;
            } else if (args[0].equalsIgnoreCase("test")) {
                if (PermissionManager.INSTANCE.ADMIN_PERMISSION.hasPermission(sender)) {
                    testCommand(sender, args);
                    return;
                }
            } else if (args[0].equalsIgnoreCase("invite")) {
                inviteCommand(sender, args);
                return;
            } else if (args[0].equalsIgnoreCase("join")) {
                joinCommand(sender, args);
                return;
            } else if (args[0].equalsIgnoreCase("leave")) {
                leaveCommand(sender);
                return;
            }
        }
        helpCommand(sender, args);
    }

    private boolean helpCommand(ServerPlayerEntity commandSender, String[] args) {
        commandSender.sendMessage(new LiteralText("/voicechat [help]"));
        commandSender.sendMessage(new LiteralText("/voicechat [test] <target>"));
        commandSender.sendMessage(new LiteralText("/voicechat [invite] <target>"));
        commandSender.sendMessage(new LiteralText("/voicechat [join] <group> [<password>]"));
        commandSender.sendMessage(new LiteralText("/voicechat [leave]"));
        return true;
    }

    private boolean testCommand(ServerPlayerEntity commandSender, String[] args) {
        if (args.length < 2) {
            return false;
        }

        ServerPlayerEntity player = MinecraftServer.getServer().getPlayerManager().getPlayer(args[1]);

        if (player == null) {
            commandSender.sendMessage(new TranslatableText("commands.generic.player.notFound", args[1]));
            return true;
        }

        if (!Voicechat.SERVER.isCompatible(player)) {
            commandSender.sendMessage(new TranslatableText("message.voicechat.player_no_voicechat", player.getName().asUnformattedString(), new LiteralText(CommonCompatibilityManager.INSTANCE.getModName())));
            return true;
        }

        ClientConnection clientConnection = Voicechat.SERVER.getServer().getConnections().get(player.getUuid());

        if (clientConnection == null) {
            commandSender.sendMessage(new TranslatableText("message.voicechat.client_not_connected"));
            return true;
        }

        try {
            commandSender.sendMessage(new TranslatableText("message.voicechat.sending_ping"));
            Voicechat.SERVER.getServer().getPingManager().sendPing(clientConnection, 500, 10, new PingManager.PingListener() {

                @Override
                public void onPong(int attempts, long pingMilliseconds) {
                    if (attempts <= 1) {
                        commandSender.sendMessage(new TranslatableText("message.voicechat.ping_received", new LiteralText(String.valueOf(pingMilliseconds))));
                    } else {
                        commandSender.sendMessage(new TranslatableText("message.voicechat.ping_received_attempt", new LiteralText(String.valueOf(pingMilliseconds)), new LiteralText(String.valueOf(attempts))));
                    }
                }

                @Override
                public void onFailedAttempt(int attempts) {
                    commandSender.sendMessage(new TranslatableText("message.voicechat.ping_retry"));
                }

                @Override
                public void onTimeout(int attempts) {
                    commandSender.sendMessage(new TranslatableText("message.voicechat.ping_timed_out", new LiteralText(String.valueOf(attempts))));
                }
            });
            commandSender.sendMessage(new TranslatableText("message.voicechat.ping_sent_waiting"));
        } catch (Exception e) {
            commandSender.sendMessage(new TranslatableText("message.voicechat.failed_to_send_ping", new LiteralText(String.valueOf(e.getMessage()))));
            Voicechat.LOGGER.warn("Failed to send ping", e);
        }
        return true;
    }

    private boolean inviteCommand(ServerPlayerEntity commandSender, String[] args) {
        if (args.length < 2) {
            return false;
        }

        ServerPlayerEntity player = parsePlayer(commandSender, args[1]);

        if (player == null) {
            commandSender.sendMessage(new TranslatableText("commands.generic.player.notFound", args[1]));
            return true;
        }

        PlayerState state = Voicechat.SERVER.getServer().getPlayerStateManager().getState(commandSender.getUuid());

        if (state == null || !state.hasGroup()) {
            commandSender.sendMessage(new TranslatableText("message.voicechat.not_in_group"));
            return true;
        }

        Group group = Voicechat.SERVER.getServer().getGroupManager().getGroup(state.getGroup());
        if (group == null) {
            return true;
        }

        if (!Voicechat.SERVER.isCompatible(player)) {
            commandSender.sendMessage(new TranslatableText("message.voicechat.player_no_voicechat", player.getName().asUnformattedString(), new LiteralText(CommonCompatibilityManager.INSTANCE.getModName())));
            return true;
        }

        String passwordSuffix = group.getPassword() == null ? "" : String.format(" \"%s\"", group.getPassword().replace("\\", "\\\\").replace("\"", "\\\""));
        player.sendMessage(new TranslatableText("message.voicechat.invite",
                new LiteralText(commandSender.getName().asUnformattedString()),
                new LiteralText(group.getName()).setStyle(new Style().setFormatting(Formatting.GRAY)),
                new LiteralText("[").append(
                        new TranslatableText("message.voicechat.accept_invite")
                                .setStyle(new Style()
                                        .setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/voicechat join " + group.getId().toString() + passwordSuffix))
                                        .setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableText("message.voicechat.accept_invite.hover")))
                                        .setFormatting(Formatting.GREEN)
                                ).append("]").setStyle(new Style().setFormatting(Formatting.GREEN))
                )));
        commandSender.sendMessage(new TranslatableText("message.voicechat.invite_successful", new LiteralText(player.getName().asUnformattedString())));

        return true;
    }

    private boolean joinCommand(ServerPlayerEntity player, String[] args) {
        String input = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
        if (input.isEmpty()) {
            return false;
        }

        UUID groupUUID;
        int groupEnd;
        if (input.startsWith("\"")) {
            StringBuilder groupName = new StringBuilder();
            groupEnd = readQuoted(input, groupName);
            groupUUID = getGroupUUID(player, Voicechat.SERVER.getServer(), groupName.toString());
        } else {
            groupEnd = input.indexOf(' ');
            if (groupEnd < 0) {
                groupEnd = input.length();
            }
            String group = input.substring(0, groupEnd);
            try {
                groupUUID = UUID.fromString(group);
            } catch (Exception e) {
                groupUUID = getGroupUUID(player, Voicechat.SERVER.getServer(), group);
            }
        }

        if (groupUUID == null) {
            return true;
        }

        String rest = input.substring(groupEnd).trim();
        String password = null;
        if (rest.startsWith("\"")) {
            StringBuilder sb = new StringBuilder();
            readQuoted(rest, sb);
            password = sb.toString();
        } else if (!rest.isEmpty()) {
            password = rest;
        }

        joinGroup(player, groupUUID, password);
        return true;
    }

    private static int readQuoted(String input, StringBuilder value) {
        int i = 1;
        for (; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '"') {
                return i + 1;
            }
            if (c == '\\' && i + 1 < input.length()) {
                i++;
                c = input.charAt(i);
            }
            value.append(c);
        }
        return i;
    }

    private UUID getGroupUUID(ServerPlayerEntity player, Server server, String groupName) {
        List<Group> groups = server.getGroupManager().getGroups().values().stream().filter(group -> group.getName().equals(groupName)).collect(Collectors.toList());

        if (groups.isEmpty()) {
            player.sendMessage(new TranslatableText("message.voicechat.group_does_not_exist"));
            return null;
        }

        if (groups.size() > 1) {
            player.sendMessage(new TranslatableText("message.voicechat.group_name_not_unique"));
            return null;
        }

        return groups.get(0).getId();
    }

    private static void joinGroup(ServerPlayerEntity player, UUID groupID, @Nullable String password) {
        if (!Voicechat.SERVER_CONFIG.groupsEnabled.get()) {
            player.sendMessage(new TranslatableText("message.voicechat.groups_disabled"));
            return;
        }

        Server server = Voicechat.SERVER.getServer();

        if (!PermissionManager.INSTANCE.GROUPS_PERMISSION.hasPermission(player)) {
            player.sendMessage(new TranslatableText("message.voicechat.no_group_permission"));
            return;
        }

        Group group = server.getGroupManager().getGroup(groupID);

        if (group == null) {
            player.sendMessage(new TranslatableText("message.voicechat.group_does_not_exist"));
            return;
        }

        server.getGroupManager().joinGroup(group, player, password);
        player.sendMessage(new TranslatableText("message.voicechat.join_successful", new LiteralText(group.getName()).setStyle(new Style().setFormatting(Formatting.GREEN))));
    }

    private boolean leaveCommand(ServerPlayerEntity player) {
        if (!Voicechat.SERVER_CONFIG.groupsEnabled.get()) {
            player.sendMessage(new TranslatableText("message.voicechat.groups_disabled"));
            return true;
        }

        Server server = Voicechat.SERVER.getServer();
        PlayerState state = server.getPlayerStateManager().getState(player.getUuid());
        if (state == null || !state.hasGroup()) {
            player.sendMessage(new TranslatableText("message.voicechat.not_in_group"));
            return true;
        }

        server.getGroupManager().leaveGroup(player);
        player.sendMessage(new TranslatableText("message.voicechat.leave_successful"));
        return true;
    }

    private static boolean checkNoVoicechat(CommandSource commandSender) {
        if (commandSender instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity) commandSender;
            if (Voicechat.SERVER.isCompatible(player)) {
                return false;
            }
            commandSender.sendMessage(new LiteralText(String.format(Voicechat.TRANSLATIONS.voicechatNeededForCommandMessage.get(), CommonCompatibilityManager.INSTANCE.getModName())));
        } else {
            commandSender.sendMessage(new LiteralText(Voicechat.TRANSLATIONS.playerCommandMessage.get()));
        }
        return true;
    }

    @Nullable
    public static ServerPlayerEntity parsePlayer(CommandSource commandSender, String playerArg) {
        ServerPlayerEntity player = MinecraftServer.getServer().getPlayerManager().getPlayer(playerArg);
        if (player != null) {
            return player;
        }
        try {
            UUID uuid = UUID.fromString(playerArg);
            return MinecraftServer.getServer().getPlayerManager().getPlayer(uuid);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

}
