package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.natives.SpeexManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Formatting;
import net.minecraft.text.TranslatableText;

import java.util.function.Consumer;

public class AgcButton extends BooleanConfigButton {

    private static final Text AUTO = new TranslatableText("message.voicechat.gain.auto");
    private static final Text MANUAL = new TranslatableText("message.voicechat.gain.manual").setStyle(new Style().setFormatting(Formatting.RED));
    private static final Text MANUAL_WARNING = new TranslatableText("message.voicechat.gain.manual.warning").setStyle(new Style().setFormatting(Formatting.RED));

    private final Consumer<Boolean> onChange;
    private final Screen parent;

    public AgcButton(int id, Screen parent, int x, int y, int width, int height, Consumer<Boolean> onChange) {
        super(id, x, y, width, height, VoicechatClient.CLIENT_CONFIG.agc, enabled -> {
            TranslatableText translatable = new TranslatableText("message.voicechat.gain", enabled ? AUTO : MANUAL);
            if (!SpeexManager.canUseAgc()) {
                translatable.setStyle(new Style().setFormatting(Formatting.RED));
            }
            return translatable;
        });
        this.parent = parent;
        this.onChange = onChange;
        if (!SpeexManager.canUseAgc()) {
            active = false;
            onChange.accept(false);
        } else {
            onChange.accept(entry.get());
        }
    }

    @Override
    public void onPress() {
        super.onPress();
        onChange.accept(entry.get());
    }

    @Override
    public void renderTooltips(int mouseX, int mouseY, float delta) {
        super.renderTooltips(mouseX, mouseY, delta);
        if (!isHovered()) {
            return;
        }
        if (!entry.get()) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(parent, MinecraftClient.getInstance().textRenderer.wrapLines(MANUAL_WARNING.asFormattedString(), 200), mouseX, mouseY);
        }
    }

}
