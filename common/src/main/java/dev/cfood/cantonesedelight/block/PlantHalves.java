package dev.cfood.cantonesedelight.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** The lower cell owns growth and loot; the upper cell is an interaction proxy. */
public final class PlantHalves {
    public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
    private PlantHalves() {}
    public static boolean upper(BlockState s){return s.hasProperty(HALF)&&s.getValue(HALF)==DoubleBlockHalf.UPPER;}
    public static boolean needsUpper(BlockState s){
        if(s.getBlock() instanceof DelightCropBlock c)return PlantGeometry.tall(c.kind,s.getValue(CropBlock.AGE));
        if(s.getBlock() instanceof WildCropBlock c)return PlantGeometry.tall(c.kind,8);
        return false;
    }
    public static boolean lowerOf(BlockState s,BlockState other){return other.is(s.getBlock())&&!upper(other);}
    public static boolean upperOf(BlockState s,BlockState other){return other.is(s.getBlock())&&upper(other);}
    public static boolean room(LevelReader level,BlockPos pos,BlockState state){
        if(!needsUpper(state))return true;
        if(pos.getY()+1>=level.getMaxBuildHeight())return false;
        var above=level.getBlockState(pos.above());
        return above.isAir()||upperOf(state,above);
    }
    public static boolean sync(Level level,BlockPos pos,BlockState state){
        if(upper(state)||!level.getBlockState(pos).is(state.getBlock()))return false;
        if(level.isClientSide)return room(level,pos,state);
        var above=level.getBlockState(pos.above());
        if(needsUpper(state)){
            if(!room(level,pos,state))return false; // Never overwrite a block/fluid in a legacy save.
            var desired=state.setValue(HALF,DoubleBlockHalf.UPPER);
            if(above!=desired)level.setBlock(pos.above(),desired,Block.UPDATE_ALL);
        }else if(upperOf(state,above))level.removeBlock(pos.above(),false);
        return true;
    }
    public static void removed(BlockState state,Level level,BlockPos pos,BlockState replacement){
        if(level.isClientSide||state.is(replacement.getBlock()))return;
        if(upper(state)){
            var below=level.getBlockState(pos.below());
            if(lowerOf(state,below)&&needsUpper(below))level.destroyBlock(pos.below(),true);
        }else if(upperOf(state,level.getBlockState(pos.above())))level.removeBlock(pos.above(),false);
    }
}
