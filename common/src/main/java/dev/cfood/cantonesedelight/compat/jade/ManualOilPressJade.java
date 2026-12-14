package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/** Manual Oil Press: pressing state, progress, blocked-output warning and a source/bottle/oil/meal overview. */
final class ManualOilPressJade {
    private ManualOilPressJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "manual_oil_press");

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof ManualOilPressBlockEntity press)) return;
            var tag = new CompoundTag();
            tag.putBoolean("Processing", press.isProcessing());
            tag.putBoolean("Blocked", press.outputBlocked());
            tag.putInt("Progress", press.progress());
            tag.putInt("Duration", press.duration());
            // While pressing, the active batch sits in escrow; merge it with anything still in the visible slots.
            writeOverview(tag, "Source", merge(press.getItem(0), press.lockedSource()), accessor);
            writeOverview(tag, "Bottle", merge(press.getItem(1), press.lockedBottle()), accessor);
            writeOverview(tag, "Oil", press.getItem(2), accessor);
            writeOverview(tag, "Meal", press.getItem(3), accessor);
            if (press.isProcessing()) {
                writeOverview(tag, "PendingOil", press.lockedOil(), accessor);
                writeOverview(tag, "PendingMeal", press.lockedMeal(), accessor);
            }
            serverData.put(JadeData.ROOT, tag);
        }

        /** Sends the item as a count-1 stack plus a separate counter; display totals can exceed the normal stack size. */
        private static void writeOverview(CompoundTag tag, String key, ItemStack stack, BlockAccessor accessor) {
            if (stack.isEmpty()) return;
            tag.putInt(key + "Count", stack.getCount());
            JadeData.writeStack(tag, key, stack.copyWithCount(1), accessor);
        }

        private static ItemStack merge(ItemStack slot, ItemStack escrow) {
            if (escrow.isEmpty()) return slot.copy();
            if (slot.isEmpty()) return escrow.copy();
            if (ItemStack.isSameItemSameComponents(slot, escrow)) {
                var merged = slot.copy();
                merged.setCount(slot.getCount() + escrow.getCount());
                return merged;
            }
            return slot.copy();
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Processing", Tag.TAG_BYTE)) return;
            boolean processing = data.getBoolean("Processing");
            tooltip.add(Component.translatable("jade.cantonesedelight.oil_press.phase", Component.translatable(processing
                ? "jade.cantonesedelight.oil_press.phase.pressing" : "jade.cantonesedelight.oil_press.phase.idle")));
            if (processing) {
                int p = Math.max(0, data.getInt("Progress")), d = Math.max(0, data.getInt("Duration"));
                if (data.getBoolean("Blocked")) {
                    tooltip.add(Component.translatable("message.cantonesedelight.oil_press.blocked").withStyle(ChatFormatting.RED));
                    JadeData.addProgress(tooltip, 1F);
                } else {
                    int elapsed = Math.min(p, d);
                    tooltip.add(Component.translatable("jade.cantonesedelight.oil_press.progress",
                        JadeData.percent(elapsed, d), JadeData.secondsLeft(d - elapsed)));
                    if (d > 0) JadeData.addProgress(tooltip, (float) elapsed / (float) d);
                }
            }
            addOverview(tooltip, accessor, data, "Source", "gui.cantonesedelight.oil_press.source");
            addOverview(tooltip, accessor, data, "Bottle", "gui.cantonesedelight.oil_press.bottle");
            addOverview(tooltip, accessor, data, "Oil", "gui.cantonesedelight.oil_press.oil");
            addOverview(tooltip, accessor, data, "Meal", "gui.cantonesedelight.oil_press.meal");
            addOverview(tooltip, accessor, data, "PendingOil", "jade.cantonesedelight.oil_press.pending_oil");
            addOverview(tooltip, accessor, data, "PendingMeal", "jade.cantonesedelight.oil_press.pending_meal");
        }

        private static void addOverview(ITooltip tooltip, BlockAccessor accessor, CompoundTag data, String key, String labelKey) {
            var stack = JadeData.readStack(accessor, data, key);
            if (stack.isEmpty()) return;
            int count = Math.max(1, data.getInt(key + "Count"));
            var helper = IElementHelper.get();
            tooltip.add(helper.smallItem(stack));
            tooltip.append(helper.spacer(4, 0));
            Component name = count > 1
                ? Component.translatable("jade.cantonesedelight.counted", stack.getHoverName(), count)
                : stack.getHoverName();
            tooltip.append(helper.text(Component.translatable("jade.cantonesedelight.oil_press.entry",
                Component.translatable(labelKey), name)));
        }
    }
}
