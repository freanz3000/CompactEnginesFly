package com.freanz3000.compactenginesfly.client.screen;

import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import net.minecraft.client.gui.GuiGraphics; //nope
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class SeatBindScreen extends AbstractContainerScreen<SeatBindMenu> {
    private static final String[] KEYS = new String[]{"W", "S", "A", "D", "␣"};

    public SeatBindScreen(SeatBindMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    private static void panel(GuiGraphics g, int x0, int y0, int x1, int y1) {
        g.fill(x0, y0, x1, y1, -16777216);
        g.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, -1);
        g.fill(x0 + 2, y0 + 2, x1 - 1, y1 - 1, -11184811);
        g.fill(x0 + 2, y0 + 2, x1 - 2, y1 - 2, -3750202);
    }

    private static void slotBox(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, -13158601);
        g.fill(x, y, x + 18, y + 18, -1);
        g.fill(x, y, x + 17, y + 17, -7631989);
    }

    protected void renderBg(GuiGraphics g, float partialTick, int mx, int my) {
        panel(g, this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight);

        for(Slot s : ((SeatBindMenu)this.menu).slots) {
            slotBox(g, this.leftPos + s.x, this.topPos + s.y);
        }

        for(int i = 0; i < KEYS.length; ++i) {
            int cx = this.leftPos + 14 + i * 30;
            g.fill(cx - 3, this.topPos + 20, cx + 19, this.topPos + 32, -12962254);
            g.drawCenteredString(this.font, KEYS[i], cx + 8, this.topPos + 22, 16765562);
        }

    }

    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(this.font, this.title, 8, 6, 4210752, false);
        g.drawString(this.font, this.playerInventoryTitle, 8, 72, 4210752, false);
    }

    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g, mx, my, pt);
        super.render(g, mx, my, pt);
        this.renderTooltip(g, mx, my);
    }
}
