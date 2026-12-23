package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.configbuilder.entry.ConfigEntry;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;

import java.util.function.Function;

public class BooleanConfigButton extends ButtonBase {

    protected ConfigEntry<Boolean> entry;
    protected Function<Boolean, Text> component;

    public BooleanConfigButton(int id, int x, int y, int width, int height, ConfigEntry<Boolean> entry, Function<Boolean, Text> component) {
        super(id, x, y, width, height, new LiteralText(""));
        this.entry = entry;
        this.component = component;
        updateText();
    }

    private void updateText() {
        message = component.apply(entry.get()).asFormattedString();
    }

    @Override
    public void onPress() {
        entry.set(!entry.get()).save();
        updateText();
    }

}
