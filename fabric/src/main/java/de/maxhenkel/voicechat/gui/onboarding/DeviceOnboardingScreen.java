package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.gui.audiodevice.AudioDeviceList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import org.jetbrains.annotations.Nullable;

public abstract class DeviceOnboardingScreen extends OnboardingScreenBase {

    protected AudioDeviceList deviceList;

    public DeviceOnboardingScreen(Text title, @Nullable Screen previous) {
        super(title, previous);
        client = MinecraftClient.getInstance();
    }

    public abstract AudioDeviceList createAudioDeviceList(int width, int height, int top);

    @Override
    public void init() {
        super.init();

        deviceList = createAudioDeviceList(width, contentHeight - textRenderer.fontHeight - BUTTON_HEIGHT - PADDING * 2, guiTop + textRenderer.fontHeight + PADDING);
        setList(deviceList);

        addBackOrCancelButton(0);
        addNextButton(1);
    }

    @Override
    public abstract Screen getNextScreen();

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        super.render(mouseX, mouseY, delta);
        deviceList.render(mouseX, mouseY, delta);
        renderTitle(title);
    }
}
