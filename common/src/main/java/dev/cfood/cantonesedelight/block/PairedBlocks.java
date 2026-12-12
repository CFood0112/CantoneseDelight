package dev.cfood.cantonesedelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;

/** All supported pairs share x/z. Inspect only the loaded chunk and queue only damaged upper cells. */
public final class PairedBlocks {
    private static boolean proxy(BlockState s){
        return (s.getBlock() instanceof RoastingOvenBlock||s.getBlock() instanceof DelightCropBlock||s.getBlock() instanceof WildCropBlock)&&PlantHalves.upper(s);
    }
    private static boolean owned(BlockState upper,BlockState lower){
        return PlantHalves.lowerOf(upper,lower)&&(upper.getBlock() instanceof RoastingOvenBlock||PlantHalves.needsUpper(lower));
    }
    public static BlockPos owner(Level level,BlockPos pos){
        var upper=level.getBlockState(pos);
        return proxy(upper)&&owned(upper,level.getBlockState(pos.below()))?pos.below():pos;
    }
    public static void checkChunk(Level level,LevelChunk chunk){
        chunk.findBlocks(PairedBlocks::proxy,(pos,s)->{
            if(!owned(s,chunk.getBlockState(pos.below())))level.scheduleTick(pos,s.getBlock(),1);
        });
    }
    static void verifyUpper(Level level,BlockPos pos,BlockState state){
        if(proxy(state)&&!owned(state,level.getBlockState(pos.below())))level.removeBlock(pos,false);
    }
    private PairedBlocks(){}
}
