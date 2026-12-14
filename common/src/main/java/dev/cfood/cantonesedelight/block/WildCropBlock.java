package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.*;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class WildCropBlock extends BushBlock {
    public final CropKind kind;
    public WildCropBlock(CropKind kind,Properties properties){super(properties.randomTicks());this.kind=kind;registerDefaultState(defaultBlockState().setValue(PlantHalves.HALF,DoubleBlockHalf.LOWER));}
    @Override public MapCodec<WildCropBlock> codec(){return simpleCodec(p->new WildCropBlock(kind,p));}
    @Override protected boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        if(PlantHalves.upper(state))return PlantHalves.lowerOf(state,level.getBlockState(pos.below()))&&PlantHalves.needsUpper(level.getBlockState(pos.below()));
        return PlantHalves.room(level,pos,state)&&super.canSurvive(state,level,pos)&&(kind!=CropKind.WATER_SPINACH||DelightCropBlock.hasWater(level,pos));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PlantHalves.HALF);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return PlantGeometry.shape(kind,8,PlantHalves.upper(s));}
    @Override protected boolean isRandomlyTicking(BlockState s){return !PlantHalves.upper(s)&&PlantHalves.needsUpper(s);}
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){super.onPlace(s,l,p,old,moving);if(!l.isClientSide)l.scheduleTick(p,this,1);}
    @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){if(PlantHalves.upper(s))PairedBlocks.verifyUpper(l,p,s);else PlantHalves.sync(l,p,s);}
    @Override public void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){tick(s,l,p,r);}
    @Override protected BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor l,BlockPos p,BlockPos np){
        if(PlantHalves.upper(s)&&d==Direction.DOWN)return PlantHalves.lowerOf(s,neighbor)&&PlantHalves.needsUpper(neighbor)?s:Blocks.AIR.defaultBlockState();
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
    @Override public ItemStack getCloneItemStack(LevelReader level,BlockPos pos,BlockState state){
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("cantonesedelight",kind.seedId())));
    }
}
