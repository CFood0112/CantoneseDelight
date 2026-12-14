package dev.cfood.cantonesedelight.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * Wire format and tooltip helpers shared by the server data providers and the client components.
 * Server providers only use the NBT/result helpers; every {@link IElementHelper} call lives in a client component.
 *
 * <p>Result stacks are sent as-is; Jade always shows the real dish name. Cookbook progress is not a
 * visibility gate (the dish icon and serving UI already reveal it).
 */
final class JadeData {
    private JadeData() {}

    /** Every machine payload lives in this single namespaced sub-compound so generic key names cannot collide. */
    static final String ROOT = "cantonesedelight";

    static final String HAS_RESULT = "HasResult";
    static final String RESULT = "Result";

    static void writeResult(CompoundTag tag, ItemStack result, BlockAccessor accessor) {
        if (result.isEmpty()) return;
        tag.putBoolean(HAS_RESULT, true);
        tag.put(RESULT, result.save(accessor.getLevel().registryAccess()));
    }

    static ItemStack readResult(BlockAccessor accessor, CompoundTag tag) {
        if (!tag.getBoolean(HAS_RESULT)) return ItemStack.EMPTY;
        return ItemStack.parseOptional(accessor.getLevel().registryAccess(), tag.getCompound(RESULT));
    }

    static void writeStack(CompoundTag tag, String key, ItemStack stack, BlockAccessor accessor) {
        if (!stack.isEmpty()) tag.put(key, stack.save(accessor.getLevel().registryAccess()));
    }

    static ItemStack readStack(BlockAccessor accessor, CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_COMPOUND)
            ? ItemStack.parseOptional(accessor.getLevel().registryAccess(), tag.getCompound(key))
            : ItemStack.EMPTY;
    }

    static void writeStacks(CompoundTag tag, String key, List<ItemStack> stacks, BlockAccessor accessor) {
        if (stacks.isEmpty()) return;
        var list = new ListTag();
        var lookup = accessor.getLevel().registryAccess();
        for (var stack : stacks) if (!stack.isEmpty()) list.add(stack.save(lookup));
        if (!list.isEmpty()) tag.put(key, list);
    }

    static List<ItemStack> readStacks(BlockAccessor accessor, CompoundTag tag, String key) {
        var list = tag.getList(key, Tag.TAG_COMPOUND);
        var result = new ArrayList<ItemStack>(list.size());
        var lookup = accessor.getLevel().registryAccess();
        for (var entry : list) {
            if (!(entry instanceof CompoundTag compound)) continue;
            var stack = ItemStack.parseOptional(lookup, compound);
            if (!stack.isEmpty()) result.add(stack);
        }
        return result;
    }

    /** Adds the output row: item icon + real name. */
    static void addResult(ITooltip tooltip, BlockAccessor accessor, CompoundTag tag) {
        if (!tag.getBoolean(HAS_RESULT)) return;
        var result = readResult(accessor, tag);
        if (result.isEmpty()) return;
        var helper = IElementHelper.get();
        // smallItem + text is Jade's own proven inline pattern (Lectern / Brewing Stand): same 9px line height.
        tooltip.add(helper.smallItem(result));
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.text(Component.translatable("jade.cantonesedelight.result", counted(result))));
    }

    static Component counted(ItemStack stack) {
        return stack.getCount() > 1
            ? Component.translatable("jade.cantonesedelight.counted", stack.getHoverName(), stack.getCount())
            : stack.getHoverName();
    }

    /** Appends item icons to the current line, replacing the overflow with a "+N" counter. */
    static void appendItems(ITooltip tooltip, List<ItemStack> items, int max) {
        if (items.isEmpty()) return;
        var helper = IElementHelper.get();
        int shown = Math.min(items.size(), max);
        for (int i = 0; i < shown; i++) {
            tooltip.append(helper.spacer(i == 0 ? 4 : 2, 0));
            tooltip.append(helper.smallItem(items.get(i)));
        }
        if (items.size() > shown) {
            tooltip.append(helper.spacer(2, 0));
            tooltip.append(helper.text(Component.translatable("jade.cantonesedelight.more", items.size() - shown)));
        }
    }

    /**
     * A slim progress bar on its own line; callers print the numeric progress on the line above.
     * fitContent is disabled so the bar always renders at its cached 80x4 size instead of stretching to the line.
     */
    static void addProgress(ITooltip tooltip, float fraction) {
        var helper = IElementHelper.get();
        var style = helper.progressStyle();
        style.fitContentX(false);
        style.fitContentY(false);
        tooltip.add(helper.progress(Math.clamp(fraction, 0F, 1F), null, style, BoxStyle.getTransparent(), false)
            .size(new Vec2(80F, 4F)));
    }

    static long secondsLeft(long ticks) {
        return Math.max(0L, (ticks + 19L) / 20L);
    }

    static int secondsFloor(int ticks) {
        return Math.max(0, ticks / 20);
    }

    static int percent(int elapsed, int duration) {
        if (duration <= 0) return 0;
        return Math.clamp(Math.round(100F * Math.clamp(elapsed, 0, duration) / duration), 0, 100);
    }
}
