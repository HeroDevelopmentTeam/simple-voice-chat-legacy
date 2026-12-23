package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.group.GroupScreen;
import de.maxhenkel.voicechat.gui.group.JoinGroupScreen;
import de.maxhenkel.voicechat.gui.tooltips.DisableTooltipSupplier;
import de.maxhenkel.voicechat.gui.tooltips.HideTooltipSupplier;
import de.maxhenkel.voicechat.gui.tooltips.MuteTooltipSupplier;
import de.maxhenkel.voicechat.gui.tooltips.RecordingTooltipSupplier;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumesScreen;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.gui.widgets.ImageButton;
import de.maxhenkel.voicechat.gui.widgets.ToggleImageButton;
import de.maxhenkel.voicechat.voice.client.*;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.util.*;
import net.minecraft.text.*;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;

import org.jetbrains.annotations.Nullable;

public class VoiceChatScreen extends VoiceChatScreenBase {

    private static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_voicechat.png");
    private static final Identifier MICROPHONE = new Identifier(Voicechat.MODID, "textures/icons/microphone_button.png");
    private static final Identifier HIDE = new Identifier(Voicechat.MODID, "textures/icons/hide_button.png");
    private static final Identifier VOLUMES = new Identifier(Voicechat.MODID, "textures/icons/adjust_volumes.png");
    private static final Identifier SPEAKER = new Identifier(Voicechat.MODID, "textures/icons/speaker_button.png");
    private static final Identifier RECORD = new Identifier(Voicechat.MODID, "textures/icons/record_button.png");
    private static final Text TITLE = new TranslatableText("gui.voicechat.voice_chat.title");
    private static final Text SETTINGS = new TranslatableText("message.voicechat.settings");
    private static final Text GROUP = new TranslatableText("message.voicechat.group");
    private static final Text ADJUST_PLAYER_VOLUMES = new TranslatableText("message.voicechat.adjust_volumes");

    private ToggleImageButton mute;
    private ToggleImageButton disable;
    private HoverArea recordingHoverArea;

    private ClientPlayerStateManager stateManager;

    public VoiceChatScreen() {
        super(TITLE, 195, 76);
        stateManager = ClientManager.getPlayerStateManager();
    }

    @Override
    public void init() {
        super.init();
        @Nullable ClientVoicechat client = ClientManager.getClient();

        mute = new ToggleImageButton(0, guiLeft + 6, guiTop + ySize - 6 - 20, MICROPHONE, stateManager::isMuted, button -> {
            stateManager.setMuted(!stateManager.isMuted());
        }, new MuteTooltipSupplier(this, stateManager));
        addButton(mute);

        disable = new ToggleImageButton(1, guiLeft + 6 + 20 + 2, guiTop + ySize - 6 - 20, SPEAKER, stateManager::isDisabled, button -> {
            stateManager.setDisabled(!stateManager.isDisabled());
        }, new DisableTooltipSupplier(this, stateManager));
        addButton(disable);

        ImageButton volumes = new ImageButton(2, guiLeft + 6 + 20 + 2 + 20 + 2, guiTop + ySize - 6 - 20, VOLUMES, button -> {
            MinecraftClient.getInstance().setScreen(new AdjustVolumesScreen());
        }, (button, mouseX, mouseY) -> {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, java.util.Collections.singletonList(ADJUST_PLAYER_VOLUMES.asUnformattedString()), mouseX, mouseY);
        });
        addButton(volumes);

        if (client != null && VoicechatClient.CLIENT_CONFIG.useNatives.get()) {
            if (client.getRecorder() != null || (client.getConnection() != null && client.getConnection().getData().allowRecording())) {
                ToggleImageButton record = new ToggleImageButton(3, guiLeft + xSize - 6 - 20 - 2 - 20, guiTop + ySize - 6 - 20, RECORD, () -> ClientManager.getClient() != null && ClientManager.getClient().getRecorder() != null, button -> toggleRecording(), new RecordingTooltipSupplier(this));
                addButton(record);
            }
        }

        ToggleImageButton hide = new ToggleImageButton(4, guiLeft + xSize - 6 - 20, guiTop + ySize - 6 - 20, HIDE, VoicechatClient.CLIENT_CONFIG.hideIcons::get, button -> {
            VoicechatClient.CLIENT_CONFIG.hideIcons.set(!VoicechatClient.CLIENT_CONFIG.hideIcons.get()).save();
        }, new HideTooltipSupplier(this));
        addButton(hide);

        ButtonBase settings = new ButtonBase(5, guiLeft + 6, guiTop + 6 + 15, 75, 20, SETTINGS) {
            @Override
            public void onPress() {
                MinecraftClient.getInstance().setScreen(new VoiceChatSettingsScreen());
            }
        };
        addButton(settings);

        ButtonBase group = new ButtonBase(6, guiLeft + xSize - 6 - 75 + 1, guiTop + 6 + 15, 75, 20, GROUP) {
            @Override
            public void onPress() {
                ClientGroup g = stateManager.getGroup();
                if (g != null) {
                    MinecraftClient.getInstance().setScreen(new GroupScreen(g));
                } else {
                    MinecraftClient.getInstance().setScreen(new JoinGroupScreen());
                }
            }
        };
        addButton(group);
        group.active = client != null && client.getConnection() != null && client.getConnection().getData().groupsEnabled();
        recordingHoverArea = new HoverArea(6 + 20 + 2 + 20 + 2 + 20 + 2, ySize - 6 - 20, xSize - ((6 + 20 + 2 + 20 + 2) * 2 + 20 + 2), 20);

        checkButtons();
    }

    @Override
    public void tick() {
        super.tick();
        checkButtons();
    }

    private void checkButtons() {
        if (mute != null) {
            mute.active = MuteTooltipSupplier.canMuteMic();
        }
        if (disable != null) {
            disable.active = stateManager.canEnable();
        }
    }

    private void toggleRecording() {
        ClientVoicechat c = ClientManager.getClient();
        if (c == null) {
            return;
        }
        c.toggleRecording();
    }

    @Override
    public void keyPressed(char typedChar, int keyCode)  {
        if (keyCode == KeyEvents.KEY_VOICE_CHAT.getCode()) {
            MinecraftClient.getInstance().setScreen(null);
            return;
        }
        super.keyPressed(typedChar, keyCode);
    }

    @Override
    public void renderBackground(int mouseX, int mouseY, float delta) {
        client.getTextureManager().bindTexture(TEXTURE);
        drawTexture(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    public void renderForeground(int mouseX, int mouseY, float delta) {
        int titleWidth = textRenderer.getStringWidth(TITLE.asUnformattedString());
        textRenderer.draw(TITLE.asUnformattedString(), guiLeft + (xSize - titleWidth) / 2, guiTop + 7, FONT_COLOR);

        ClientVoicechat client = ClientManager.getClient();
        if (client != null && client.getRecorder() != null) {
            AudioRecorder recorder = client.getRecorder();
            LiteralText time = new LiteralText(recorder.getDuration());
            textRenderer.draw(time.setStyle(new Style().setFormatting(Formatting.DARK_RED)).asFormattedString(), guiLeft + recordingHoverArea.getPosX() + recordingHoverArea.getWidth() / 2 - textRenderer.getStringWidth(time.asUnformattedString()) / 2, guiTop + recordingHoverArea.getPosY() + recordingHoverArea.getHeight() / 2 - textRenderer.fontHeight / 2, 0);

            if (recordingHoverArea.isHovered(guiLeft, guiTop, mouseX, mouseY)) {
                de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, java.util.Collections.singletonList(new TranslatableText("message.voicechat.storage_size", recorder.getStorage()).asUnformattedString()), mouseX, mouseY);
            }
        }
    }

}
