package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.recipe.SteamingRecipe;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SteamerScreen extends AbstractContainerScreen<SteamerMenu> {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, "textures/gui/steamer_gui.png");
    private static final int SIDEBAR_W = 112;
    private static final int SIDEBAR_GAP = 4;
    private static final int ROW_H = 22;
    private static final int BTN_W = 20;
    private static final int BTN_H = 14;

    private boolean bookOpen = false;
    private int scrollOffset = 0;
    private List<SteamingRecipe> recipes = List.of();

    public SteamerScreen(SteamerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = menu.waterY() + 120;
        inventoryLabelY = menu.waterY() + 26;
    }

    @Override
    protected void init() {
        super.init();
        loadRecipes();
        updateLayout();
    }

    private void loadRecipes() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            recipes = List.of();
            return;
        }
        recipes = mc.level.getRecipeManager()
            .getAllRecipesFor(ModRecipes.STEAMING.get())
            .stream()
            .sorted(Comparator.comparing(h -> h.id().toString()))
            .map(RecipeHolder::value)
            .toList();
    }

    private void updateLayout() {
        if (bookOpen && width >= imageWidth + SIDEBAR_W + SIDEBAR_GAP + 8) {
            leftPos = (width - imageWidth + SIDEBAR_W + SIDEBAR_GAP) / 2;
        } else {
            leftPos = (width - imageWidth) / 2;
        }
    }

    private int btnX() {
        return leftPos + imageWidth - BTN_W - 8;
    }

    private int btnY() {
        return topPos + 5;
    }

    private int sidebarX() {
        return leftPos - SIDEBAR_W - SIDEBAR_GAP;
    }

    private int sidebarY() {
        return topPos;
    }

    private int maxVisibleRows() {
        return Math.max(1, (imageHeight - 30) / ROW_H);
    }

    private int sidebarHeight() {
        int rows = Math.min(Math.max(recipes.size(), 1), maxVisibleRows());
        return Math.min(imageHeight, 26 + rows * ROW_H + 6);
    }

    private boolean isInToggleButton(double mouseX, double mouseY) {
        int bx = btnX(), by = btnY();
        return mouseX >= bx && mouseX < bx + BTN_W && mouseY >= by && mouseY < by + BTN_H;
    }

    private boolean isInSidebar(double mouseX, double mouseY) {
        if (!bookOpen) return false;
        int sx = sidebarX(), sy = sidebarY(), sh = sidebarHeight();
        return mouseX >= sx && mouseX < sx + SIDEBAR_W && mouseY >= sy && mouseY < sy + sh;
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

        renderToggleButton(g, mouseX, mouseY);
        if (bookOpen) {
            renderRecipeSidebar(g, mouseX, mouseY);
        }
    }

    private void renderToggleButton(GuiGraphics g, int mouseX, int mouseY) {
        int bx = btnX(), by = btnY();
        boolean hovered = isInToggleButton(mouseX, mouseY);
        int border = bookOpen ? 0xFF7B3F1D : (hovered ? 0xFF8C6239 : 0xFF6B5038);
        int fill = bookOpen ? 0xFFF4E1B6 : (hovered ? 0xFFF3E4C4 : 0xFFE6D3AD);
        int hi = bookOpen ? 0xFFFDF3D8 : 0xFFF5EAD0;

        g.fill(bx, by, bx + BTN_W, by + BTN_H, border);
        g.fill(bx + 1, by + 1, bx + BTN_W - 1, by + BTN_H - 1, fill);
        g.fill(bx + 1, by + 1, bx + BTN_W - 1, by + 2, hi);

        // Miniature open-book pixel glyph (10x8) centered in button
        int ix = bx + 5, iy = by + 3;
        int cover = bookOpen ? 0xFF9E2B25 : 0xFF6E4B2F;
        g.fill(ix, iy + 1, ix + 10, iy + 8, cover);
        g.fill(ix + 1, iy, ix + 5, iy + 7, 0xFFFFF8E8);
        g.fill(ix + 5, iy, ix + 9, iy + 7, 0xFFF3E7CB);
        g.fill(ix + 5, iy + 1, ix + 6, iy + 7, 0xFFB89E78);
        g.fill(ix + 2, iy + 2, ix + 4, iy + 3, 0xFF8C6E4D);
        g.fill(ix + 2, iy + 4, ix + 4, iy + 5, 0xFF8C6E4D);
        g.fill(ix + 6, iy + 2, ix + 8, iy + 3, 0xFF8C6E4D);
        g.fill(ix + 6, iy + 4, ix + 8, iy + 5, 0xFF8C6E4D);
    }

    private void renderRecipeSidebar(GuiGraphics g, int mouseX, int mouseY) {
        int sx = sidebarX(), sy = sidebarY(), sh = sidebarHeight();

        // Warm bamboo-parchment frame matching steamer_gui.png
        g.fill(sx + 2, sy + 2, sx + SIDEBAR_W + 2, sy + sh + 2, 0x5522160C);
        g.fill(sx, sy, sx + SIDEBAR_W, sy + sh, 0xFF4A3522);
        g.fill(sx + 1, sy + 1, sx + SIDEBAR_W - 1, sy + sh - 1, 0xFF8C6D4B);
        g.fill(sx + 2, sy + 2, sx + SIDEBAR_W - 2, sy + sh - 2, 0xFFEBD9B7);
        g.fill(sx + 2, sy + 2, sx + SIDEBAR_W - 2, sy + 3, 0xFFF8EED8);

        // Header
        Component header = Component.translatable("gui.cantonesedelight.steamer.recipes");
        g.drawString(font, header, sx + 7, sy + 7, 0x4A3320, false);
        g.fill(sx + 6, sy + 18, sx + SIDEBAR_W - 6, sy + 19, 0xFFC8B089);

        int maxRows = maxVisibleRows();
        int maxScroll = Math.max(0, recipes.size() - maxRows);
        scrollOffset = Math.clamp(scrollOffset, 0, maxScroll);

        int startY = sy + 23;
        int rowW = SIDEBAR_W - 12;
        int visible = Math.min(recipes.size() - scrollOffset, maxRows);
        for (int i = 0; i < visible; i++) {
            SteamingRecipe recipe = recipes.get(scrollOffset + i);
            int rx = sx + 6;
            int ry = startY + i * ROW_H;
            boolean hovered = mouseX >= rx && mouseX < rx + rowW && mouseY >= ry && mouseY < ry + ROW_H - 2;
            boolean craftable = canCraftFromInventory(recipe);

            int cardBorder = hovered ? 0xFFA66B2B : (craftable ? 0xFF9F845D : 0xFFBDA987);
            int cardFill = hovered ? 0xFFF6E8C6 : (craftable ? 0xFFE5D2AE : 0xFFDDCCA9);
            g.fill(rx, ry, rx + rowW, ry + ROW_H - 2, cardBorder);
            g.fill(rx + 1, ry + 1, rx + rowW - 1, ry + ROW_H - 3, cardFill);

            ItemStack result = recipe.result();
            g.renderItem(result, rx + 2, ry + 2);

            String name = font.plainSubstrByWidth(result.getHoverName().getString(), rowW - 30);
            int textColor = craftable ? 0x3D2918 : 0x8B7963;
            g.drawString(font, name, rx + 20, ry + 6, textColor, false);

            // Small availability dot on right
            int dotX = rx + rowW - 7;
            int dotY = ry + 8;
            g.fill(dotX, dotY, dotX + 4, dotY + 4, craftable ? 0xFF3E8C44 : 0xFFB09A7B);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);

        int wx = leftPos + 33, wy = topPos + menu.waterY() + 2;
        if (mouseX >= wx && mouseX < wx + 134 && mouseY >= wy && mouseY < wy + 12) {
            int pct = Math.clamp(Math.round(menu.water() * 100.0F / 7200.0F), 0, 100);
            g.renderTooltip(font, Component.translatable("gui.cantonesedelight.steamer.water_level", pct), mouseX, mouseY);
            return;
        }

        if (isInToggleButton(mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("gui.cantonesedelight.steamer.recipes"), mouseX, mouseY);
            return;
        }

        if (bookOpen) {
            SteamingRecipe hovered = hoveredRecipe(mouseX, mouseY);
            if (hovered != null) {
                g.renderComponentTooltip(font, buildRecipeTooltip(hovered), mouseX, mouseY);
                return;
            }
        }

        renderTooltip(g, mouseX, mouseY);
    }

    private SteamingRecipe hoveredRecipe(double mouseX, double mouseY) {
        int sx = sidebarX(), sy = sidebarY();
        int startY = sy + 23;
        int rowW = SIDEBAR_W - 12;
        int rx = sx + 6;
        int visible = Math.min(recipes.size() - scrollOffset, maxVisibleRows());
        for (int i = 0; i < visible; i++) {
            int ry = startY + i * ROW_H;
            if (mouseX >= rx && mouseX < rx + rowW && mouseY >= ry && mouseY < ry + ROW_H - 2) {
                return recipes.get(scrollOffset + i);
            }
        }
        return null;
    }

    private List<Component> buildRecipeTooltip(SteamingRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        lines.add(recipe.result().getHoverName().copy().withStyle(ChatFormatting.GOLD));

        int[] slotCounts = snapshotPlayerSlotCounts();
        int machineStart = menu.machineSlots();
        for (SteamingRecipe.Input input : recipe.ingredients()) {
            int matched = takeMatchingSlot(input, slotCounts, machineStart);
            Component itemName = displayNameFor(input);
            if (matched >= 0) {
                lines.add(Component.literal("✓ ").append(itemName).withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.literal("✗ ").append(itemName).withStyle(ChatFormatting.RED));
            }
        }

        if (findFirstEmptyLayer() < 0) {
            lines.add(Component.translatable("gui.cantonesedelight.steamer.no_empty_layer").withStyle(ChatFormatting.YELLOW));
        } else {
            lines.add(Component.translatable("gui.cantonesedelight.steamer.recipes_hint").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        return lines;
    }

    private Component displayNameFor(SteamingRecipe.Input input) {
        if (input.waterBottle()) {
            return PotionContents.createItemStack(Items.POTION, Potions.WATER).getHoverName();
        }
        ItemStack[] items = input.ingredient().getItems();
        if (items.length > 0) {
            int idx = (int) ((System.currentTimeMillis() / 1000L) % items.length);
            return items[idx].getHoverName();
        }
        return Component.literal("?");
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isInToggleButton(mouseX, mouseY)) {
            bookOpen = !bookOpen;
            updateLayout();
            playClickSound();
            return true;
        }
        if (button == 0 && bookOpen) {
            SteamingRecipe clicked = hoveredRecipe(mouseX, mouseY);
            if (clicked != null) {
                tryAutoFill(clicked);
                return true;
            }
            if (isInSidebar(mouseX, mouseY)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (bookOpen && isInSidebar(mouseX, mouseY) && recipes.size() > maxVisibleRows()) {
            int maxScroll = recipes.size() - maxVisibleRows();
            scrollOffset = Math.clamp(scrollOffset - (int) Math.signum(scrollY), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        if (isInSidebar(mouseX, mouseY)) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton);
    }

    private int findFirstEmptyLayer() {
        for (int l = 0; l < menu.layerCount(); l++) {
            if (menu.locked(l)) continue;
            boolean empty = true;
            for (int i = 0; i < 7; i++) {
                if (menu.getSlot(l * 7 + i).hasItem()) {
                    empty = false;
                    break;
                }
            }
            if (empty) return l;
        }
        return -1;
    }

    private int[] snapshotPlayerSlotCounts() {
        int machineStart = menu.machineSlots();
        int total = Math.max(0, menu.slots.size() - machineStart);
        int[] counts = new int[total];
        for (int i = 0; i < total; i++) {
            ItemStack stack = menu.getSlot(machineStart + i).getItem();
            counts[i] = stack.isEmpty() ? 0 : stack.getCount();
        }
        return counts;
    }

    private int takeMatchingSlot(SteamingRecipe.Input input, int[] counts, int machineStart) {
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] <= 0) continue;
            ItemStack stack = menu.getSlot(machineStart + i).getItem();
            if (!stack.isEmpty() && input.test(stack)) {
                counts[i]--;
                return machineStart + i;
            }
        }
        return -1;
    }

    private boolean canCraftFromInventory(SteamingRecipe recipe) {
        int[] counts = snapshotPlayerSlotCounts();
        int machineStart = menu.machineSlots();
        for (SteamingRecipe.Input input : recipe.ingredients()) {
            if (takeMatchingSlot(input, counts, machineStart) < 0) {
                return false;
            }
        }
        return true;
    }

    private void tryAutoFill(SteamingRecipe recipe) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (!menu.getCarried().isEmpty()) return;

        int layer = findFirstEmptyLayer();
        if (layer < 0) return;

        int[] counts = snapshotPlayerSlotCounts();
        int machineStart = menu.machineSlots();
        int[] sourceSlots = new int[recipe.ingredients().size()];
        for (int i = 0; i < recipe.ingredients().size(); i++) {
            int src = takeMatchingSlot(recipe.ingredients().get(i), counts, machineStart);
            if (src < 0) return;
            sourceSlots[i] = src;
        }

        for (int i = 0; i < sourceSlots.length; i++) {
            int srcSlot = sourceSlots[i];
            int dstSlot = layer * 7 + i;
            mc.gameMode.handleInventoryMouseClick(menu.containerId, srcSlot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(menu.containerId, dstSlot, 1, ClickType.PICKUP, mc.player);
            if (!menu.getCarried().isEmpty()) {
                mc.gameMode.handleInventoryMouseClick(menu.containerId, srcSlot, 0, ClickType.PICKUP, mc.player);
            }
        }
        playClickSound();
    }

    private void playClickSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
