package com.freanz3000.compactenginesfly.client.screen;

import com.freanz3000.compactenginesfly.menu.EngineMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics; //nope
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class EngineScreen extends AbstractContainerScreen<EngineMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("createcompactengines", "textures/gui/engine.png");
    private static final int FUEL_X = 14;
    private static final int FUEL_Y = 22;
    private static final int FUEL_W = 14;
    private static final int FUEL_H = 48;
    private static final int SLOT_X = 80;
    private static final int SLOT_Y = 36;
    private static final int OVERLAY_U = 180;
    private static final int OVERLAY_V = 0;
    private static final int FLUID_U = 196;
    private static final int FLUID_V = 0;
    private static final int TEXT_MAX_W = 96;

    public EngineScreen(EngineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        g.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
        float ratio = ((EngineMenu)this.menu).getFuelRatio();
        int filled = Mth.clamp(Mth.ceil(48.0F * ratio), 0, 48);
        if (ratio > 0.0F && filled == 0) {
            filled = 1;
        }

        if (filled > 0) {
            g.blit(TEXTURE, x + 14, y + 22 + 48 - filled, 196, 48 - filled, 14, filled);
        }

        RenderSystem.enableBlend();
        g.blit(TEXTURE, x + 14, y + 22, 180, 0, 14, 48);
        RenderSystem.disableBlend();
    }

    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        this.drawClipped(g, this.title, this.titleLabelX, this.titleLabelY, this.imageWidth - 16, 4210752, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
        int tx = 102;
        int ty = 22;
        this.line(g, Component.translatable("gui.createcompactengines.stress", new Object[]{formatSu(((EngineMenu)this.menu).getStressCapacity())}), tx, ty, 5913088);
        this.line(g, Component.translatable("gui.createcompactengines.rpm", new Object[]{String.format("%.0f", ((EngineMenu)this.menu).getRpm())}), tx, ty + 12, 5913088);
        this.line(g, Component.translatable("gui.createcompactengines.consumption", new Object[]{String.format("%.2f", ((EngineMenu)this.menu).getConsumption())}), tx, ty + 24, 5913088);
        this.line(g, ((EngineMenu)this.menu).hasIntercooler() ? Component.translatable("gui.createcompactengines.intercooler_on") : Component.translatable("gui.createcompactengines.intercooler_off"), tx, ty + 36, ((EngineMenu)this.menu).hasIntercooler() ? 2062879 : 5592405);
    }

    private void line(GuiGraphics g, Component text, int x, int y, int color) {
        g.pose().pushPose();
        g.pose().scale(0.75F, 0.75F, 1.0F);
        this.drawClipped(g, text, Math.round((float)x / 0.75F), Math.round((float)y / 0.75F), 96, color, false);
        g.pose().popPose();
    }

    private void drawClipped(GuiGraphics g, Component text, int x, int y, int maxWidth, int color, boolean shadow) {
        List<FormattedCharSequence> parts = this.font.split(text, maxWidth);
        if (!parts.isEmpty()) {
            g.drawString(this.font, (FormattedCharSequence)parts.get(0), x, y, color, shadow);
        }

    }

    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
        int x = this.leftPos;
        int y = this.topPos;
        if (mouseX >= x + 14 && mouseX < x + 14 + 14 && mouseY >= y + 22 && mouseY < y + 22 + 48) {
            Font var10001 = this.font;
            MutableComponent var10002 = Component.translatable("gui.createcompactengines.fuel");
            int var10003 = ((EngineMenu)this.menu).getFuelAmount();
            g.renderComponentTooltip(var10001, List.of(var10002, Component.literal(var10003 + " / " + ((EngineMenu)this.menu).getFuelCapacity() + " mB")), mouseX, mouseY);
        } else if (!((EngineMenu)this.menu).hasIntercooler() && mouseX >= x + 80 - 1 && mouseX < x + 80 + 17 && mouseY >= y + 36 - 1 && mouseY < y + 36 + 17) {
            g.renderComponentTooltip(this.font, List.of(Component.translatable("gui.createcompactengines.intercooler_slot"), Component.translatable("gui.createcompactengines.intercooler_bonus")), mouseX, mouseY);
        }

    }

    private static String formatSu(float su) {
        return su >= 1000.0F ? String.format("%.1fk", su / 1000.0F) : String.format("%.0f", su);
    }
}
