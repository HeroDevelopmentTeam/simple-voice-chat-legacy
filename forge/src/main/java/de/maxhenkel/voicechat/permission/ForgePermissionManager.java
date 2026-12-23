package de.maxhenkel.voicechat.permission;

public class ForgePermissionManager extends PermissionManager {

    @Override
    public Permission createPermissionInternal(String modId, String node, PermissionType type) {
        return new ForgePermission(modId + "." + node, type);
    }

    public void registerPermissions() {
        // No Forge PermissionAPI in 1.8.9
    }

}
