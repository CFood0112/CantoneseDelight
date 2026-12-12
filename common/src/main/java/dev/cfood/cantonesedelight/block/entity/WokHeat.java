package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Wok's directly-below heat query; never requests an unloaded chunk. */
public final class WokHeat {
    private static final TagKey<Block> FD_HEAT = TagKey.create(Registries.BLOCK, ResourceLocation.parse("farmersdelight:heat_sources"));
    public static boolean present(Level level, BlockPos pos) {
        var below = pos.below();
        if (!LoadedChunks.contains(level,below)) return false;
        var state = level.getBlockState(below);
        return (state.is(BlockTags.CAMPFIRES) || state.is(FD_HEAT))
            && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT));
    }
    private WokHeat() {}
}
