package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class ActivationOnboardingScreen extends OnboardingScreenBase {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.activation.title").setStyle(new Style().setBold(true));
    private static final Text DESCRIPTION = new TranslatableText("message.voicechat.onboarding.activation")
            .append("\n\n")
            .append(new TranslatableText("message.voicechat.onboarding.activation.ptt", new TranslatableText("message.voicechat.onboarding.activation.ptt.name").setStyle(new Style().setBold(true).setUnderline(true))))
            .append("\n\n")
            .append(new TranslatableText("message.voicechat.onboarding.activation.voice", new TranslatableText("message.voicechat.onboarding.activation.voice.name").setStyle(new Style().setBold(true).setUnderline(true))));

    public ActivationOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
    }

    @Override
    public void init() {
        super.init();

        ButtonBase ptt = new ButtonBase(0, guiLeft, guiTop + contentHeight - BUTTON_HEIGHT * 2 - PADDING, contentWidth / 2 - PADDING / 2, BUTTON_HEIGHT, new TranslatableText("message.voicechat.onboarding.activation.ptt.name")) {
            @Override
            public void onPress() {
                VoicechatClient.CLIENT_CONFIG.microphoneActivationType.set(MicrophoneActivationType.PTT).save();
                client.setScreen(new PttOnboardingScreen(ActivationOnboardingScreen.this));
            }
        };
        addButton(ptt);

        ButtonBase voice = new ButtonBase(1, guiLeft + contentWidth / 2 + PADDING / 2, guiTop + contentHeight - BUTTON_HEIGHT * 2 - PADDING, contentWidth / 2 - PADDING / 2, BUTTON_HEIGHT, new TranslatableText("message.voicechat.onboarding.activation.voice.name")) {
            @Override
            public void onPress() {
                VoicechatClient.CLIENT_CONFIG.microphoneActivationType.set(MicrophoneActivationType.VOICE).save();
                client.setScreen(new VoiceActivationOnboardingScreen(ActivationOnboardingScreen.this));
            }
        };
        addButton(voice);

        addBackOrCancelButton(2, true);
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(DESCRIPTION);
    }
}
