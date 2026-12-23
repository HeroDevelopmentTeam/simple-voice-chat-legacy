package de.maxhenkel.voicechat.permission;

import net.minecraft.entity.player.ServerPlayerEntity;

public class FabricPermission implements Permission {

    private final PermissionType type;

    public FabricPermission(PermissionType type) {
        this.type = type;
    }

    @Override
    public boolean hasPermission(ServerPlayerEntity player) {
        switch (type) {
            case EVERYONE:
                return true;
            case NOONE:
                return false;
            case OPS:
            default:
                return player.canUseCommand(2, "");
        }
    }

    @Override
    public PermissionType getPermissionType() {
        return type;
    }

}
