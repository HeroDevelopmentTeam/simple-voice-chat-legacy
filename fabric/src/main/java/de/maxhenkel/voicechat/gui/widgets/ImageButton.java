package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.text.LiteralText;

import org.jetbrains.annotations.Nullable;

public class ImageButton extends ButtonBase {

    protected MinecraftClient mc;
    protected Identifier texture;
    @Nullable
    protected PressAction onPress;
    protected TooltipSupplier tooltipSupplier;

    public ImageButton(int id, int x, int y, Identifier texture, @Nullable PressAction onPress, TooltipSupplier tooltipSupplier) {
        super(id, x, y, 20, 20, new LiteralText(""));
        mc = MinecraftClient.getInstance();
        this.texture = texture;
        this.onPress = onPress;
        this.tooltipSupplier = tooltipSupplier;
    }

    @Override
    public void onPress() {
        if (onPress != null) {
            onPress.onPress(this);
        }
    }

    protected void renderImage(int mouseX, int mouseY, float delta) {
        MinecraftClient.getInstance().getTextureManager().bindTexture(texture);
        drawTexture(x + 2, y + 2, 0, 0, 16, 16, 16, 16);
    }

    @Override
    public void render(MinecraftClient minecraft, int mouseX, int mouseY) {
        super.render(minecraft, mouseX, mouseY);
        renderImage(mouseX, mouseY, 0F);
    }

    @Override
    public void renderTooltips(int mouseX, int mouseY, float delta) {
        if (hovered) {
            tooltipSupplier.onTooltip(this, mouseX, mouseY);
        }
    }

    public interface TooltipSupplier {
        void onTooltip(ImageButton button, int mouseX, int mouseY);
    }

    public interface PressAction {
        void onPress(ImageButton button);
    }

}
