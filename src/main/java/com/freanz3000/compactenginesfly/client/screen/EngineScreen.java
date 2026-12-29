package com.freanz3000.compactenginesfly.client.screen;

import com.freanz3000.compactenginesfly.menu.EngineMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class EngineScreen extends AbstractContainerScreen<EngineMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("createcompactengines", "textures/gui/engine.png");

    public EngineScreen(EngineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        float ratio = this.menu.getFuelRatio();
        int filled = Mth.clamp(Mth.ceil(48.0F * ratio), 0, 48);
        if (ratio > 0.0F && filled == 0) {
            filled = 1;
        }
        if (filled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 14, y + 22 + 48 - filled,
                196, 48 - filled, 14, filled, 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 14, y + 22, 180, 0, 14, 48, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        this.drawClipped(graphics, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16, 4210752);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
        int tx = 102;
        int ty = 22;
        this.line(graphics, Component.translatable("gui.createcompactengines.stress", formatSu(this.menu.getStressCapacity())), tx, ty, 5913088);
        this.line(graphics, Component.translatable("gui.createcompactengines.rpm", String.format("%.0f", this.menu.getRpm())), tx, ty + 12, 5913088);
        this.line(graphics, Component.translatable("gui.createcompactengines.consumption", String.format("%.2f", this.menu.getConsumption())), tx, ty + 24, 5913088);
        this.line(graphics, this.menu.hasIntercooler()
            ? Component.translatable("gui.createcompactengines.intercooler_on")
            : Component.translatable("gui.createcompactengines.intercooler_off"),
            tx, ty + 36, this.menu.hasIntercooler() ? 2062879 : 5592405);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        if (mouseX >= x + 14 && mouseX < x + 28 && mouseY >= y + 22 && mouseY < y + 70) {
            MutableComponent fuelLabel = Component.translatable("gui.createcompactengines.fuel");
            int amount = this.menu.getFuelAmount();
            graphics.setComponentTooltipForNextFrame(this.font,
                List.of(fuelLabel, Component.literal(amount + " / " + this.menu.getFuelCapacity() + " mB")),
                mouseX, mouseY);
        } else if (!this.menu.hasIntercooler() && mouseX >= x + 79 && mouseX < x + 97
            && mouseY >= y + 35 && mouseY < y + 53) {
            graphics.setComponentTooltipForNextFrame(this.font,
                List.of(Component.translatable("gui.createcompactengines.intercooler_slot"),
                    Component.translatable("gui.createcompactengines.intercooler_bonus")),
                mouseX, mouseY);
        }
    }

    private void line(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().scale(0.75F, 0.75F);
        this.drawClipped(graphics, text, Math.round(x / 0.75F), Math.round(y / 0.75F), 96, color);
        graphics.pose().popMatrix();
    }

    private void drawClipped(GuiGraphicsExtractor graphics, Component text, int x, int y, int maxWidth, int color) {
        List<FormattedCharSequence> parts = this.font.split(text, maxWidth);
        if (!parts.isEmpty()) {
            graphics.text(this.font, parts.getFirst(), x, y, color, false);
        }
    }

    private static String formatSu(float su) {
        return su >= 1000.0F ? String.format("%.1fk", su / 1000.0F) : String.format("%.0f", su);
    }
}
