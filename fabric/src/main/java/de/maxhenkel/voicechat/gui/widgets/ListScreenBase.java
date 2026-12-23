package de.maxhenkel.voicechat.gui.widgets;

import de.maxhenkel.voicechat.gui.ScreenBase;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;


public abstract class ListScreenBase extends ScreenBase {

    private Runnable postRender;
    private ListScreenListBase<?> list;

    public ListScreenBase(Text title) {
        super(title);
    }

    @Override
    public void handleMouse()  {
        super.handleMouse();
        if (list != null) {
            list.handleMouse();
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget button)  {
        super.buttonClicked(button);
        if (list != null) {
            list.buttonClicked(button);
        }
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        super.render(mouseX, mouseY, delta);
        if (list != null) {
            list.render(mouseX, mouseY, delta);
        }
        if (postRender != null) {
            postRender.run();
            postRender = null;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)  {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (list != null) {
            list.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        super.mouseReleased(mouseX, mouseY, mouseButton);
        if (list != null) {
            list.mouseReleased(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    public void init(MinecraftClient mcIn, int w, int h) {
        super.init(mcIn, w, h);
    }

    public void setList(ListScreenListBase<?> list) {
        this.list = list;
    }

    public void removeList() {
        this.list = null;
    }

    public void postRender(Runnable postRender) {
        this.postRender = postRender;
    }

}
