package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.entity.SteamerBlockEntity;
import dev.cfood.cantonesedelight.block.entity.SteamerWater;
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
import snownee.jade.api.ui.IElementHelper;

/** Steamer: per-tier state/progress, shared water and whether it covers the current batch, heat and hidden dish names. */
final class SteamerJade {
    private SteamerJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "steamer");

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof SteamerBlockEntity steamer)) return;
            var player = JadeData.viewer(accessor);
            var tag = new CompoundTag();
            tag.putInt("Water", steamer.water());
            tag.putInt("WaterMax", SteamerWater.CAPACITY);
            tag.putInt("WaterStatus", steamer.waterStatus());
            tag.putBoolean("Heated", steamer.heated());
            var layers = new ListTag();
            for (var layer : steamer.layers()) {
                var entry = new CompoundTag();
                var result = layer.displayResult();
                boolean locked = layer.locked();
                String state;
                if (locked) state = "cooking";
                else if (!layer.getItem(6).isEmpty()) state = "done";
                else if (!result.isEmpty()) state = "pending";
                else if (layer.hasIngredients()) state = "waiting";
                else state = "empty";
                entry.putString("State", state);
                entry.putInt("Progress", locked ? layer.progress() : 0);
                entry.putInt("Duration", locked ? layer.duration() : 0);
                JadeData.writeResult(entry, player, result, accessor);
                layers.add(entry);
            }
            tag.put("Layers", layers);
            serverData.put(JadeData.ROOT, tag);
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Layers", Tag.TAG_LIST)) return;
            int water = Math.max(0, data.getInt("Water")), waterMax = Math.max(1, data.getInt("WaterMax"));
            int waterPct = Math.clamp(Math.round(100F * Math.min(water, waterMax) / waterMax), 0, 100);
            int status = data.getInt("WaterStatus");

            tooltip.add(Component.translatable("gui.cantonesedelight.steamer.water_level", waterPct));
            if (status != 0) {
                var helper = IElementHelper.get();
                tooltip.append(helper.spacer(6, 0));
                tooltip.append(helper.text(Component.translatable(status > 0
                    ? "gui.cantonesedelight.steamer.sufficient" : "gui.cantonesedelight.steamer.insufficient")
                    .withStyle(status > 0 ? ChatFormatting.GREEN : ChatFormatting.RED)));
            }
            tooltip.add(Component.translatable("jade.cantonesedelight.heat", Component.translatable(data.getBoolean("Heated")
                ? "jade.cantonesedelight.heat.external" : "jade.cantonesedelight.heat.none")));

            var layers = data.getList("Layers", Tag.TAG_COMPOUND);
            for (int i = 0; i < layers.size(); i++) {
                if (!(layers.get(i) instanceof CompoundTag entry)) continue;
                int tier = i + 1;
                switch (entry.getString("State")) {
                    case "cooking" -> {
                        int p = Math.max(0, entry.getInt("Progress")), d = Math.max(0, entry.getInt("Duration"));
                        int elapsed = Math.min(p, d);
                        tooltip.add(Component.translatable("jade.cantonesedelight.steamer.tier.cooking",
                            tier, JadeData.percent(elapsed, d), JadeData.secondsLeft(d - elapsed)));
                        if (d > 0) JadeData.addProgress(tooltip, (float) elapsed / (float) d);
                        JadeData.addResult(tooltip, accessor, entry);
                    }
                    case "done" -> {
                        tooltip.add(Component.translatable("jade.cantonesedelight.steamer.tier.done", tier).withStyle(ChatFormatting.GREEN));
                        JadeData.addResult(tooltip, accessor, entry);
                    }
                    case "pending" -> {
                        tooltip.add(Component.translatable("jade.cantonesedelight.steamer.tier.pending", tier));
                        JadeData.addResult(tooltip, accessor, entry);
                    }
                    case "waiting" -> tooltip.add(Component.translatable("jade.cantonesedelight.steamer.tier.waiting", tier));
                    default -> tooltip.add(Component.translatable("jade.cantonesedelight.steamer.tier.empty", tier));
                }
            }
        }
    }
}
