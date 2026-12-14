package dev.cfood.cantonesedelight.compat.jade;

import dev.cfood.cantonesedelight.block.HangingCantoneseSausageBlock;
import dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Hanging Cantonese Sausage: drying progress, visual AGE stage and whether weather/water is pausing it. */
final class HangingSausageJade {
    private HangingSausageJade() {}
    static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("cantonesedelight", "hanging_sausage");

    static final class Server implements IServerDataProvider<BlockAccessor> {
        static final Server INSTANCE = new Server();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendServerData(CompoundTag serverData, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof HangingCantoneseSausageBlockEntity sausage)) return;
            var level = accessor.getLevel();
            var state = accessor.getBlockState();
            var tag = new CompoundTag();
            int age = state.hasProperty(HangingCantoneseSausageBlock.AGE) ? state.getValue(HangingCantoneseSausageBlock.AGE) : 0;
            tag.putInt("Drying", Math.clamp(sausage.dryingTicks(), 0, HangingCantoneseSausageBlockEntity.DRYING_TICKS));
            tag.putInt("Total", HangingCantoneseSausageBlockEntity.DRYING_TICKS);
            tag.putInt("Age", age);
            // Mirrors the block entity's own pause conditions: age 3 is finished, then water, then rain/thunder.
            boolean water = (state.hasProperty(HangingCantoneseSausageBlock.WATERLOGGED) && state.getValue(HangingCantoneseSausageBlock.WATERLOGGED))
                || level.getFluidState(accessor.getPosition()).is(FluidTags.WATER);
            boolean rain = level.getLevelData().isRaining() || level.getLevelData().isThundering();
            tag.putString("Status", age >= 3 ? "done" : water ? "water" : rain ? "rain" : "drying");
            serverData.put(JadeData.ROOT, tag);
        }
    }

    static final class Client implements IComponentProvider<BlockAccessor> {
        static final Client INSTANCE = new Client();
        @Override public ResourceLocation getUid() { return UID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var data = accessor.getServerData().getCompound(JadeData.ROOT);
            if (!data.contains("Drying", Tag.TAG_INT)) return;
            int drying = Math.max(0, data.getInt("Drying")), total = Math.max(1, data.getInt("Total"));
            int age = Math.clamp(data.getInt("Age"), 0, 3);
            String status = data.getString("Status");
            int shown = Math.min(drying, total);

            tooltip.add(Component.translatable("jade.cantonesedelight.sausage.progress", shown, total));
            JadeData.addProgress(tooltip, (float) shown / (float) total);
            tooltip.add(Component.translatable("jade.cantonesedelight.sausage.age", age));
            var statusText = Component.translatable(switch (status) {
                case "done" -> "jade.cantonesedelight.sausage.status.done";
                case "rain" -> "jade.cantonesedelight.sausage.status.rain";
                case "water" -> "jade.cantonesedelight.sausage.status.water";
                default -> "jade.cantonesedelight.sausage.status.drying";
            });
            if ("done".equals(status)) statusText = statusText.withStyle(ChatFormatting.GREEN);
            else if (!"drying".equals(status)) statusText = statusText.withStyle(ChatFormatting.GOLD);
            tooltip.add(Component.translatable("jade.cantonesedelight.sausage.status", statusText));
        }
    }
}
