package de.maxhenkel.voicechat.gui.onboarding;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class SkipOnboardingScreen extends OnboardingScreenBase {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.skip.title").setStyle(new Style().setBold(true));
    private static final Text DESCRIPTION = new TranslatableText("message.voicechat.onboarding.skip.description");
    private static final Text CONFIRM = new TranslatableText("message.voicechat.onboarding.confirm");

    public SkipOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
    }

    @Override
    public void init() {
        super.init();

        addBackOrCancelButton(0);
        addPositiveButton(1, CONFIRM, button -> OnboardingManager.finishOnboarding());
    }

    @Override
    public Screen getNextScreen() {
        return previous;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(DESCRIPTION);
    }

}
