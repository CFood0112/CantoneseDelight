package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.WokBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import dev.cfood.cantonesedelight.world.LoadedChunks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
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
    public static final BooleanProperty LEFT_FOLDED = BooleanProperty.create("left_folded");
    public static final BooleanProperty RIGHT_FOLDED = BooleanProperty.create("right_folded");
    private static final VoxelShape WOK_OUTLINE_EW = quarterTurn(ModelInteractionShapes.WOK_OUTLINE);
    private static final VoxelShape WOK_EW = quarterTurn(ModelInteractionShapes.WOK);

    private static VoxelShape quarterTurn(VoxelShape shape) {
        VoxelShape rotated = Shapes.empty();
        for (var box : shape.toAabbs()) {
            rotated = Shapes.or(rotated, Shapes.box(1 - box.maxZ, box.minY, box.minX,
                    1 - box.minZ, box.maxY, box.maxX));
        }
        return rotated.optimize();
    }

    public WokBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(LEFT_FOLDED, false).setValue(RIGHT_FOLDED, false));
    }
    @Override public MapCodec<WokBlock> codec() { return simpleCodec(WokBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LEFT_FOLDED, RIGHT_FOLDED); }

    // Fold only when the neighboring block actually presents a sturdy face obstructing the 1px handle overhang.
    private static BlockState adjustHandle(BlockState state, Direction side, BlockState neighbor,
                                           BlockGetter level, BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);
        if (side.getAxis() == facing.getAxis() || !side.getAxis().isHorizontal()) return state;
        var property = side == facing.getCounterClockWise() ? LEFT_FOLDED : RIGHT_FOLDED;
        return state.setValue(property, neighbor.isFaceSturdy(level, neighborPos, side.getOpposite()));
    }

    public static BlockState withHandles(BlockState state, Level level, BlockPos pos) {
        Direction left = state.getValue(FACING).getCounterClockWise();
        for (Direction side : new Direction[]{left, left.getOpposite()}) {
            BlockPos next = pos.relative(side);
            if (LoadedChunks.contains(level, next))
                state = adjustHandle(state, side, level.getBlockState(next), level, next);
        }
        return state;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return withHandles(state, context.getLevel(), context.getClickedPos());
    }

    @Override protected BlockState updateShape(BlockState state, Direction side, BlockState neighbor,
                                               LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return adjustHandle(state, side, neighbor, level, neighborPos);
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) return state;
        return state.rotate(mirror.getRotation(state.getValue(FACING)))
                .setValue(LEFT_FOLDED, state.getValue(RIGHT_FOLDED))
                .setValue(RIGHT_FOLDED, state.getValue(LEFT_FOLDED));
    }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? WOK_OUTLINE_EW : ModelInteractionShapes.WOK_OUTLINE;
    }
    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? WOK_EW : ModelInteractionShapes.WOK;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WokBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return createTickerHelper(type,ModBlockEntities.WOK.get(),level.isClientSide?WokBlockEntity::clientTick:WokBlockEntity::tick);}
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
