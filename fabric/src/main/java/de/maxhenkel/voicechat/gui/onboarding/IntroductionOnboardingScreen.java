package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class IntroductionOnboardingScreen extends OnboardingScreenBase {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.introduction.title", CommonCompatibilityManager.INSTANCE.getModName()).setStyle(new Style().setBold(true));
    private static final Text DESCRIPTION = new TranslatableText("message.voicechat.onboarding.introduction.description");
    private static final Text SKIP = new TranslatableText("message.voicechat.onboarding.introduction.skip");

    public IntroductionOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
    }

    @Override
    public void init() {
        super.init();

        ButtonBase skipButton = new ButtonBase(0, guiLeft, guiTop + contentHeight - BUTTON_HEIGHT * 2 - PADDING, contentWidth, BUTTON_HEIGHT, SKIP) {
            @Override
            public void onPress() {
                client.setScreen(new SkipOnboardingScreen(IntroductionOnboardingScreen.this));
            }
        };
        addButton(skipButton);

        addBackOrCancelButton(1);
        addNextButton(2);
    }

    @Override
    public Screen getNextScreen() {
        return new SpeakerOnboardingScreen(this);
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(DESCRIPTION);
    }

}
