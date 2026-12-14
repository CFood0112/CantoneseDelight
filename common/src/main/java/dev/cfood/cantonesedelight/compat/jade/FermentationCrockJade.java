package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import java.util.ArrayList;

/** Fermentation Crock: stage, remaining/total time, contents (water shown as a water bottle) and output. */
final class FermentationCrockJade {
    private FermentationCrockJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "fermentation_crock");
    private static final int MAX_CONTENT_ICONS = 8;
    private static final int TICKS_PER_DAY = 24000;

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof FermentationCrockBlockEntity crock)) return;
            var tag = new CompoundTag();
            tag.putString("Stage", crock.stage().name());
            tag.putInt("Remaining", crock.remainingTicks());
            tag.putInt("Duration", crock.duration());
            var contents = new ArrayList<>(crock.ingredients());
            if (crock.waterCharge() > 0) contents.add(PotionContents.createItemStack(Items.POTION, Potions.WATER));
            JadeData.writeStacks(tag, "Inputs", contents, accessor);
            JadeData.writeResult(tag, JadeData.viewer(accessor), crock.pendingResult(), accessor);
            serverData.put(JadeData.ROOT, tag);
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Stage", Tag.TAG_STRING)) return;
            String stage = data.getString("Stage");
            JadeData.addResult(tooltip, accessor, data);
            tooltip.add(Component.translatable("jade.cantonesedelight.crock.phase", phaseName(stage)));
            if ("SEALED".equals(stage)) {
                int remaining = Math.max(0, data.getInt("Remaining")), duration = Math.max(0, data.getInt("Duration"));
                if (duration > 0) {
                    int leftDays = daysLeft(remaining);
                    // Legacy sealed batches can load with a total shorter than the remaining time until the first tick;
                    // keep the displayed total at least the remaining value so the fraction never reads oddly.
                    int totalDays = Math.max(1, Math.max(daysLeft(duration), leftDays));
                    tooltip.add(Component.translatable("jade.cantonesedelight.crock.time", leftDays, totalDays));
                    JadeData.addProgress(tooltip, (float) Math.clamp((long) duration - remaining, 0L, (long) duration) / (float) duration);
                } else if (remaining > 0) {
                    // Legacy sealed batches may load with only the remaining time; the first tick restores the total.
                    tooltip.add(Component.translatable("jade.cantonesedelight.crock.time_remaining", daysLeft(remaining)));
                }
            }
            if (!"READY".equals(stage)) {
                var inputs = JadeData.readStacks(accessor, data, "Inputs");
                if (inputs.isEmpty()) {
                    tooltip.add(Component.translatable("jade.cantonesedelight.contents_empty"));
                } else {
                    tooltip.add(Component.translatable("jade.cantonesedelight.contents"));
                    JadeData.appendItems(tooltip, inputs, MAX_CONTENT_ICONS);
                }
            }
        }

        private static int daysLeft(int ticks) {
            return ticks <= 0 ? 0 : (int) Math.min(Integer.MAX_VALUE, ((long) ticks + TICKS_PER_DAY - 1L) / TICKS_PER_DAY);
        }

        private static Component phaseName(String stage) {
            return Component.translatable(switch (stage) {
                case "SEALED" -> "jade.cantonesedelight.crock.phase.sealed";
                case "READY" -> "jade.cantonesedelight.crock.phase.ready";
                default -> "jade.cantonesedelight.crock.phase.open";
            });
        }
    }
}
