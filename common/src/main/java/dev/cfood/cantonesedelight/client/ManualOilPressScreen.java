package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class ManualOilPressScreen extends AbstractContainerScreen<ManualOilPressMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, "textures/gui/manual_oil_press_gui.png");

    public ManualOilPressScreen(ManualOilPressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.blit(TEX, x, y, 0, 0, 176, 166);
        int w = menu.progressPixels();
        if (w > 0) g.blit(TEX, x + 79, y + 35, 176, 0, w, 16);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        for (int i = 0; i < 4; i++) {
            g.drawString(font, Component.translatable("gui.cantonesedelight.oil_press." + new String[]{"source", "bottle", "oil", "meal"}[i]), new int[]{20, 50, 116, 140}[i], 20, 0xFF404040, false);
        }
        g.drawString(font, Component.translatable(menu.outputBlocked() ? "message.cantonesedelight.oil_press.blocked" : "gui.cantonesedelight.oil_press.handle"), 8, 63, 0xFF555555, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
