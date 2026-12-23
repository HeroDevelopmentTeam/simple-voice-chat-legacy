package de.maxhenkel.voicechat.gui.group;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.CreateGroupScreen;
import de.maxhenkel.voicechat.gui.EnterPasswordScreen;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.JoinGroupPacket;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;


public class JoinGroupScreen extends IngameListScreenBase {

    protected static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_join_group.png");
    protected static final Text TITLE = new TranslatableText("gui.voicechat.join_create_group.title");
    protected static final Text CREATE_GROUP = new TranslatableText("message.voicechat.create_group_button");
    protected static final Text JOIN_CREATE_GROUP = new TranslatableText("message.voicechat.join_create_group");
    protected static final Text NO_GROUPS = new TranslatableText("message.voicechat.no_groups").setStyle(new Style().setFormatting(Formatting.GRAY));

    protected static final int HEADER_SIZE = 16;
    protected static final int FOOTER_SIZE = 32;
    protected static final int UNIT_SIZE = 18;
    protected static final int CELL_HEIGHT = 36;

    protected JoinGroupList groupList;
    protected ButtonBase createGroup;
    protected int units;

    public JoinGroupScreen() {
        super(TITLE, 236, 0);
    }

    @Override
    public void init() {
        super.init();
        guiLeft = guiLeft + 2;
        guiTop = 32;
        int minUnits = MathHelper.ceil((float) (CELL_HEIGHT + 4) / (float) UNIT_SIZE);
        units = Math.max(minUnits, (height - HEADER_SIZE - FOOTER_SIZE - guiTop * 2) / UNIT_SIZE);
        ySize = HEADER_SIZE + units * UNIT_SIZE + FOOTER_SIZE;

        groupList = new JoinGroupList(this, width, units * UNIT_SIZE, guiTop + HEADER_SIZE, CELL_HEIGHT);
        setList(groupList);

        createGroup = new ButtonBase(0, guiLeft + 7, guiTop + ySize - 20 - 7, xSize - 14, 20, CREATE_GROUP) {
            @Override
            public void onPress() {
                client.setScreen(new CreateGroupScreen());
            }
        };
        addButton(createGroup);
    }

    @Override
    public void renderBackground(int mouseX, int mouseY, float delta) {
        client.getTextureManager().bindTexture(TEXTURE);
        drawTexture(guiLeft, guiTop, 0, 0, xSize, HEADER_SIZE);
        for (int i = 0; i < units; i++) {
            drawTexture(guiLeft, guiTop + HEADER_SIZE + UNIT_SIZE * i, 0, HEADER_SIZE, xSize, UNIT_SIZE);
        }
        drawTexture(guiLeft, guiTop + HEADER_SIZE + UNIT_SIZE * units, 0, HEADER_SIZE + UNIT_SIZE, xSize, FOOTER_SIZE);
        drawTexture(guiLeft + 10, guiTop + HEADER_SIZE + 6 - 2, xSize, 0, 12, 12);
    }

    @Override
    public void renderForeground(int mouseX, int mouseY, float delta) {
        textRenderer.draw(JOIN_CREATE_GROUP.asFormattedString(), guiLeft + xSize / 2 - textRenderer.getStringWidth(JOIN_CREATE_GROUP.asUnformattedString()) / 2, guiTop + 5, FONT_COLOR);

        if (groupList != null && !groupList.isEmpty()) {
            groupList.render(mouseX, mouseY, delta);
        } else {
            drawCenteredString(textRenderer, NO_GROUPS.asUnformattedString(), width / 2, guiTop + HEADER_SIZE + (units * UNIT_SIZE) / 2 - textRenderer.fontHeight / 2, -1);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button)  {
        super.mouseClicked(mouseX, mouseY, button);
        if (groupList == null) {
            return;
        }
        for (JoinGroupEntry entry : groupList.children()) {
            if (entry.isSelected()) {
                ClientGroup group = entry.getGroup().getGroup();
                client.getSoundManager().play(PositionedSoundInstance.master(new Identifier("gui.button.press"), 1.0F));
                if (group.hasPassword()) {
                    client.setScreen(new EnterPasswordScreen(group));
                } else {
                    ClientServerNetManager.sendToServer(new JoinGroupPacket(group.getId(), null));
                }
                return;
            }
        }
    }

}
