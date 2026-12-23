package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Formatting;
import org.lwjgl.input.Keyboard;

import org.jetbrains.annotations.Nullable;

public class KeybindButton extends ButtonBase {

    private static final MinecraftClient client = MinecraftClient.getInstance();

    protected KeyBinding keyMapping;
    @Nullable
    protected Text description;
    protected boolean listening;

    public KeybindButton(int id, KeyBinding mapping, int x, int y, int width, int height, @Nullable Text description) {
        super(id, x, y, width, height, "");
        this.keyMapping = mapping;
        this.description = description;
        updateText();
    }

    public KeybindButton(int id, KeyBinding mapping, int x, int y, int width, int height) {
        this(id, mapping, x, y, width, height, null);
    }

    protected void updateText() {
        Text text;
        if (listening) {
            text = new LiteralText("> ").append(getText(keyMapping).setStyle(new Style().setFormatting(Formatting.BOLD).setFormatting(Formatting.UNDERLINE))).append(" <").setStyle(new Style().setFormatting(Formatting.YELLOW));
        } else {
            text = getText(keyMapping);
        }

        if (description != null) {
            text = new LiteralText("").append(description).append(": ").append(text);
        }

        message = text.asFormattedString();
    }

    private static Text getText(KeyBinding keyMapping) {
        return new LiteralText(net.minecraft.client.option.GameOptions.getFormattedNameForKeyCode(keyMapping.getCode()));
    }

    public boolean isHovered() {
        return hovered;
    }

    @Override
    public void onPress() {
        listening = true;
        updateText();
    }

    public boolean mousePressed(int button) {
        if (listening) {
            if (button == 0) {
                // Don't allow left click when accidentally clicking the button twice
                listening = false;
                updateText();
                return isHovered();
            }
            setKeyBind(button - 100);
            listening = false;
            updateText();
            return true;
        }
        return false;
    }

    public boolean keyPressed(int key) {
        if (listening) {
            if (key == Keyboard.KEY_ESCAPE) {
                setKeyBind(Keyboard.KEY_NONE);
            } else {
                setKeyBind(key);
            }
            listening = false;
            updateText();
            return true;
        }
        return false;
    }

    protected void setKeyBind(int key) {
        MinecraftClient.getInstance().options.setKeyBindingCode(keyMapping, key);
        KeyBinding.updateKeysByCode();
    }

    public boolean isListening() {
        return listening;
    }

    public void resetListening() {
        listening = false;
        updateText();
    }
}
