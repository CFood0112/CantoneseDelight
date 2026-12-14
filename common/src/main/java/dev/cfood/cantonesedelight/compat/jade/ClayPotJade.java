package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.ClayPotBlock;
import dev.cfood.cantonesedelight.block.entity.ClayPotBlockEntity;
import dev.cfood.cantonesedelight.registry.ModItems;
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

/** Clay Pot: stage, progress, water, remaining servings, crispy rice flag and the hidden dish name. */
final class ClayPotJade {
    private ClayPotJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "clay_pot");

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof ClayPotBlockEntity pot)) return;
            var tag = new CompoundTag();
            tag.putString("Stage", pot.stage().name());
            tag.putInt("Progress", pot.progress());
            tag.putInt("Duration", pot.duration());
            tag.putInt("Water", pot.water());
            tag.putInt("Servings", pot.servings());
            tag.putBoolean("Crispy", pot.crispy());
            var result = pot.displayResult();
            // Once the last serving is taken, the pot holds only the crispy rice crust; show that as the output.
            if (result.isEmpty() && pot.stage() == ClayPotBlock.Stage.CRISPY_RICE_READY) {
                result = new ItemStack(ModItems.CRISPY_RICE.get());
            }
            JadeData.writeResult(tag, JadeData.viewer(accessor), result, accessor);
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
            int progress = data.getInt("Progress"), duration = data.getInt("Duration");
            int servings = data.getInt("Servings");

            JadeData.addResult(tooltip, accessor, data);
            tooltip.add(Component.translatable("jade.cantonesedelight.clay_pot.phase", phaseName(stage)));
            if (("COOKING".equals(stage) || "PAUSED".equals(stage)) && duration > 0) {
                int elapsed = Math.clamp(progress, 0, duration);
                tooltip.add(Component.translatable("jade.cantonesedelight.clay_pot.progress",
                    JadeData.percent(elapsed, duration), JadeData.secondsLeft(duration - elapsed)));
                JadeData.addProgress(tooltip, (float) elapsed / (float) duration);
            }
            if (servings > 0) tooltip.add(Component.translatable("jade.cantonesedelight.clay_pot.servings", servings));
            if (!"IDLE".equals(stage)) {
                tooltip.add(Component.translatable("jade.cantonesedelight.clay_pot.crispy",
                    Component.translatable(data.getBoolean("Crispy") ? "jade.cantonesedelight.yes" : "jade.cantonesedelight.no")));
            }
            tooltip.add(Component.translatable("jade.cantonesedelight.clay_pot.water", data.getInt("Water")));
        }

        private static Component phaseName(String stage) {
            return Component.translatable(switch (stage) {
                case "COOKING" -> "jade.cantonesedelight.clay_pot.phase.cooking";
                case "PAUSED" -> "jade.cantonesedelight.clay_pot.phase.paused";
                case "READY" -> "jade.cantonesedelight.clay_pot.phase.ready";
                case "CRISPY_RICE_READY" -> "jade.cantonesedelight.clay_pot.phase.crispy_ready";
                default -> "jade.cantonesedelight.clay_pot.phase.idle";
            });
        }
    }
}
