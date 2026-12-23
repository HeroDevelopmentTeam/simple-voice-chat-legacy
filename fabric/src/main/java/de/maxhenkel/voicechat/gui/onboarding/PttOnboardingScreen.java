package de.maxhenkel.voicechat.gui.onboarding;

import de.maxhenkel.voicechat.gui.widgets.KeybindButton;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class PttOnboardingScreen extends OnboardingScreenBase {

    private static final Text TITLE = new TranslatableText("message.voicechat.onboarding.ptt.title").setStyle(new Style().setBold(true));
    private static final Text DESCRIPTION = new TranslatableText("message.voicechat.onboarding.ptt.description");
    private static final Text BUTTON_DESCRIPTION = new TranslatableText("message.voicechat.onboarding.ptt.button_description");

    protected KeybindButton keybindButton;

    protected int keybindButtonPos;

    public PttOnboardingScreen(@Nullable Screen previous) {
        super(TITLE, previous);
    }

    @Override
    public void init() {
        super.init();

        keybindButtonPos = guiTop + contentHeight - BUTTON_HEIGHT * 3 - PADDING * 2 - 40;
        keybindButton = new KeybindButton(0, KeyEvents.KEY_PTT, guiLeft + 40, keybindButtonPos, contentWidth - 40 * 2, BUTTON_HEIGHT);
        addButton(keybindButton);

        addBackOrCancelButton(1);
        addNextButton(2);
    }

    @Override
    public Screen getNextScreen() {
        return new FinalOnboardingScreen(this);
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        renderTitle(TITLE);
        renderMultilineText(DESCRIPTION);
        textRenderer.drawWithShadow(BUTTON_DESCRIPTION.asFormattedString(), width / 2 - textRenderer.getStringWidth(BUTTON_DESCRIPTION.asUnformattedString()) / 2, keybindButtonPos - textRenderer.fontHeight - PADDING, TEXT_COLOR);
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        if (keybindButton.keyPressed(keyCode)) {
            return;
        }
        super.keyPressed(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        if (keybindButton.isMouseOver(client, mouseX, mouseY)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

}
