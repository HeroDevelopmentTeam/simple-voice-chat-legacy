package de.maxhenkel.voicechat.gui.volume;

import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.widgets.IngameListScreenBase;
import net.minecraft.client.gui.widget.TextFieldWidget;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import org.lwjgl.input.Keyboard;

import java.util.Locale;

public class AdjustVolumesScreen extends IngameListScreenBase {

    protected static final Identifier TEXTURE = new Identifier(Voicechat.MODID, "textures/gui/gui_volumes.png");
    protected static final Text TITLE = new TranslatableText("gui.voicechat.adjust_volume.title");
    protected static final Text SEARCH_HINT = new TranslatableText("message.voicechat.search_hint").setStyle(new Style().setFormatting(Formatting.GRAY).setItalic(true));
    protected static final Text EMPTY_SEARCH = new TranslatableText("message.voicechat.search_empty").setStyle(new Style().setFormatting(Formatting.GRAY));

    protected static final int HEADER_SIZE = 16;
    protected static final int FOOTER_SIZE = 8;
    protected static final int SEARCH_HEIGHT = 16;
    protected static final int UNIT_SIZE = 18;
    protected static final int CELL_HEIGHT = 36;

    protected AdjustVolumeList volumeList;
    protected TextFieldWidget searchBox;
    protected String lastSearch;
    protected int units;

    public AdjustVolumesScreen() {
        super(TITLE, 236, 0);
        this.lastSearch = "";
    }

    @Override
    public void tick() {
        super.tick();
        searchBox.tick();
    }

    @Override
    public void init() {
        super.init();
        guiLeft = guiLeft + 2;
        guiTop = 32;
        int minUnits = MathHelper.ceil((float) (CELL_HEIGHT + SEARCH_HEIGHT + 4) / (float) UNIT_SIZE);
        units = Math.max(minUnits, (height - HEADER_SIZE - FOOTER_SIZE - guiTop * 2 - SEARCH_HEIGHT) / UNIT_SIZE);
        ySize = HEADER_SIZE + units * UNIT_SIZE + FOOTER_SIZE;

        Keyboard.enableRepeatEvents(true);

        volumeList = new AdjustVolumeList(width, units * UNIT_SIZE - SEARCH_HEIGHT, guiTop + HEADER_SIZE + SEARCH_HEIGHT, CELL_HEIGHT, this);

        String string = searchBox != null ? searchBox.getText() : "";
        searchBox = new TextFieldWidget(0, textRenderer, guiLeft + 28, guiTop + HEADER_SIZE + 6, 196, SEARCH_HEIGHT);
        searchBox.setMaxLength(16);
        searchBox.setHasBorder(false);
        searchBox.setVisible(true);
        searchBox.setEditableColor(0xFFFFFF);
        searchBox.setText(string);
        setList(volumeList);
    }

    @Override
    public void removed() {
        super.removed();
        Keyboard.enableRepeatEvents(false);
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
        textRenderer.draw(TITLE.asFormattedString(), width / 2 - textRenderer.getStringWidth(TITLE.asUnformattedString()) / 2, guiTop + 5, VoiceChatScreenBase.FONT_COLOR);

        if (volumeList == null) {
            return;
        }

        if (!volumeList.isEmpty()) {
            volumeList.render(mouseX, mouseY, delta);
        } else if (!searchBox.getText().isEmpty()) {
            drawCenteredString(textRenderer, EMPTY_SEARCH.asFormattedString(), width / 2, guiTop + HEADER_SIZE + (units * UNIT_SIZE) / 2 - textRenderer.fontHeight / 2, -1);
        }
        if (!searchBox.isFocused() && searchBox.getText().isEmpty()) {
            drawWithShadow(textRenderer, SEARCH_HINT.asFormattedString(), searchBox.x, searchBox.y, -1);
        } else {
            GlStateManager.disableLighting();
            GlStateManager.disableBlend();
            searchBox.render();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (volumeList == null) {
            return;
        }
        searchBox.mouseClicked(mouseX, mouseY, mouseButton);
        volumeList.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyPressed(char typedChar, int keyCode)  {
        super.keyPressed(typedChar, keyCode);
        if (searchBox == null) {
            return;
        }
        searchBox.keyPressed(typedChar, keyCode);
        checkSearchStringUpdate(searchBox.getText());
    }

    private void checkSearchStringUpdate(String string) {
        if (!(string = string.toLowerCase(Locale.ROOT)).equals(lastSearch)) {
            volumeList.setFilter(string);
            lastSearch = string;
        }
    }

}