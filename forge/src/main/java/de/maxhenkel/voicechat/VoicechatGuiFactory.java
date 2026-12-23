package de.maxhenkel.voicechat;

import de.maxhenkel.voicechat.gui.VoiceChatSettingsScreen;
import de.maxhenkel.voicechat.gui.onboarding.OnboardingManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;

import java.util.Set;

public class VoicechatGuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraftInstance) {

    }

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigGuiScreen.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class ConfigGuiScreen extends GuiScreen {
        private final GuiScreen parent;

        public ConfigGuiScreen(GuiScreen parent) {
            this.parent = parent;
        }

        @Override
        public void initGui() {
            GuiScreen target = OnboardingManager.isOnboarding()
                    ? OnboardingManager.getOnboardingScreen(parent)
                    : new VoiceChatSettingsScreen(parent);
            Minecraft.getMinecraft().displayGuiScreen(target);
        }
    }
}
