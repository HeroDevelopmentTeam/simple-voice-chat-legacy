package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.VoiceChatScreen;
import de.maxhenkel.voicechat.intercompatibility.ClientCompatibilityManager;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.*;
import net.minecraft.text.*;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import org.lwjgl.input.Keyboard;

import org.jetbrains.annotations.Nullable;

public class FinalOnboardingScreen extends OnboardingScreenBase {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.final").setStyle(new Style().setBold(true));
    private static final Text FINISH_SETUP = new TranslatableText("message.voicechat.onboarding.final.finish_setup");

    protected Text description;

    public FinalOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
        description = new LiteralText("");
    }

    @Override
    public void init() {
        super.init();

        Text text = new TranslatableText("message.voicechat.onboarding.final.description.success",
                new LiteralText(net.minecraft.client.option.GameOptions.getFormattedNameForKeyCode(KeyEvents.KEY_VOICE_CHAT.getCode())).setStyle(new Style().setBold(true).setUnderline(true))
        ).append("\n\n");

        if (VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.PTT)) {
            text = text.append(new TranslatableText("message.voicechat.onboarding.final.description.ptt",
                    new LiteralText(net.minecraft.client.option.GameOptions.getFormattedNameForKeyCode(KeyEvents.KEY_PTT.getCode())).setStyle(new Style().setBold(true).setUnderline(true))
            ).setStyle(new Style().setBold(true))).append("\n\n");
        } else {
            text = text.append(new TranslatableText("message.voicechat.onboarding.final.description.voice",
                    new LiteralText(net.minecraft.client.option.GameOptions.getFormattedNameForKeyCode(KeyEvents.KEY_MUTE.getCode())).setStyle(new Style().setBold(true).setUnderline(true))
            ).setStyle(new Style().setBold(true))).append("\n\n");
        }

        description = text.append(new TranslatableText("message.voicechat.onboarding.final.description.configuration"));

        addBackOrCancelButton(0);
        addPositiveButton(1, FINISH_SETUP, button -> OnboardingManager.finishOnboarding());
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(description);
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            OnboardingManager.finishOnboarding();
            return;
        }
        if (keyCode == ClientCompatibilityManager.INSTANCE.getBoundKeyOf(KeyEvents.KEY_VOICE_CHAT)) {
            OnboardingManager.finishOnboarding();
            client.setScreen(new VoiceChatScreen());
            return;
        }
        super.keyPressed(typedChar, keyCode);
    }

}
