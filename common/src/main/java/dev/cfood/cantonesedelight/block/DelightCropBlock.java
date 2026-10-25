package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class DelightCropBlock extends CropBlock {
    public final CropKind kind;
    public DelightCropBlock(CropKind kind, Properties properties) { super(properties); this.kind=kind; }
    @Override public MapCodec<DelightCropBlock> codec() { return simpleCodec(p -> new DelightCropBlock(kind,p)); }
    @Override protected ItemLike getBaseSeedId() { return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cantonesedelight",kind.id)); }

    public static boolean hasWater(LevelReader level, BlockPos pos) {
        var soil=level.getBlockState(pos.below());
        if(soil.hasProperty(FarmBlock.MOISTURE)&&soil.getValue(FarmBlock.MOISTURE)>0)return true;
        for(var water:BlockPos.betweenClosed(pos.offset(-4,-1,-4),pos.offset(4,0,4)))
            if(level.hasChunkAt(water)&&level.getFluidState(water).is(FluidTags.WATER))return true;
        return false;
    }
    private boolean canGrow(LevelReader level,BlockPos pos) { return kind!=CropKind.WATER_SPINACH||hasWater(level,pos); }
    @Override protected boolean mayPlaceOn(BlockState soil,BlockGetter level,BlockPos pos) {
        return super.mayPlaceOn(soil,level,pos)||(kind==CropKind.WATER_SPINACH&&soil.is(Blocks.DIRT));
    }
    @Override public void randomTick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random) {
        if(canGrow(level,pos))super.randomTick(state,level,pos,random);
    }
    @Override public boolean isValidBonemealTarget(LevelReader level,BlockPos pos,BlockState state) {
        return canGrow(level,pos)&&super.isValidBonemealTarget(level,pos,state);
    }
    @Override public void performBonemeal(ServerLevel level,RandomSource random,BlockPos pos,BlockState state) {
        if(canGrow(level,pos))super.performBonemeal(level,random,pos,state);
    }
    @Override public void growCrops(Level level,BlockPos pos,BlockState state) {
        if(canGrow(level,pos))super.growCrops(level,pos,state);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
        boolean knife=held.is(TagKey.create(Registries.ITEM,ResourceLocation.parse("c:tools/knife")));
        boolean cut=knife&&(kind==CropKind.SCALLION||kind==CropKind.WATER_SPINACH);
        if(isMaxAge(state)&&cut){
            harvest(state,level,pos,player,hand,cut);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if(kind==CropKind.BELL_PEPPER&&!held.isEmpty())return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit) {
        if(kind==CropKind.BELL_PEPPER&&isMaxAge(state)&&player.getMainHandItem().isEmpty()){
            harvest(state,level,pos,player,InteractionHand.MAIN_HAND,false);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
    private void harvest(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,boolean cut) {
        if(level.isClientSide)return;
        // Server replaces mature state before yielding items, so a repeated packet sees an immature plant.
        level.setBlock(pos,getStateForAge(cut?3:4),Block.UPDATE_ALL);
        popResource(level,pos,new ItemStack(getBaseSeedId(),2));
        if(cut)player.getItemInHand(hand).hurtAndBreak(1,player,LivingEntity.getSlotForHand(hand));
        level.playSound(null,pos,SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,SoundSource.BLOCKS,1,1);
        level.gameEvent(player,GameEvent.BLOCK_CHANGE,pos);
    }
}
