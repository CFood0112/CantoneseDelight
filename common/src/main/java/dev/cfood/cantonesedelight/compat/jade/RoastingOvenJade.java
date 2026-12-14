package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Roasting Oven: lit state, fuel reserve, three lane progress/duration and the hidden roast names. */
final class RoastingOvenJade {
    private RoastingOvenJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "roasting_oven");

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            // Registered against the Block class so the upper half also resolves the lower half's single block entity.
            var be = accessor.getBlockEntity();
            if (be == null) {
                var state = accessor.getBlockState();
                if (state.getBlock() instanceof RoastingOvenBlock) {
                    be = accessor.getLevel().getBlockEntity(RoastingOvenBlock.lowerPosition(accessor.getPosition(), state));
                }
            }
            if (!(be instanceof RoastingOvenBlockEntity oven)) return;
            var state = accessor.getBlockState();
            boolean lit = state.hasProperty(RoastingOvenBlock.LIT) && state.getValue(RoastingOvenBlock.LIT);
            var player = JadeData.viewer(accessor);
            var tag = new CompoundTag();
            tag.putBoolean("Lit", lit);
            tag.putInt("BurnTime", oven.burnTime());
            tag.putInt("TotalBurnTime", oven.totalBurnTime());
            var lanes = new ListTag();
            for (int lane = 0; lane < 3; lane++) {
                var entry = new CompoundTag();
                var input = oven.getItem(lane);
                var output = oven.getItem(lane + 3);
                int progress = oven.progress(lane), duration = oven.duration(lane);
                String laneState;
                if (!output.isEmpty()) laneState = "done";
                else if (!input.isEmpty() && duration > 0) laneState = "cooking";
                else if (!input.isEmpty()) laneState = "waiting";
                else laneState = "empty";
                entry.putString("State", laneState);
                entry.putInt("Progress", progress);
                entry.putInt("Duration", duration);
                JadeData.writeResult(entry, player, oven.displayResult(lane), accessor);
                lanes.add(entry);
            }
            tag.put("Lanes", lanes);
            serverData.put(JadeData.ROOT, tag);
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Lanes", Tag.TAG_LIST)) return;
            int burn = Math.max(0, data.getInt("BurnTime")), total = Math.max(0, data.getInt("TotalBurnTime"));

            tooltip.add(Component.translatable("jade.cantonesedelight.roasting.lit", Component.translatable(data.getBoolean("Lit")
                ? "jade.cantonesedelight.yes" : "jade.cantonesedelight.no")));
            tooltip.add(Component.translatable("jade.cantonesedelight.roasting.fuel", burn, Math.max(burn, total)));
            if (total > 0) JadeData.addProgress(tooltip, (float) Math.min(burn, total) / (float) total);

            var lanes = data.getList("Lanes", Tag.TAG_COMPOUND);
            int shown = 0;
            for (int i = 0; i < lanes.size(); i++) {
                if (!(lanes.get(i) instanceof CompoundTag entry)) continue;
                int lane = i + 1;
                switch (entry.getString("State")) {
                    case "cooking" -> {
                        int p = Math.max(0, entry.getInt("Progress")), d = Math.max(0, entry.getInt("Duration"));
                        int elapsed = Math.min(p, d);
                        tooltip.add(Component.translatable("jade.cantonesedelight.roasting.lane.cooking",
                            lane, JadeData.secondsFloor(elapsed), JadeData.secondsFloor(d), JadeData.percent(elapsed, d)));
                        if (d > 0) JadeData.addProgress(tooltip, (float) elapsed / (float) d);
                        JadeData.addResult(tooltip, accessor, entry);
                        shown++;
                    }
                    case "done" -> {
                        tooltip.add(Component.translatable("jade.cantonesedelight.roasting.lane.done", lane).withStyle(ChatFormatting.GREEN));
                        JadeData.addResult(tooltip, accessor, entry);
                        shown++;
                    }
                    case "waiting" -> {
                        tooltip.add(Component.translatable("jade.cantonesedelight.roasting.lane.waiting", lane));
                        shown++;
                    }
                    default -> { }
                }
            }
            if (shown == 0) tooltip.add(Component.translatable("jade.cantonesedelight.roasting.empty"));
        }
    }
}
