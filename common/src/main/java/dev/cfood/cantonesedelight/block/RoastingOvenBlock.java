package dev.cfood.cantonesedelight.block;

import net.minecraft.core.particles.ParticleTypes;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import java.util.List;

/** One two-block appliance: only the lower half owns inventory and ticks. */
public final class RoastingOvenBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT=BlockStateProperties.LIT;
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
    public RoastingOvenBlock(Properties properties){
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT,false).setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER));
    }
    @Override public MapCodec<RoastingOvenBlock> codec(){return simpleCodec(RoastingOvenBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LIT,FACING,HALF);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        var level=context.getLevel();var pos=context.getClickedPos();
        if(pos.getY()>=level.getMaxBuildHeight()-1||!level.getBlockState(pos.above()).canBeReplaced(context))return null;
        var state=defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());
        var collision=context.getPlayer()==null?CollisionContext.empty():CollisionContext.of(context.getPlayer());
        return level.isUnobstructed(state.setValue(HALF,DoubleBlockHalf.UPPER),pos.above(),collision)?state:null;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(!level.isClientSide&&state.getValue(HALF)==DoubleBlockHalf.LOWER)
            level.setBlock(pos.above(),state.setValue(HALF,DoubleBlockHalf.UPPER),Block.UPDATE_ALL);
    }
    public static BlockPos lowerPosition(BlockPos pos,BlockState state){return state.getValue(HALF)==DoubleBlockHalf.UPPER?pos.below():pos;}
    private boolean lower(BlockState state){return state.is(this)&&state.getValue(HALF)==DoubleBlockHalf.LOWER;}
    private boolean upper(BlockState state){return state.is(this)&&state.getValue(HALF)==DoubleBlockHalf.UPPER;}
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos){
        if(state.getValue(HALF)==DoubleBlockHalf.UPPER&&direction==Direction.DOWN){
            if(!lower(neighbor))return Blocks.AIR.defaultBlockState();
            return state.setValue(FACING,neighbor.getValue(FACING)).setValue(LIT,neighbor.getValue(LIT));
        }
        // Lower halves in older saves keep their inventory until a safe upper cell is available.
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    /** Repairs legacy single-block ovens without overwriting blocks or consuming fuel. */
    public static boolean ensureStructure(Level level,BlockPos pos,BlockState state){
        if(state.getValue(HALF)!=DoubleBlockHalf.LOWER)return false;
        var above=pos.above();var other=level.getBlockState(above);
        if(above.getY()>=level.getMaxBuildHeight())return false;
        var desired=state.setValue(HALF,DoubleBlockHalf.UPPER);
        if(other.is(state.getBlock())&&other.getValue(HALF)==DoubleBlockHalf.UPPER){
            if(other!=desired)level.setBlock(above,desired,Block.UPDATE_ALL);
            return true;
        }
        // Command-created and legacy ovens also respect living entities in the upper cell.
        if(other.canBeReplaced()&&level.isUnobstructed(desired,above,CollisionContext.empty()))
            return level.setBlock(above,desired,Block.UPDATE_ALL);
        return false;
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){
        super.onPlace(s,l,p,old,moving);if(!l.isClientSide&&upper(s)&&!old.is(this))l.scheduleTick(p,this,1);
    }
    @Override protected void tick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource r){PairedBlocks.verifyUpper(l,p,s);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return Shapes.block();}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return state.getValue(HALF)==DoubleBlockHalf.LOWER?new RoastingOvenBlockEntity(pos,state):null;}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide||state.getValue(HALF)==DoubleBlockHalf.UPPER?null:createTickerHelper(type,ModBlockEntities.ROASTING_OVEN.get(),RoastingOvenBlockEntity::tick);
    }
    private InteractionResult open(BlockState state,Level level,BlockPos pos,Player player){
        var root=lowerPosition(pos,state);
        if(!level.isClientSide&&player instanceof ServerPlayer sp&&level.getBlockEntity(root) instanceof RoastingOvenBlockEntity oven)
            dev.architectury.registry.menu.MenuRegistry.openMenu(sp,oven);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){open(state,level,pos,player);return ItemInteractionResult.sidedSuccess(level.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return open(state,level,pos,player);}
    @Override protected void onExplosionHit(BlockState s,Level level,BlockPos pos,Explosion explosion,java.util.function.BiConsumer<ItemStack,BlockPos> drops){
        var owner=PairedBlocks.owner(level,pos);
        if(!owner.equals(pos))level.getBlockState(owner).onExplosionHit(level,owner,explosion,drops);
        else super.onExplosionHit(s,level,pos,explosion,drops);
    }
    @Override protected List<ItemStack> getDrops(BlockState state,LootParams.Builder builder){
        return state.getValue(HALF)==DoubleBlockHalf.UPPER?List.of():super.getDrops(state,builder);
    }
    @Override public BlockState playerWillDestroy(Level level,BlockPos pos,BlockState state,Player player){
        // Removing the lower cell directly avoids spawning a machine item for creative upper-half breaks.
        if(!level.isClientSide&&player.isCreative()&&state.getValue(HALF)==DoubleBlockHalf.UPPER&&lower(level.getBlockState(pos.below())))
            level.removeBlock(pos.below(),false);
        return super.playerWillDestroy(level,pos,state,player);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide){
            if(state.getValue(HALF)==DoubleBlockHalf.LOWER){
                if(level.getBlockEntity(pos) instanceof RoastingOvenBlockEntity oven)oven.dropContents();
                if(upper(level.getBlockState(pos.above())))level.removeBlock(pos.above(),false);
            }else if(lower(level.getBlockState(pos.below())))level.destroyBlock(pos.below(),true);
        }
        super.onRemove(state,level,pos,replacement,moving);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(lowerPosition(pos, state)) instanceof RoastingOvenBlockEntity machine
            ? machine.comparatorOutput() : 0;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!state.getValue(LIT) || state.getValue(HALF) != DoubleBlockHalf.LOWER) return;
        var facing = state.getValue(FACING);
        int dx = facing.getStepX(), dz = facing.getStepZ();
        double x = pos.getX()+.5, z = pos.getZ()+.5;
        double across = random.triangle(0,.24);
        level.addParticle(random.nextInt(4)==0 ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME,
            x+.44*dx+across*dz,pos.getY()+.14,z+.44*dz-across*dx,dx*.008,.012,dz*.008);
        if (random.nextBoolean())
            level.addParticle(ParticleTypes.SMOKE,x-.12*dx,pos.getY()+2.01,z-.12*dz,0,.032,0);
    }
}
