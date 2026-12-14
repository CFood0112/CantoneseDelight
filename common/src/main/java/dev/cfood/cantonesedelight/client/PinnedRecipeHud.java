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
import net.minecraft.util.FormattedCharSequence;
import java.util.ArrayList;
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
        var mc = Minecraft.getInstance();
        if (mc.screen != null) return;
        renderNote(g, mc);
    }

    /**
     * Called from the container-screen hook after the dim layer and before the container background,
     * so the note stays readable without covering slots, the recipe book or tooltips.
     */
    public static void renderOnContainer(GuiGraphics g) {
        var mc = Minecraft.getInstance();
        if (!(mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)) return;
        renderNote(g, mc);
    }

    private static void renderNote(GuiGraphics g, Minecraft mc) {
        var entry = pinned;
        if (entry == null) return;
        if (mc.options.hideGui || mc.player == null || mc.level == null) return;

        if (!CookbookKnowledge.accessible(entry)) { clear(); return; }
        var font = mc.font;
        var groups = entry.groups().stream().filter(gr -> !gr.ingredients().isEmpty()).toList();
        if (groups.isEmpty()) return;

        // Measure once with the active language and font. The same wrapped lines drive rendering.
        record Row(CookbookContent.IngredientNote note, ItemStack display,
                   List<FormattedCharSequence> lines, int height) {}
        record Section(List<FormattedCharSequence> heading, List<Row> rows, boolean checkable) {}
        var sections = new ArrayList<Section>();
        int pad = 4;
        int nameOffset = 18;
        int checkWidth = font.width("✓");
        int rowPadding = pad * 2 + nameOffset + checkWidth + 3;
        int headerPadding = pad * 2 + 19;
        int maxWidth = Math.clamp((int) (g.guiWidth() * 0.26F / HUD_SCALE), 116, 156);
        int panelW = Math.clamp(font.width(entry.title()) + headerPadding, 66, maxWidth);
        var title = font.split(entry.title(), maxWidth - headerPadding);
        int headerH = Math.max(16, title.size() * font.lineHeight + 2);
        int totalH = pad * 2 + headerH;
        for (var group : groups) {
            var label = Component.translatable(group.titleKey());
            var heading = font.split(label, maxWidth - pad * 2);
            var rows = new ArrayList<Row>();
            for (var note : group.ingredients()) {
                var items = note.ingredient().getItems();
                if (items.length == 0) continue;
                var display = items[0].copyWithCount(note.count());
                var name = display.getHoverName();
                // A vanilla item name can carry a rarity color. Keep the checklist's own colors.
                var lines = font.split(Component.literal(name.getString()), maxWidth - rowPadding);
                int height = Math.max(16, lines.size() * font.lineHeight + 2);
                panelW = Math.max(panelW, Math.min(maxWidth, rowPadding + font.width(name.getString())));
                rows.add(new Row(note, display, lines, height));
                totalH += height;
            }
            if (rows.isEmpty()) continue;
            panelW = Math.max(panelW, Math.min(maxWidth, font.width(label) + pad * 2));
            totalH += heading.size() * (font.lineHeight + 1) + 2;
            sections.add(new Section(heading, rows, group.checkable()));
        }
        if (sections.isEmpty()) return;
        // Keep the usual scale unless wrapping would push the last ingredients off screen.
        float scale = Math.min(HUD_SCALE, Math.max(1, g.guiHeight() - 28) / (float) totalH);

        g.pose().pushPose();
        g.pose().translate(6.0F, 6.0F, 0.0F);
        g.pose().scale(scale, scale, 1.0F);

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
        g.renderItem(result, x + pad, y + pad - 2 + (headerH - 16) / 2);
        int titleY = y + pad + (headerH - title.size() * font.lineHeight) / 2 - 1;
        for (var line : title) {
            g.drawString(font, line, x + pad + 19, titleY, TITLE_INK, false);
            titleY += font.lineHeight;
        }
        int cy = y + pad + headerH - 1;
        g.fill(x + pad, cy, x + panelW - pad, cy + 1, RULE);
        cy += 3;

        // Gather items already placed inside a looked-at Wok (if any) so live checkmarks include them!
        List<ItemStack> wokItems = lookedAtWokIngredients(mc);

        for (var section : sections) {
            for (var line : section.heading()) {
                g.drawString(font, line, x + pad, cy, MUTED, false);
                cy += font.lineHeight + 1;
            }
            for (var row : section.rows()) {
                var note = row.note();
                boolean has = section.checkable() && hasIngredient(mc.player, wokItems, note.ingredient(), note.count());
                int iconY = cy + (row.height() - 16) / 2;
                g.renderItem(row.display(), x + pad, iconY);
                g.renderItemDecorations(font, row.display(), x + pad, iconY);
                int textY = cy + (row.height() - row.lines().size() * font.lineHeight + 1) / 2;
                for (var line : row.lines()) {
                    g.drawString(font, line, x + pad + nameOffset, textY, has ? CHECK_OK : INK, false);
                    textY += font.lineHeight;
                }
                if (has) {
                    g.drawString(font, "✓", x + panelW - pad - checkWidth, iconY + 4, CHECK_OK, false);
                }
                cy += row.height();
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
