package de.maxhenkel.voicechat.gui.group;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.GameProfileUtils;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeSlider;
import de.maxhenkel.voicechat.gui.volume.PlayerVolumeEntry;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.Identifier;

public class GroupEntry extends ListScreenEntryBase {

    protected static final Identifier TALK_OUTLINE = new Identifier(Voicechat.MODID, "textures/icons/talk_outline.png");
    protected static final Identifier SPEAKER_OFF = new Identifier(Voicechat.MODID, "textures/icons/speaker_small_off.png");

    protected static final int PADDING = 4;
    protected static final int BG_FILL = VoiceChatScreenBase.color(255, 74, 74, 74);
    protected static final int PLAYER_NAME_COLOR = VoiceChatScreenBase.color(255, 255, 255, 255);

    protected final IngameListScreenBase parent;
    protected final MinecraftClient minecraft;
    protected PlayerState state;
    protected final AdjustVolumeSlider volumeSlider;

    public GroupEntry(IngameListScreenBase parent, PlayerState state) {
        this.parent = parent;
        this.minecraft = MinecraftClient.getInstance();
        this.state = state;
        this.volumeSlider = new AdjustVolumeSlider(0, 0, 0, 100, 20, new PlayerVolumeEntry.AdjustPlayerVolumeEntry(state.getUuid(), state.getName()));
        this.children.add(volumeSlider);
    }

    @Override
    public void render(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        // super.render(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected);
        DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL);

        GlStateManager.pushMatrix();
        int outlineSize = slotHeight - PADDING * 2;

        GlStateManager.translate(x + PADDING, y + PADDING, 0D);
        float scale = outlineSize / 10F;
        GlStateManager.scale(scale, scale, scale);

        GlStateManager.color(1F, 1F, 1F, 1F);

        if (!state.isDisabled()) {
            ClientVoicechat client = ClientManager.getClient();
            if (client != null && client.getTalkCache().isTalking(state.getUuid())) {
                minecraft.getTextureManager().bindTexture(TALK_OUTLINE);
                Screen.drawTexture(0, 0, 0, 0, 10, 10, 16, 16);
            }
        }

        minecraft.getTextureManager().bindTexture(GameProfileUtils.getSkin(state.getUuid()));

        DrawableHelper.drawTexture(1, 1, 8F, 8F, 8, 8, 8, 8, 64F, 64F);
        GlStateManager.enableBlend();
        DrawableHelper.drawTexture(1, 1, 40F, 8F, 8, 8, 8, 8, 64F, 64F);
        GlStateManager.disableBlend();

        if (state.isDisabled()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(1D, 1D, 0D);
            GlStateManager.scale(0.5F, 0.5F, 1F);
            minecraft.getTextureManager().bindTexture(SPEAKER_OFF);
            Screen.drawTexture(0, 0, 0, 0, 16, 16, 16, 16);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();

        MinecraftClient.getInstance().textRenderer.draw(state.getName(), x + PADDING + outlineSize + PADDING, y + slotHeight / 2 - MinecraftClient.getInstance().textRenderer.fontHeight / 2, PLAYER_NAME_COLOR);

        if (isSelected && !ClientManager.getPlayerStateManager().getOwnID().equals(state.getUuid())) {
            volumeSlider.setWidth(Math.min(listWidth - (PADDING + outlineSize + PADDING + MinecraftClient.getInstance().textRenderer.getStringWidth(state.getName()) + PADDING + PADDING), 100));
            volumeSlider.x = x + (listWidth - volumeSlider.getWidth() - PADDING);
            volumeSlider.y = y + (slotHeight - volumeSlider.getHeight()) / 2;
            volumeSlider.render(minecraft, mouseX, mouseY);
        }
    }

    public PlayerState getState() {
        return state;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }
}
