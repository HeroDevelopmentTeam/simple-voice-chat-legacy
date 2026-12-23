package de.maxhenkel.voicechat;

import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import de.maxhenkel.voicechat.intercompatibility.FabricCommonCompatibilityManager;
import net.fabricmc.api.ModInitializer;

public class FabricVoicechatMod extends Voicechat implements ModInitializer {

    public static FabricVoicechatMod INSTANCE;

    @Override
    public void onInitialize() {
        INSTANCE = this;
        initialize();
    }

    @Override
    public Loader getLoader() {
        return Loader.FABRIC;
    }

    public FabricCommonCompatibilityManager getCompatibilityManager() {
        return (FabricCommonCompatibilityManager) CommonCompatibilityManager.INSTANCE;
    }

}
