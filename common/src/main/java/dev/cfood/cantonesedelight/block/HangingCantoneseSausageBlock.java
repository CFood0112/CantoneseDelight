package dev.cfood.cantonesedelight.block;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.world.LoadedChunks;
import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** One raw sausage hung from a supporting underside; AGE is visual, not the saved clock. */
public final class HangingCantoneseSausageBlock extends FacingKitchenBlock implements SimpleWaterloggedBlock {
    public static final IntegerProperty AGE=BlockStateProperties.AGE_3;
    public static final BooleanProperty WATERLOGGED=BlockStateProperties.WATERLOGGED;
    public HangingCantoneseSausageBlock(Properties properties){
        super(properties);registerDefaultState(defaultBlockState().setValue(AGE,0).setValue(WATERLOGGED,false));
    }
    @Override public MapCodec<HangingCantoneseSausageBlock> codec(){return simpleCodec(HangingCantoneseSausageBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(FACING,AGE,WATERLOGGED);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    private static final FacingShape[] OUTLINES = {
        new FacingShape(ModelInteractionShapes.HANGING_CANTONESE_SAUSAGE_0_OUTLINE),
        new FacingShape(ModelInteractionShapes.HANGING_CANTONESE_SAUSAGE_1_OUTLINE),
        new FacingShape(ModelInteractionShapes.HANGING_CANTONESE_SAUSAGE_2_OUTLINE),
        new FacingShape(ModelInteractionShapes.HANGING_CANTONESE_SAUSAGE_3_OUTLINE)
    };
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){
        return OUTLINES[state.getValue(AGE)].get(state);
    }
    @Override public net.minecraft.world.item.ItemStack getCloneItemStack(LevelReader level,BlockPos pos,BlockState state){return new net.minecraft.world.item.ItemStack(state.getValue(AGE)==3?ModItems.CANTONESE_SAUSAGE.get():ModItems.RAW_CANTONESE_SAUSAGE.get());}
    @Override protected boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){return LoadedChunks.contains(level,pos.above())&&Block.canSupportCenter(level,pos.above(),Direction.DOWN);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){
        if(context.getClickedFace()!=Direction.DOWN||context.getLevel().getFluidState(context.getClickedPos()).is(net.minecraft.tags.FluidTags.WATER))return null;
        var state=super.getStateForPlacement(context);
        return state.canSurvive(context.getLevel(),context.getClickedPos())?state:null;
    }
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos){
        if(state.getValue(WATERLOGGED))level.scheduleTick(pos,Fluids.WATER,Fluids.WATER.getTickDelay(level));
        if(direction==Direction.UP&&!state.canSurvive(level,pos))return state.getFluidState().createLegacyBlock();
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    @Override protected FluidState getFluidState(BlockState state){return state.getValue(WATERLOGGED)?Fluids.WATER.getSource(false):super.getFluidState(state);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new HangingCantoneseSausageBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.HANGING_SAUSAGE.get(),HangingCantoneseSausageBlockEntity::tick);
    }
    @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                                        BlockEntity blockEntity, net.minecraft.world.item.ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (state.getValue(AGE) == 3) CookeryCompletion.award(player, "sausage_master", "has_sausage");
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(state.getValue(AGE)!=3||player.isSpectator())return InteractionResult.PASS;
        if(level instanceof net.minecraft.server.level.ServerLevel server && level.getBlockState(pos).is(this)
                && level.destroyBlock(pos,true,player)) {
            CookeryCompletion.award(player, "sausage_master", "has_sausage");
            server.sendParticles(new net.minecraft.core.particles.ItemParticleOption(
                net.minecraft.core.particles.ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(ModItems.CANTONESE_SAUSAGE.get())),
                pos.getX()+.5,pos.getY()+.52,pos.getZ()+.5,3,.05,.05,.05,.015);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
