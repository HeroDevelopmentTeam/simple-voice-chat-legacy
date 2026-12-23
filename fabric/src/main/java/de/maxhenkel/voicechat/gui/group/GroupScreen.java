package de.maxhenkel.voicechat.gui.group;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.gui.GroupType;
import de.maxhenkel.voicechat.gui.tooltips.DisableTooltipSupplier;
import de.maxhenkel.voicechat.gui.tooltips.HideGroupHudTooltipSupplier;
import de.maxhenkel.voicechat.gui.tooltips.MuteTooltipSupplier;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ToggleImageButton;
import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.LeaveGroupPacket;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.MicrophoneActivationType;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.Text;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;

public class GroupScreen extends IngameListScreenBase {

    protected static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_group.png");
    protected static final Identifier LEAVE = new Identifier(Voicechat.MODID, "textures/icons/leave.png");
    protected static final Identifier MICROPHONE = new Identifier(Voicechat.MODID, "textures/icons/microphone_button.png");
    protected static final Identifier SPEAKER = new Identifier(Voicechat.MODID, "textures/icons/speaker_button.png");
    protected static final Identifier GROUP_HUD = new Identifier(Voicechat.MODID, "textures/icons/group_hud_button.png");
    protected static final Text TITLE = new TranslatableText("gui.voicechat.group.title");
    protected static final Text LEAVE_GROUP = new TranslatableText("message.voicechat.leave_group");

    protected static final int HEADER_SIZE = 16;
    protected static final int FOOTER_SIZE = 32;
    protected static final int UNIT_SIZE = 18;
    protected static final int CELL_HEIGHT = 36;

    protected GroupList groupList;
    protected int units;

    protected final ClientGroup group;
    protected ToggleImageButton mute;
    protected ToggleImageButton disable;
    protected ToggleImageButton showHUD;
    protected ImageButton leave;

    public GroupScreen(ClientGroup group) {
        super(TITLE, 236, 0);
        this.group = group;
    }

    @Override
    public void init() {
        super.init();
        guiLeft = guiLeft + 2;
        guiTop = 32;
        int minUnits = MathHelper.ceil((float) (CELL_HEIGHT + 4) / (float) UNIT_SIZE);
        units = Math.max(minUnits, (height - HEADER_SIZE - FOOTER_SIZE - guiTop * 2) / UNIT_SIZE);
        ySize = HEADER_SIZE + units * UNIT_SIZE + FOOTER_SIZE;

        ClientPlayerStateManager stateManager = ClientManager.getPlayerStateManager();

        groupList = new GroupList(this, width, units * UNIT_SIZE, guiTop + HEADER_SIZE, CELL_HEIGHT);
        setList(groupList);

        int buttonY = guiTop + ySize - 20 - 7;
        int buttonSize = 20;

        mute = new ToggleImageButton(0, guiLeft + 7, buttonY, MICROPHONE, stateManager::isMuted, button -> {
            stateManager.setMuted(!stateManager.isMuted());
        }, new MuteTooltipSupplier(this, stateManager));
        addButton(mute);

        disable = new ToggleImageButton(1, guiLeft + 7 + buttonSize + 3, buttonY, SPEAKER, stateManager::isDisabled, button -> {
            stateManager.setDisabled(!stateManager.isDisabled());
        }, new DisableTooltipSupplier(this, stateManager));
        addButton(disable);

        showHUD = new ToggleImageButton(2, guiLeft + 7 + (buttonSize + 3) * 2, buttonY, GROUP_HUD, VoicechatClient.CLIENT_CONFIG.showGroupHud::get, button -> {
            VoicechatClient.CLIENT_CONFIG.showGroupHud.set(!VoicechatClient.CLIENT_CONFIG.showGroupHud.get()).save();
        }, new HideGroupHudTooltipSupplier(this));
        addButton(showHUD);

        leave = new ImageButton(3, guiLeft + xSize - buttonSize - 7, buttonY, LEAVE, button -> {
            ClientServerNetManager.sendToServer(new LeaveGroupPacket());
            client.setScreen(new JoinGroupScreen());
        }, (button, mouseX, mouseY) -> {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, java.util.Collections.singletonList(LEAVE_GROUP.asUnformattedString()), mouseX, mouseY);
        });
        addButton(leave);

        checkButtons();
    }

    @Override
    public void tick() {
        super.tick();
        checkButtons();
    }

    private void checkButtons() {
        if (mute != null) {
            mute.active = VoicechatClient.CLIENT_CONFIG.microphoneActivationType.get().equals(MicrophoneActivationType.VOICE);
        }
        if (showHUD != null) {
            showHUD.active = !VoicechatClient.CLIENT_CONFIG.hideIcons.get();
        }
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
        Text title;
        if (group.getType().equals(Group.Type.NORMAL)) {
            title = new TranslatableText("message.voicechat.group_title", new LiteralText(group.getName()));
        } else {
            title = new TranslatableText("message.voicechat.group_type_title", new LiteralText(group.getName()), GroupType.fromType(group.getType()).getTranslation());
        }

        textRenderer.draw(title.asFormattedString(), guiLeft + xSize / 2 - textRenderer.getStringWidth(title.asUnformattedString()) / 2, guiTop + 5, FONT_COLOR);
    }

}
