package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import java.util.List;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Server world interaction only; no menu, renderer or inventory automation. */
public final class WokBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape WOK_OUTLINE_EW = Block.box(1.4882, 0, 0, 14.5118, 3.18, 16);
    private static final VoxelShape WOK_EW = Shapes.or(
        Block.box(3.7657, 0, 3.7657, 12.2343, 1, 12.2343),
        Block.box(2.4358, 1, 2.4358, 13.5642, 2, 13.5642),
        Block.box(1.4882, 2, 0, 14.5118, 3, 16),
        Block.box(1.4882, 3, 0, 14.5118, 3.18, 16)
    ).optimize();

    public WokBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }
    @Override public MapCodec<WokBlock> codec() { return simpleCodec(WokBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING, rotation.rotate(state.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) { return state.rotate(mirror.getRotation(state.getValue(FACING))); }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? WOK_OUTLINE_EW : ModelInteractionShapes.WOK_OUTLINE;
    }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? WOK_EW : ModelInteractionShapes.WOK;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WokBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.WOK.get(),WokBlockEntity::tick);}
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!level.isClientSide&&level.getBlockEntity(pos) instanceof WokBlockEntity wok)wok.interact(player,hand);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide&&level.getBlockEntity(pos) instanceof WokBlockEntity wok)wok.interact(player,InteractionHand.MAIN_HAND);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!state.is(next.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof WokBlockEntity wok)wok.releaseOnRemoval();
        super.onRemove(state,level,pos,next,moving);
    }
    @Override protected List<ItemStack> getDrops(BlockState state,LootParams.Builder builder){
        var drops=super.getDrops(state,builder);
        if(builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof WokBlockEntity wok&&wok.oilForDrop()>0){
            for(var stack:drops)if(stack.is(asItem())){var tag=new CompoundTag();tag.putInt("WokOilCharges",wok.oilForDrop());stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));}
        }
        return drops;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(!level.isClientSide&&level.getBlockEntity(pos) instanceof WokBlockEntity wok)wok.restorePlacedOil(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("WokOilCharges"));
    }
}
