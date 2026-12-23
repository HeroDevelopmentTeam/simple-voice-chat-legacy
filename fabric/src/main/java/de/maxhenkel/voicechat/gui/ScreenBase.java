package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;


public abstract class ScreenBase extends Screen {

    protected Text title;

    protected ScreenBase(Text title) {
        this.title = title;
    }

    @Override
    public void init() {
        buttons.clear();
        super.init();
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        renderBackground();
        renderBackground(mouseX, mouseY, delta);
        super.render(mouseX, mouseY, delta);
        renderForeground(mouseX, mouseY, delta);
        for (ButtonWidget button : buttons) {
            if (button instanceof ButtonBase) {
                ((ButtonBase) button).renderTooltips(mouseX, mouseY, delta);
            }
        }
    }

    public void renderBackground(int mouseX, int mouseY, float delta) {

    }

    public void renderForeground(int mouseX, int mouseY, float delta) {

    }

    public <T extends ButtonWidget> T addButton(T buttonIn) {
        this.buttons.add(buttonIn);
        return buttonIn;
    }

    @Override
    protected void buttonClicked(ButtonWidget button)  {
        super.buttonClicked(button);

        if (!(button instanceof ButtonBase)) {
            return;
        }

        ButtonBase b = (ButtonBase) button;
        b.onPress();
    }

    protected boolean isIngame() {
        return client.world != null;
    }

    public static int color(int alpha, int red, int green, int blue) {
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

}
