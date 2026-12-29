package com.freanz3000.compactenginesfly.client.screen;

import com.freanz3000.compactenginesfly.menu.SeatBindMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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

    private static void panel(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1) {
        graphics.fill(x0, y0, x1, y1, -16777216);
        graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, -1);
        graphics.fill(x0 + 2, y0 + 2, x1 - 1, y1 - 1, -11184811);
        graphics.fill(x0 + 2, y0 + 2, x1 - 2, y1 - 2, -3750202);
    }

    private static void slotBox(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, -13158601);
        graphics.fill(x, y, x + 18, y + 18, -1);
        graphics.fill(x, y, x + 17, y + 17, -7631989);
    }

    @Override
    protected void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        panel(graphics, this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight);

        for (Slot slot : this.menu.slots) {
            slotBox(graphics, this.leftPos + slot.x, this.topPos + slot.y);
        }

        for (int i = 0; i < KEYS.length; ++i) {
            int cx = this.leftPos + 14 + i * 30;
            graphics.fill(cx - 3, this.topPos + 20, cx + 19, this.topPos + 32, -12962254);
            graphics.centeredText(this.font, KEYS[i], cx + 8, this.topPos + 22, 16765562);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(this.font, this.title, 8, 6, 4210752, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 72, 4210752, false);
    }
}
