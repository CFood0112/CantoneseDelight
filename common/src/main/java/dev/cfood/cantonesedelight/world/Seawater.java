package dev.cfood.cantonesedelight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;

public final class Seawater {
    private Seawater() {}
    public static boolean canCollect(Level level, BlockPos pos) {
        return LoadedChunks.contains(level,pos) && level.getFluidState(pos).isSource()
            && level.getFluidState(pos).is(FluidTags.WATER) && level.getBiome(pos).is(BiomeTags.IS_OCEAN);
    }
}
