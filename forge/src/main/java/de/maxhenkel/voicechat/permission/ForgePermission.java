package de.maxhenkel.voicechat.permission;

import net.minecraft.entity.player.EntityPlayerMP;

public class ForgePermission implements Permission {

    private final String node;
    private final PermissionType type;

    public ForgePermission(String node, PermissionType type) {
        this.node = node;
        this.type = type;
    }

    @Override
    public boolean hasPermission(EntityPlayerMP player) {
        switch (type) {
            case EVERYONE:
                return true;
            case NOONE:
                return false;
            case OPS:
            default:
                return player.canCommandSenderUseCommand(2, "");
        }
    }

    @Override
    public PermissionType getPermissionType() {
        return type;
    }

    public String getNode() {
        return node;
    }
}
