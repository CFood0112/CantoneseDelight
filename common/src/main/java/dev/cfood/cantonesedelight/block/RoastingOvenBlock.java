package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;

public final class RoastingOvenBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT=BlockStateProperties.LIT;
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    public RoastingOvenBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(LIT,false).setValue(FACING,net.minecraft.core.Direction.NORTH));}
    @Override public MapCodec<RoastingOvenBlock> codec(){return simpleCodec(RoastingOvenBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LIT,FACING);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext context){return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite());}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new RoastingOvenBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.ROASTING_OVEN.get(),RoastingOvenBlockEntity::tick);}
    private InteractionResult open(Level level,BlockPos pos,Player player){
        if(!level.isClientSide&&player instanceof ServerPlayer sp&&level.getBlockEntity(pos) instanceof RoastingOvenBlockEntity oven)dev.architectury.registry.menu.MenuRegistry.openMenu(sp,oven);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){open(level,pos,player);return ItemInteractionResult.sidedSuccess(level.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return open(level,pos,player);}
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof RoastingOvenBlockEntity oven)oven.dropContents();
        super.onRemove(state,level,pos,replacement,moving);
    }
}
