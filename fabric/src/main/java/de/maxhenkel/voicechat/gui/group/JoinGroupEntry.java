package de.maxhenkel.voicechat.gui.group;


import net.minecraft.client.gui.DrawableHelper;
import com.google.common.collect.Lists;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.GameProfileUtils;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.GroupType;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.*;
import net.minecraft.text.*;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;

import java.util.ArrayList;
import java.util.List;

public class JoinGroupEntry extends ListScreenEntryBase {

    protected static final Identifier LOCK = new Identifier(Voicechat.MODID, "textures/icons/lock.png");
    protected static final Text GROUP_MEMBERS = new TranslatableText("message.voicechat.group_members").setStyle(new Style().setFormatting(Formatting.GRAY));
    protected static final Text NO_GROUP_MEMBERS = new TranslatableText("message.voicechat.no_group_members").setStyle(new Style().setFormatting(Formatting.GRAY));

    protected static final int SKIN_SIZE = 12;
    protected static final int PADDING = 4;
    protected static final int BG_FILL = VoiceChatScreenBase.color(255, 74, 74, 74);
    protected static final int BG_FILL_SELECTED = VoiceChatScreenBase.color(255, 90, 90, 90);
    protected static final int PLAYER_NAME_COLOR = VoiceChatScreenBase.color(255, 255, 255, 255);

    protected final IngameListScreenBase parent;
    protected final MinecraftClient minecraft;
    protected final Group group;

    public JoinGroupEntry(IngameListScreenBase parent, Group group) {
        this.parent = parent;
        this.minecraft = MinecraftClient.getInstance();
        this.group = group;
    }

    @Override
    public void render(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        // super.render(slotIndex, x, y, listWidth, slotHeight, mouseX, mouseY, isSelected);
        if (isSelected) {
            DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL_SELECTED);
        } else {
            DrawableHelper.fill(x, y, x + listWidth, y + slotHeight, BG_FILL);
        }

        boolean hasPassword = group.group.hasPassword();

        if (hasPassword) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + PADDING, y + slotHeight / 2F - 8F, 0F);
            GlStateManager.scale(16F / 12F, 16F / 12F, 1F);
            GlStateManager.color(1F, 1F, 1F, 1F);
            minecraft.getTextureManager().bindTexture(LOCK);
            Screen.drawTexture(0, 0, 0, 0, 12, 12, 16, 16);
            GlStateManager.popMatrix();
        }

        MinecraftClient.getInstance().textRenderer.draw(group.group.getName(), x + PADDING + (hasPassword ? 16 + PADDING : 0), y + slotHeight / 2 - MinecraftClient.getInstance().textRenderer.fontHeight / 2, PLAYER_NAME_COLOR);

        int textWidth = MinecraftClient.getInstance().textRenderer.getStringWidth(group.group.getName()) + (hasPassword ? 16 + PADDING : 0);

        int headsPerRow = (listWidth - (PADDING + textWidth + PADDING + PADDING)) / (SKIN_SIZE + 1);
        int rows = 2;

        for (int i = 0; i < group.members.size(); i++) {
            PlayerState state = group.members.get(i);

            int headXIndex = i / rows;
            int headYIndex = i % rows;

            if (i >= headsPerRow * rows) {
                break;
            }

            int headPosX = x + listWidth - SKIN_SIZE - PADDING - headXIndex * (SKIN_SIZE + 1);
            int headPosY = y + slotHeight / 2 - ((SKIN_SIZE * 2 + 2) / 2) + ((SKIN_SIZE * 2 + 2) / 2) * headYIndex;

            GlStateManager.pushMatrix();
            GlStateManager.color(1F, 1F, 1F, 1F);
            minecraft.getTextureManager().bindTexture(GameProfileUtils.getSkin(state.getUuid()));
            GlStateManager.translate(headPosX, headPosY, 0);
            float scale = (float) SKIN_SIZE / 8F;
            GlStateManager.scale(scale, scale, scale);
            Screen.drawTexture(0, 0, 8, 8, 8, 8, 64, 64);
            GlStateManager.enableBlend();
            Screen.drawTexture(0, 0, 40, 8, 8, 8, 64, 64);
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }

        if (!isSelected) {
            return;
        }
        List<String> tooltip = Lists.newArrayList();

        if (group.getGroup().getType().equals(de.maxhenkel.voicechat.api.Group.Type.NORMAL)) {
            tooltip.add(new TranslatableText("message.voicechat.group_title", new LiteralText(group.getGroup().getName())).asFormattedString());
        } else {
            tooltip.add(new TranslatableText("message.voicechat.group_type_title", new LiteralText(group.getGroup().getName()), GroupType.fromType(group.getGroup().getType()).getTranslation()).asFormattedString());
        }
        if (group.getMembers().isEmpty()) {
            tooltip.add(NO_GROUP_MEMBERS.asFormattedString());
        } else {
            tooltip.add(GROUP_MEMBERS.asFormattedString());
            int maxMembers = 10;
            for (int i = 0; i < group.getMembers().size(); i++) {
                if (i >= maxMembers) {
                    tooltip.add(new TranslatableText("message.voicechat.more_members", group.getMembers().size() - maxMembers).setStyle(new Style().setFormatting(Formatting.GRAY)).asFormattedString());
                    break;
                }
                PlayerState state = group.getMembers().get(i);
                tooltip.add(new LiteralText("  " + state.getName()).setStyle(new Style().setFormatting(Formatting.GRAY)).asFormattedString());
            }
        }

        parent.postRender(() -> {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(parent, tooltip, mouseX, mouseY);
        });
    }

    public Group getGroup() {
        return group;
    }

    public static class Group {
        private final ClientGroup group;
        private final List<PlayerState> members;

        public Group(ClientGroup group) {
            this.group = group;
            this.members = new ArrayList<>();
        }

        public ClientGroup getGroup() {
            return group;
        }

        public List<PlayerState> getMembers() {
            return members;
        }
    }

}
