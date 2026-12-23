package de.maxhenkel.voicechat.gui.widgets;

import com.google.common.collect.Lists;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;

import java.util.List;

public abstract class ListScreenEntryBase implements EntryListWidget.Entry {

    protected final MinecraftClient client;
    protected final List<ButtonWidget> children;
    protected boolean selected;

    public ListScreenEntryBase() {
        this.children = Lists.newArrayList();
        client = MinecraftClient.getInstance();
    }

    public List<? extends ButtonWidget> children() {
        return children;
    }

    @Override
    public void updatePosition(int slotIndex, int x, int y) {

    }

    @Override
    public void render(int slotIndex, int x, int y, int listWidth, int slotHeight, int mouseX, int mouseY, boolean isSelected) {
        selected = isSelected;
    }

    @Override
    public boolean mouseClicked(int slotIndex, int mouseX, int mouseY, int mouseEvent, int relativeX, int relativeY) {
        for (ButtonWidget button : children) {
            if (button.isMouseOver(client, mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void mouseReleased(int slotIndex, int x, int y, int mouseEvent, int relativeX, int relativeY) {
        for (ButtonWidget button : children) {
            button.mouseReleased(x, y);
        }
    }

    public boolean isSelected() {
        return selected;
    }
}
