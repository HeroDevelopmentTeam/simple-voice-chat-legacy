package de.maxhenkel.voicechat.gui;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.widgets.ButtonBase;
import de.maxhenkel.voicechat.net.ClientServerNetManager;
import de.maxhenkel.voicechat.net.CreateGroupPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.lwjgl.input.Keyboard;


public class CreateGroupScreen extends VoiceChatScreenBase {

    private static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_create_group.png");
    private static final Text TITLE = new TranslatableText("gui.voicechat.create_group.title");
    private static final Text CREATE = new TranslatableText("message.voicechat.create");
    private static final Text CREATE_GROUP = new TranslatableText("message.voicechat.create_group");
    private static final Text GROUP_NAME = new TranslatableText("message.voicechat.group_name");
    private static final Text OPTIONAL_PASSWORD = new TranslatableText("message.voicechat.optional_password");
    private static final Text GROUP_TYPE = new TranslatableText("message.voicechat.group_type");

    private TextFieldWidget groupName;
    private TextFieldWidget password;
    private GroupType groupType;
    private ButtonBase groupTypeButton;
    private ButtonBase createGroup;

    public CreateGroupScreen() {
        super(TITLE, 195, 124);
        groupType = GroupType.NORMAL;
    }

    @Override
    public void init() {
        super.init();
        hoverAreas.clear();
        hoverAreas.clear();
        buttons.clear();

        Keyboard.enableRepeatEvents(true);

        groupName = new TextFieldWidget(0, textRenderer, guiLeft + 7, guiTop + 31, xSize - 7 * 2, 12);
        groupName.setMaxLength(Voicechat.MAX_GROUP_NAME_LENGTH);
        groupName.setTextPredicate(s -> s.isEmpty() || Voicechat.GROUP_REGEX.matcher(s).matches());

        password = new TextFieldWidget(1, textRenderer, guiLeft + 7, guiTop + 57, xSize - 7 * 2, 12);
        password.setMaxLength(Voicechat.MAX_GROUP_NAME_LENGTH);
        password.setTextPredicate(s -> s.isEmpty() || Voicechat.GROUP_REGEX.matcher(s).matches());

        groupTypeButton = new ButtonBase(2, guiLeft + 6, guiTop + 74, xSize - 12, 20, GROUP_TYPE.asUnformattedString() + ": " + groupType.getTranslation().asUnformattedString()) {
            @Override
            public void onPress() {
                groupType = GroupType.values()[(groupType.ordinal() + 1) % GroupType.values().length];
                message = GROUP_TYPE.asUnformattedString() + ": " + groupType.getTranslation().asUnformattedString();
            }
        };
        addButton(groupTypeButton);

        createGroup = new ButtonBase(3, guiLeft + 6, guiTop + ySize - 27, xSize - 12, 20, CREATE) {
            @Override
            public void onPress() {
                createGroup();
            }
        };
        addButton(createGroup);
    }

    private void createGroup() {
        if (!groupName.getText().isEmpty()) {
            ClientServerNetManager.sendToServer(new CreateGroupPacket(groupName.getText(), password.getText().isEmpty() ? null : password.getText(), groupType.getType()));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (groupName == null) {
            return;
        }
        groupName.tick();
        password.tick();
        createGroup.active = !groupName.getText().isEmpty();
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
        if (groupName == null) {
            return;
        }
        groupName.render();
        password.render();
        textRenderer.draw(CREATE_GROUP.asUnformattedString(), guiLeft + xSize / 2 - textRenderer.getStringWidth(CREATE_GROUP.asUnformattedString()) / 2, guiTop + 7, FONT_COLOR);
        textRenderer.draw(GROUP_NAME.asUnformattedString(), guiLeft + 8, guiTop + 7 + textRenderer.fontHeight + 5, FONT_COLOR);
        textRenderer.draw(OPTIONAL_PASSWORD.asUnformattedString(), guiLeft + 8, guiTop + 7 + (textRenderer.fontHeight + 5) * 2 + 10 + 2, FONT_COLOR);

        if (mouseX >= groupTypeButton.x && mouseY >= groupTypeButton.y && mouseX < groupTypeButton.x + groupTypeButton.getWidth() && mouseY < groupTypeButton.y + groupTypeButton.getHeight()) {
            de.maxhenkel.voicechat.util.LegacyCompat.drawHoveringText(this, client.textRenderer.wrapLines(groupType.getDescription().asUnformattedString(), 200), mouseX, mouseY);
        }
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        super.keyPressed(typedChar, keyCode);
        if (groupName == null) {
            return;
        }
        if (groupName.keyPressed(typedChar, keyCode) | password.keyPressed(typedChar, keyCode)) {
            return;
        }

        if (keyCode == Keyboard.KEY_RETURN) {
            createGroup();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (groupName == null) {
            return;
        }
        groupName.mouseClicked(mouseX, mouseY, mouseButton);
        password.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void init(MinecraftClient minecraft, int width, int height) {
        String groupNameText = groupName.getText();
        String passwordText = password.getText();
        super.init(minecraft, width, height);
        groupName.setText(groupNameText);
        password.setText(passwordText);
    }

}
