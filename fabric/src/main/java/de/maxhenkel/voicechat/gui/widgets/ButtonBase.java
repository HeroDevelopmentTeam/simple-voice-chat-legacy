package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public abstract class ButtonBase extends ButtonWidget {

    public ButtonBase(int id, int x, int y, int width, int height, Text text) {
        super(id, x, y, width, height, text.asUnformattedString());
    }

    public ButtonBase(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    public abstract void onPress();

    public void renderTooltips(int mouseX, int mouseY, float delta) {

    }


    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
