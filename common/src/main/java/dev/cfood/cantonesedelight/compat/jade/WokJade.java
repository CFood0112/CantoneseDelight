package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import dev.cfood.cantonesedelight.block.entity.WokHeat;
import dev.cfood.cantonesedelight.block.entity.WokParameters;
import dev.cfood.cantonesedelight.block.entity.WokRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Wok: oil reserve, phase, stir/wait reminders, burn warning, self-heating state and the hidden dish name. */
final class WokJade {
    private WokJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "wok");
    private static final int MAX_INGREDIENT_ICONS = 8;

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof WokBlockEntity wok)) return;
            var level = accessor.getLevel();
            var server = level.getServer();
            var parameters = server == null ? WokParameters.RELEASE
                : WokRuntime.setup(server).map(WokRuntime.Setup::parameters).orElse(WokParameters.RELEASE);
            var tag = new CompoundTag();
            // WokHeat.present only reports a lit block underneath; heated() also covers Fire Aspect self-ignition.
            boolean external = WokHeat.present(level, accessor.getPosition());
            tag.putString("Phase", wok.phase().serializedName());
            tag.putLong("Elapsed", wok.phaseElapsedTicks());
            tag.putLong("Duration", wok.phaseDurationTicks());
            tag.putBoolean("Stirred2", wok.stageTwoStirred());
            tag.putInt("Heat", external ? 1 : wok.heated() ? 2 : 0);
            // oilForDrop() is the whole reserve, including the charge escrowed by an active batch.
            tag.putInt("Oil", wok.oilForDrop());
            tag.putInt("OilMax", parameters.maxOilCharges());
            tag.putInt("BatchOil", parameters.chargesPerBatch());
            JadeData.writeStacks(tag, "Ingredients", wok.ingredients(), accessor);
            JadeData.writeResult(tag, JadeData.viewer(accessor), wok.displayResult(), accessor);
            serverData.put(JadeData.ROOT, tag);
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Phase", Tag.TAG_STRING)) return;
            String phase = data.getString("Phase");
            long elapsed = data.getLong("Elapsed"), duration = data.getLong("Duration");
            int heat = data.getInt("Heat");
            int oil = data.getInt("Oil"), oilMax = data.getInt("OilMax");
            var ingredients = JadeData.readStacks(accessor, data, "Ingredients");

            JadeData.addResult(tooltip, accessor, data);
            tooltip.add(Component.translatable("jade.cantonesedelight.wok.phase", phaseName(phase)));
            switch (phase) {
                case "stage_1" -> {
                    if (elapsed >= duration) tooltip.add(Component.translatable("jade.cantonesedelight.wok.stir_now"));
                    else tooltip.add(Component.translatable("jade.cantonesedelight.wok.searing", JadeData.secondsLeft(duration - elapsed)));
                    addPhaseBar(tooltip, elapsed, duration);
                }
                case "stage_2" -> {
                    if (!data.getBoolean("Stirred2")) {
                        tooltip.add(Component.translatable("jade.cantonesedelight.wok.stir_stage_two"));
                    } else {
                        tooltip.add(Component.translatable("jade.cantonesedelight.wok.stir_frying", JadeData.secondsLeft(duration - elapsed)));
                        addPhaseBar(tooltip, elapsed, duration);
                    }
                }
                case "done" -> {
                    tooltip.add(Component.translatable("jade.cantonesedelight.wok.done", JadeData.secondsLeft(duration - elapsed)).withStyle(ChatFormatting.GREEN));
                    addPhaseBar(tooltip, elapsed, duration);
                }
                case "overcooking" -> {
                    tooltip.add(Component.translatable("jade.cantonesedelight.wok.burn_warning", JadeData.secondsLeft(duration - elapsed)).withStyle(ChatFormatting.RED));
                    addPhaseBar(tooltip, elapsed, duration);
                }
                case "burnt" -> { }
                default -> { // idle: only warn about what still blocks the batch
                    if (!ingredients.isEmpty()) {
                        if (heat == 0) tooltip.add(Component.translatable("message.cantonesedelight.wok.no_heat"));
                        else if (oil < data.getInt("BatchOil")) tooltip.add(Component.translatable("jade.cantonesedelight.wok.need_oil", data.getInt("BatchOil")));
                    }
                }
            }
            tooltip.add(Component.translatable("jade.cantonesedelight.heat", Component.translatable(switch (heat) {
                case 1 -> "jade.cantonesedelight.heat.external";
                case 2 -> "jade.cantonesedelight.heat.self";
                default -> "jade.cantonesedelight.heat.none";
            })));
            tooltip.add(Component.translatable("jade.cantonesedelight.wok.oil", oil, oilMax));
            if (!ingredients.isEmpty()) {
                tooltip.add(Component.translatable("jade.cantonesedelight.ingredients"));
                JadeData.appendItems(tooltip, ingredients, MAX_INGREDIENT_ICONS);
            }
        }

        private static void addPhaseBar(ITooltip tooltip, long elapsed, long duration) {
            if (duration > 0) JadeData.addProgress(tooltip, (float) Math.clamp(elapsed, 0L, duration) / (float) duration);
        }

        private static Component phaseName(String phase) {
            return Component.translatable(switch (phase) {
                case "stage_1" -> "jade.cantonesedelight.wok.phase.stage_1";
                case "stage_2" -> "jade.cantonesedelight.wok.phase.stage_2";
                case "done" -> "jade.cantonesedelight.wok.phase.done";
                case "overcooking" -> "jade.cantonesedelight.wok.phase.overcooking";
                case "burnt" -> "jade.cantonesedelight.wok.phase.burnt";
                default -> "jade.cantonesedelight.wok.phase.idle";
            });
        }
    }
}
