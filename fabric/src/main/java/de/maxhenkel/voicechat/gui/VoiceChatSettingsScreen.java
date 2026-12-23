package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.audiodevice.SelectMicrophoneScreen;
import de.maxhenkel.voicechat.gui.audiodevice.SelectSpeakerScreen;
import de.maxhenkel.voicechat.gui.widgets.*;
import de.maxhenkel.voicechat.natives.SpeexManager;
import de.maxhenkel.voicechat.voice.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import de.maxhenkel.voicechat.voice.client.speaker.AudioType;
import net.minecraft.text.TranslatableText;

import org.jetbrains.annotations.Nullable;

public class VoiceChatSettingsScreen extends VoiceChatScreenBase {

    private static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_voicechat_settings.png");
    private static final Text TITLE = new TranslatableText("gui.voicechat.voice_chat_settings.title");

    private static final Text ASSIGN_TOOLTIP = new TranslatableText("message.voicechat.press_to_reassign_key");
    private static final Text PUSH_TO_TALK = new TranslatableText("message.voicechat.activation_type.ptt");
    private static final Text SELECT_MICROPHONE = new TranslatableText("message.voicechat.select_microphone");
    private static final Text SELECT_SPEAKER = new TranslatableText("message.voicechat.select_speaker");
    private static final Text BACK = new TranslatableText("message.voicechat.back");

    @Nullable
    private final Screen parent;
    private VoiceActivationSlider voiceActivationSlider;
    private MicTestButton micTestButton;
    private KeybindButton keybindButton;

    public VoiceChatSettingsScreen(@Nullable Screen parent) {
        super(TITLE, 248, 219);
        this.parent = parent;
    }

    public VoiceChatSettingsScreen() {
        this(null);
    }

    @Override
    public void init() {
        super.init();

        int y = guiTop + 20;

        addButton(new VoiceSoundSlider(0, guiLeft + 10, y, xSize - 20, 20));
        y += 21;
        boolean agc = SpeexManager.canUseAgc();
        MicAmplificationSlider micAmp = new MicAmplificationSlider(1, this, guiLeft + 10 + (agc ? 80 + 1 : 0), y, xSize - 20 - (agc ? 80 : 0) - 1, 20);
        if (agc) {
            addButton(new AgcButton(2, this, guiLeft + 10, y, 80, 20, active -> micAmp.setActive(!active)));
        }
        addButton(micAmp);
        y += 21;
        addButton(new DenoiserButton(3, guiLeft + 10, y, xSize - 20, 20));
        y += 21;

        voiceActivationSlider = new VoiceActivationSlider(5, guiLeft + 10, y + 21 * 2, xSize - 20, 20);
        VadButton vadButton = new VadButton(6, guiLeft + 10, y + 21, xSize - 20, 20);
        micTestButton = new MicTestButton(4, guiLeft + 10, y, false, voiceActivationSlider);
        keybindButton = new KeybindButton(7, KeyEvents.KEY_PTT, guiLeft + 10, y + 21, xSize - 20, 20, PUSH_TO_TALK);
        addButton(new MicActivationButton(8, guiLeft + 10 + 20 + 1, y, xSize - 20 - 20 - 1, 20, type -> {
            vadButton.visible = MicrophoneActivationType.VOICE.equals(type);
            keybindButton.visible = MicrophoneActivationType.PTT.equals(type);
            keybindButton.resetListening();
        }));
        addButton(micTestButton);
        addButton(vadButton);
        addButton(voiceActivationSlider);
        addButton(keybindButton);
        y += 21 * 3;

        addButton(new EnumButton<AudioType>(9, guiLeft + 10, y, xSize - 20, 20, VoicechatClient.CLIENT_CONFIG.audioType) {

            @Override
            protected Text getText(AudioType type) {
                return new TranslatableText("message.voicechat.audio_type", type.getText());
            }

            @Override
            protected void onUpdate(AudioType type) {
                ClientVoicechat client = ClientManager.getClient();
                if (client != null) {
                    micTestButton.stop();
                    client.reloadAudio();
                }
            }
        });
        y += 21;
        addButton(new ButtonBase(10, guiLeft + 10, y, (xSize - 20) / 2 - 1, 20, SELECT_MICROPHONE) {
            @Override
            public void onPress() {
                client.setScreen(new SelectMicrophoneScreen(VoiceChatSettingsScreen.this));
            }
        });
        addButton(new ButtonBase(11, guiLeft + xSize / 2 + 2, y, (xSize - 20) / 2 - 1, 20, SELECT_SPEAKER) {
            @Override
            public void onPress() {
                client.setScreen(new SelectSpeakerScreen(VoiceChatSettingsScreen.this));
            }
        });
        y += 21;
        if (!isIngame() && parent != null) {
            addButton(new ButtonBase(12, guiLeft + 10, y, xSize - 20, 20, BACK) {
                @Override
                public void onPress() {
                    client.setScreen(parent);
                }
            });
        }
    }

    @Override
    public void renderBackground(int mouseX, int mouseY, float delta) {
        client.getTextureManager().bindTexture(TEXTURE);
        if (isIngame()) {
            drawTexture(guiLeft, guiTop, 0, 0, xSize, ySize);
        }
    }

    @Override
    public void renderForeground(int mouseX, int mouseY, float delta) {
        int titleWidth = textRenderer.getStringWidth(TITLE.asUnformattedString());
        textRenderer.draw(TITLE.asFormattedString(), guiLeft + (xSize - titleWidth) / 2, guiTop + 7, getFontColor());

        if (voiceActivationSlider == null) {
            return;
        }

        Text sliderTooltip = voiceActivationSlider.getHoverText();
        if (voiceActivationSlider.isHovered() && sliderTooltip != null) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, java.util.Collections.singletonList(sliderTooltip.asFormattedString()), mouseX, mouseY);
        } else if (micTestButton.isHovered()) {
            micTestButton.onTooltip(micTestButton, mouseX, mouseY);
        } else if (keybindButton.isHovered()) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, java.util.Collections.singletonList(ASSIGN_TOOLTIP.asFormattedString()), mouseX, mouseY);
        }
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        if (keybindButton.keyPressed(keyCode)) {
            return;
        }
        super.keyPressed(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        if (keybindButton.isMouseOver(client, mouseX, mouseY)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
}
