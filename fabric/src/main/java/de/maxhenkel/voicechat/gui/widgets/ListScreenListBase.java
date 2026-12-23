package de.maxhenkel.voicechat.gui.widgets;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.util.Window;
import net.minecraft.client.render.Tessellator;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class ListScreenListBase<T extends ListScreenEntryBase> extends EntryListWidget {

    private final List<T> entries;

    public ListScreenListBase(int width, int height, int top, int size) {
        super(MinecraftClient.getInstance(), width, height, top, top + height, size);
        entries = new ArrayList<>();
    }

    public List<T> children() {
        return entries;
    }

    public void replaceEntries(Collection<T> e) {
        entries.clear();
        entries.addAll(e);
    }

    public void clearEntries() {
        entries.clear();
    }

    public T getEntryTyped(int index) {
        return entries.get(index);
    }

    public void removeEntry(T entry) {
        entries.remove(entry);
    }

    public void addEntry(T entry) {
        entries.add(entry);
    }

    @Override
    public EntryListWidget.Entry getEntry(int index) {
        return entries.get(index);
    }

    @Override
    protected int getEntryCount() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public void updateSize(int width, int height, int y, int x) {
        this.width = width;
        this.height = height;
        this.yStart = y;
        this.yEnd = y;
        this.xStart = 0;
        this.xEnd = width;
    }

    @Override
    public void render(int mouseXIn, int mouseYIn, float partialTicks) {
        Window scaledResolution = new Window(client);
        double scale = scaledResolution.getScaleFactor();
        int scaledHeight = scaledResolution.getHeight();
        enableScissor(0, (int) ((double) (scaledHeight - yEnd) * scale), Integer.MAX_VALUE / 2, (int) ((double) height * scale));
        super.render(mouseXIn, mouseYIn, partialTicks);
        disableScissor();
    }

    public static void enableScissor(int x1, int y1, int x2, int y2) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x1, y1, x2, y2);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @Override
    protected void renderBackground() {

    }

    @Override
    protected void renderHoleBackground(int startY, int endY, int startAlpha, int endAlpha) {

    }

    @Override
    protected int getMaxPosition() {
        return Math.max(super.getMaxPosition(), 1);
    }
}
