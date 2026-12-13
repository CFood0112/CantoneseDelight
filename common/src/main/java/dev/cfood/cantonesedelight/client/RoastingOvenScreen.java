package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RoastingOvenScreen extends AbstractContainerScreen<RoastingOvenMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, "textures/gui/roasting_oven_gui.png");

    public RoastingOvenScreen(RoastingOvenMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 206;
        inventoryLabelY = 112;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.blit(TEX, x, y, 0, 0, 176, 206);
        for (int i = 0; i < 3; i++) {
            int w = menu.progressPixels(i);
            if (w > 0) g.blit(TEX, x + 79, y + 31 + i * 24, 176, 0, w, 16);
        }
        int fuel = menu.fuelPixels();
        if (fuel > 0) g.blit(TEX, x + 9, y + 58 + 14 - fuel, 176, 20 + 14 - fuel, 14, fuel);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(font, Component.translatable("gui.cantonesedelight.roasting_oven.input"), 40, 18, 0xFF404040, false);
        g.drawString(font, Component.translatable("gui.cantonesedelight.roasting_oven.output"), 112, 18, 0xFF404040, false);
        g.drawString(font, Component.translatable("gui.cantonesedelight.roasting_oven.fuel"), 8, 99, 0xFF404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int fx = leftPos + 9, fy = topPos + 58;
        if (mouseX >= fx && mouseX < fx + 14 && mouseY >= fy && mouseY < fy + 14) {
            int pct = Math.clamp(Math.round(menu.fuelPixels() * 100.0F / 14.0F), 0, 100);
            g.renderTooltip(font, Component.translatable("gui.cantonesedelight.roasting_oven.fuel_level", pct), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
