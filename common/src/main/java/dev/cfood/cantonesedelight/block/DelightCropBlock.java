package dev.cfood.cantonesedelight.block;

import dev.cfood.cantonesedelight.world.LoadedChunks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.*;
import java.util.List;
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
    public DelightCropBlock(CropKind kind, Properties properties) { super(properties); this.kind=kind; registerDefaultState(defaultBlockState().setValue(PlantHalves.HALF,DoubleBlockHalf.LOWER)); }
    @Override public MapCodec<DelightCropBlock> codec() { return simpleCodec(p -> new DelightCropBlock(kind,p)); }
    @Override protected ItemLike getBaseSeedId() { return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cantonesedelight",kind.seedId())); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(PlantHalves.HALF);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return PlantGeometry.shape(kind,getAge(s),PlantHalves.upper(s));}
    @Override protected boolean canSurvive(BlockState s,LevelReader l,BlockPos p){return PlantHalves.upper(s)?PlantHalves.lowerOf(s,l.getBlockState(p.below()))&&PlantHalves.needsUpper(l.getBlockState(p.below())):super.canSurvive(s,l,p);}
    @Override protected boolean isRandomlyTicking(BlockState s){return !PlantHalves.upper(s);}
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){super.onPlace(s,l,p,old,moving);if(!l.isClientSide)l.scheduleTick(p,this,1);}
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(PlantHalves.upper(s))PairedBlocks.verifyUpper(l,p,s);else PlantHalves.sync(l,p,s);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor l,BlockPos p,BlockPos np){
        if(PlantHalves.upper(s)&&d==Direction.DOWN){return PlantHalves.lowerOf(s,neighbor)&&PlantHalves.needsUpper(neighbor)?neighbor.setValue(PlantHalves.HALF,DoubleBlockHalf.UPPER):Blocks.AIR.defaultBlockState();}
        if(!PlantHalves.upper(s)&&d==Direction.UP)l.scheduleTick(p,this,1);
        return super.updateShape(s,d,neighbor,l,p,np);
    }
    @Override protected void onExplosionHit(BlockState s,Level level,BlockPos pos,Explosion explosion,java.util.function.BiConsumer<ItemStack,BlockPos> drops){
        var owner=PairedBlocks.owner(level,pos);
        if(!owner.equals(pos))level.getBlockState(owner).onExplosionHit(level,owner,explosion,drops);
        else super.onExplosionHit(s,level,pos,explosion,drops);
    }
    @Override protected List<ItemStack> getDrops(BlockState s,LootParams.Builder b){return PlantHalves.upper(s)?List.of():super.getDrops(s,b);}
    @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){
        if(!l.isClientSide&&player.isCreative()&&PlantHalves.upper(s)&&PlantHalves.lowerOf(s,l.getBlockState(p.below())))l.removeBlock(p.below(),false);
        return super.playerWillDestroy(l,p,s,player);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){PlantHalves.removed(s,l,p,next);super.onRemove(s,l,p,next,moving);}

    public static boolean hasWater(LevelReader level, BlockPos pos) {
        var soil=level.getBlockState(pos.below());
        if(soil.hasProperty(FarmBlock.MOISTURE)&&soil.getValue(FarmBlock.MOISTURE)>0)return true;
        for(var water:BlockPos.betweenClosed(pos.offset(-4,-1,-4),pos.offset(4,0,4)))
            if(LoadedChunks.contains(level,water)&&level.getFluidState(water).is(FluidTags.WATER))return true;
        return false;
    }
    private boolean canGrow(LevelReader level,BlockPos pos) { return kind!=CropKind.WATER_SPINACH||hasWater(level,pos); }
    @Override protected boolean mayPlaceOn(BlockState soil,BlockGetter level,BlockPos pos) {
        return super.mayPlaceOn(soil,level,pos)||(kind==CropKind.WATER_SPINACH&&soil.is(Blocks.DIRT));
    }
    @Override public void randomTick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random) {
        if(PlantHalves.upper(state))return;
        if(!PlantHalves.sync(level,pos,state)||isMaxAge(state))return;
        if(canGrow(level,pos)&&PlantHalves.room(level,pos,getStateForAge(Math.min(7,getAge(state)+1))))super.randomTick(state,level,pos,random);
        PlantHalves.sync(level,pos,level.getBlockState(pos));
    }
    @Override public boolean isValidBonemealTarget(LevelReader level,BlockPos pos,BlockState state) {
        if(PlantHalves.upper(state)){pos=pos.below();state=level.getBlockState(pos);if(!state.is(this))return false;}
        return !isMaxAge(state)&&canGrow(level,pos)&&super.isValidBonemealTarget(level,pos,state)&&PlantHalves.room(level,pos,getStateForAge(Math.min(7,getAge(state)+1)));
    }
    @Override public void performBonemeal(ServerLevel level,RandomSource random,BlockPos pos,BlockState state) {
        growCrops(level,pos,state);
    }
    @Override public void growCrops(Level level,BlockPos pos,BlockState state) {
        if(PlantHalves.upper(state)){pos=pos.below();state=level.getBlockState(pos);if(!state.is(this))return;}
        if(isMaxAge(state)||!canGrow(level,pos))return;
        int age=Math.min(getMaxAge(),getAge(state)+getBonemealAgeIncrease(level));
        while(age>getAge(state)&&!PlantHalves.room(level,pos,getStateForAge(age)))age--;
        if(age>getAge(state)){level.setBlock(pos,getStateForAge(age),Block.UPDATE_ALL);PlantHalves.sync(level,pos,level.getBlockState(pos));}
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit) {
        if(PlantHalves.upper(state)){pos=pos.below();state=level.getBlockState(pos);if(!state.is(this))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;}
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
        if(PlantHalves.upper(state)){pos=pos.below();state=level.getBlockState(pos);if(!state.is(this))return InteractionResult.PASS;}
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
        PlantHalves.sync(level,pos,level.getBlockState(pos));
        popResource(level,pos,new ItemStack(getBaseSeedId(),2));
        if(cut)player.getItemInHand(hand).hurtAndBreak(1,player,LivingEntity.getSlotForHand(hand));
        level.playSound(null,pos,SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,SoundSource.BLOCKS,1,1);
        level.gameEvent(player,GameEvent.BLOCK_CHANGE,pos);
    }
}
