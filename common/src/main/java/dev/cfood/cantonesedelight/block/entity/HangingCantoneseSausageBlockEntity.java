package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.block.HangingCantoneseSausageBlock;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Dedicated single integer clock: no inventory, GUI, recipes, world-time or offline bookkeeping. */
public final class HangingCantoneseSausageBlockEntity extends BlockEntity {
    public static final int DRYING_TICKS=48000;
    private int dryingTicks;
    public HangingCantoneseSausageBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.HANGING_SAUSAGE.get(),pos,state);}
    public int dryingTicks(){return dryingTicks;}
    public static void tick(Level level,BlockPos pos,BlockState state,HangingCantoneseSausageBlockEntity sausage){
        if(level.isClientSide||state.getValue(HangingCantoneseSausageBlock.AGE)==3)return;
        // Weather flags are global: never check sky visibility, biome precipitation or exposure.
        if(level.getLevelData().isRaining()||level.getLevelData().isThundering()
            ||state.getValue(HangingCantoneseSausageBlock.WATERLOGGED)||level.getFluidState(pos).is(FluidTags.WATER))return;
        if(sausage.dryingTicks<DRYING_TICKS){sausage.dryingTicks++;sausage.setChanged();}
        int age=Math.min(3,sausage.dryingTicks/(DRYING_TICKS/3));
        if(state.getValue(HangingCantoneseSausageBlock.AGE)!=age)
            level.setBlock(pos,state.setValue(HangingCantoneseSausageBlock.AGE,age),3);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("DryingTicks",dryingTicks);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);dryingTicks=Math.clamp(tag.contains("DryingTicks",net.minecraft.nbt.Tag.TAG_INT)?tag.getInt("DryingTicks"):0,getBlockState().getValue(HangingCantoneseSausageBlock.AGE)*(DRYING_TICKS/3),DRYING_TICKS);}
}
