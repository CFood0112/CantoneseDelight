package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SteamerScreen extends AbstractContainerScreen<SteamerMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, "textures/gui/steamer_gui.png");

    public SteamerScreen(SteamerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = menu.waterY() + 120;
        inventoryLabelY = menu.waterY() + 26;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        // Modular blit supporting 1, 2, or 3 bamboo steamer layers cleanly
        g.blit(TEX, x, y, 0, 0, 176, 22);
        for (int i = 0; i < menu.layerCount(); i++) {
            g.blit(TEX, x, y + 22 + i * 30, 0, 22, 176, 30);
        }
        g.blit(TEX, x, y + menu.waterY() - 4, 0, 112, 176, 124);

        for (int i = 0; i < menu.layerCount(); i++) {
            int w = menu.progressPixels(i);
            if (w > 0) g.blit(TEX, x + 120, y + 26 + i * 30, 176, 0, w, 16);
        }
        int water = menu.waterPixels();
        if (water > 0) g.blit(TEX, x + 34, y + menu.waterY() + 3, 0, 240, water, 10);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int wx = leftPos + 33, wy = topPos + menu.waterY() + 2;
        if (mouseX >= wx && mouseX < wx + 134 && mouseY >= wy && mouseY < wy + 12) {
            int pct = Math.clamp(Math.round(menu.water() * 100.0F / 7200.0F), 0, 100);
            g.renderTooltip(font, Component.translatable("gui.cantonesedelight.steamer.water_level", pct), mouseX, mouseY);
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
