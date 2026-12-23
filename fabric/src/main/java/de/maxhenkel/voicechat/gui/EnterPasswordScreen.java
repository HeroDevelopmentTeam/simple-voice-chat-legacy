package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.JoinGroupPacket;
import de.maxhenkel.voicechat.voice.common.ClientGroup;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.lwjgl.input.Keyboard;


public class EnterPasswordScreen extends VoiceChatScreenBase {

    private static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_enter_password.png");
    private static final Text TITLE = new TranslatableText("gui.voicechat.enter_password.title");
    private static final Text JOIN_GROUP = new TranslatableText("message.voicechat.join_group");
    private static final Text ENTER_GROUP_PASSWORD = new TranslatableText("message.voicechat.enter_group_password");
    private static final Text PASSWORD = new TranslatableText("message.voicechat.password");

    private TextFieldWidget password;
    private ButtonBase joinGroup;
    private ClientGroup group;

    public EnterPasswordScreen(ClientGroup group) {
        super(TITLE, 195, 74);
        this.group = group;
    }

    @Override
    public void init() {
        super.init();
        hoverAreas.clear();
        hoverAreas.clear();
        buttons.clear();

        Keyboard.enableRepeatEvents(true);

        password = new TextFieldWidget(0, textRenderer, guiLeft + 7, guiTop + 7 + (textRenderer.fontHeight + 5) * 2 - 5 + 1, xSize - 7 * 2, 12);
        password.setMaxLength(32);
        password.setTextPredicate(s -> s.isEmpty() || Voicechat.GROUP_REGEX.matcher(s).matches());

        joinGroup = new ButtonBase(1, guiLeft + 7, guiTop + ySize - 20 - 7, xSize - 7 * 2, 20, JOIN_GROUP) {
            @Override
            public void onPress() {
                joinGroup();
            }
        };
        addButton(joinGroup);
    }

    private void joinGroup() {
        if (!password.getText().isEmpty()) {
            ClientServerNetManager.sendToServer(new JoinGroupPacket(group.getId(), password.getText()));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (password == null) {
            return;
        }
        password.tick();
        joinGroup.active = !password.getText().isEmpty();
    }

    @Override
    public void removed() {
        super.removed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void renderBackground(int mouseX, int mouseY, float delta) {
        client.getTextureManager().bindTexture(TEXTURE);
        drawTexture(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    public void renderForeground(int mouseX, int mouseY, float delta) {
        if (password != null) {
            password.render();
        }
        textRenderer.draw(ENTER_GROUP_PASSWORD.asUnformattedString(), guiLeft + xSize / 2 - textRenderer.getStringWidth(ENTER_GROUP_PASSWORD.asUnformattedString()) / 2, guiTop + 7, FONT_COLOR);
        textRenderer.draw(PASSWORD.asUnformattedString(), guiLeft + 8, guiTop + 7 + textRenderer.fontHeight + 5, FONT_COLOR);
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        super.keyPressed(typedChar, keyCode);
        if (password == null) {
            return;
        }
        if (password.keyPressed(typedChar, keyCode)) {
            return;
        }

        if (keyCode == Keyboard.KEY_RETURN) {
            joinGroup();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (password == null) {
            return;
        }
        password.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void init(MinecraftClient minecraft, int width, int height) {
        String passwordText = password.getText();
        super.init(minecraft, width, height);
        password.setText(passwordText);
    }
}
