package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.BlockHitResult;
import java.util.List;

/** Lightweight, non-intrusive Lingnan rice-paper HUD sticky note for a pinned Cookbook recipe. */
public final class PinnedRecipeHud {
    private static final int PAPER = 0xE6F6E8C6, PAPER_EDGE = 0xEE8F6B40, PAPER_HI = 0xF0FCF3DC;
    private static final int TITLE_INK = 0xFF8C2418, INK = 0xFF472F1C, MUTED = 0xFF7A5D39;
    private static final int CHECK_OK = 0xFF2B7A2B, RULE = 0xCCC8A972, PIN_RED = 0xFFB82825;

    private static CookbookContent.Entry pinned;

    private PinnedRecipeHud() {}

    public static boolean isPinned(CookbookContent.Entry entry) {
        return pinned != null && entry != null && pinned.id().equals(entry.id());
    }

    public static void toggle(CookbookContent.Entry entry) {
        if (entry == null || isPinned(entry)) pinned = null;
        else if (CookbookKnowledge.accessible(entry)) pinned = entry;
    }

    public static void clear() {
        pinned = null;
    }

    private static final float HUD_SCALE = 0.74F;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        var entry = pinned;
        if (entry == null) return;
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null || mc.player == null || mc.level == null) return;

        if (!CookbookKnowledge.accessible(entry)) { clear(); return; }
        var font = mc.font;
        var groups = entry.groups().stream().filter(gr -> !gr.ingredients().isEmpty()).toList();
        if (groups.isEmpty()) return;

        int pad = 4;
        int panelW = Math.max(66, Math.min(116, font.width(entry.title()) + pad * 2 + 19));
        int totalH = pad + 18; // header
        for (var group : groups) {
            panelW = Math.max(panelW, Math.min(116, font.width(Component.translatable(group.titleKey())) + pad * 2));
            totalH += 10; // group title
            for (var note : group.ingredients()) {
                var items = note.ingredient().getItems();
                if (items.length == 0) continue;
                int rowW = pad * 2 + 18 + font.width(items[0].getHoverName()) + 10;
                panelW = Math.max(panelW, Math.min(116, rowW));
                totalH += 16;
            }
            totalH += 2;
        }
        totalH += pad - 2;

        int maxScaledH = Math.max(60, (int) ((mc.getWindow().getGuiScaledHeight() - 28) / HUD_SCALE));
        if (totalH > maxScaledH) {
            totalH = maxScaledH;
        }

        g.pose().pushPose();
        g.pose().translate(6.0F, 6.0F, 0.0F);
        g.pose().scale(HUD_SCALE, HUD_SCALE, 1.0F);

        int x = 0, y = 0;

        // Soft drop shadow + compact vintage rice-paper sticky note
        g.fill(x + 2, y + 2, x + panelW + 2, y + totalH + 2, 0x50120A06);
        g.fill(x, y, x + panelW, y + totalH, PAPER_EDGE);
        g.fill(x + 1, y + 1, x + panelW - 1, y + totalH - 1, PAPER);
        g.fill(x + 1, y + 1, x + panelW - 1, y + 2, PAPER_HI);
        g.fill(x + 1, y + 1, x + 2, y + totalH - 1, PAPER_HI);
        // Tiny crimson pin tack at top center
        int pinX = x + panelW / 2 - 2;
        g.fill(pinX, y - 1, pinX + 4, y + 3, 0xFF5A1010);
        g.fill(pinX + 1, y, pinX + 3, y + 2, PIN_RED);

        // Header: dish icon + title + divider
        var result = entry.result();
        g.renderItem(result, x + pad, y + pad - 2);
        String titleStr = font.plainSubstrByWidth(entry.title().getString(), panelW - pad * 2 - 19);
        g.drawString(font, titleStr, x + pad + 19, y + pad + 2, TITLE_INK, false);
        int cy = y + pad + 15;
        g.fill(x + pad, cy, x + panelW - pad, cy + 1, RULE);
        cy += 3;

        // Gather items already placed inside a looked-at Wok (if any) so live checkmarks include them!
        List<ItemStack> wokItems = lookedAtWokIngredients(mc);

        for (var group : groups) {
            if (cy + 10 > y + totalH - 3) break;
            g.drawString(font, Component.translatable(group.titleKey()), x + pad, cy, MUTED, false);
            cy += 10;
            for (var note : group.ingredients()) {
                if (cy + 16 > y + totalH - 3) break;
                var options = note.ingredient().getItems();
                if (options.length == 0) continue;
                var display = options[0].copy();
                display.setCount(note.count());
                boolean has = hasIngredient(mc.player, wokItems, note.ingredient(), note.count());

                g.renderItem(display, x + pad, cy);
                g.renderItemDecorations(font, display, x + pad, cy);
                String name = font.plainSubstrByWidth(display.getHoverName().getString(), panelW - pad * 2 - 30);
                g.drawString(font, name, x + pad + 18, cy + 4, has ? CHECK_OK : INK, false);
                if (has) {
                    g.drawString(font, "✓", x + panelW - pad - 7, cy + 4, CHECK_OK, false);
                }
                cy += 16;
            }
            cy += 2;
        }

        g.pose().popPose();
    }

    private static List<ItemStack> lookedAtWokIngredients(Minecraft mc) {
        if (mc.hitResult instanceof BlockHitResult bhr && mc.level != null
                && mc.level.getBlockEntity(bhr.getBlockPos()) instanceof WokBlockEntity wok) {
            return wok.renderIngredients();
        }
        return List.of();
    }

    private static boolean hasIngredient(Player player, List<ItemStack> wokItems, Ingredient ing, int needed) {
        int found = 0;
        for (var stack : wokItems) {
            if (!stack.isEmpty() && ing.test(stack)) {
                found += stack.getCount();
                if (found >= needed) return true;
            }
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var stack = inv.getItem(i);
            if (!stack.isEmpty() && ing.test(stack)) {
                found += stack.getCount();
                if (found >= needed) return true;
            }
        }
        return false;
    }
}
