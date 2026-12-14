package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class ManualOilPressBlock extends FacingKitchenBlock {
    public static final BooleanProperty PROCESSING=BooleanProperty.create("processing");
    public ManualOilPressBlock(Properties properties){super(properties);registerDefaultState(defaultBlockState().setValue(PROCESSING,false));}
    @Override public MapCodec<ManualOilPressBlock> codec(){return simpleCodec(ManualOilPressBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(FACING,PROCESSING);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return Shapes.block();}
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return Shapes.block();}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ManualOilPressBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return createTickerHelper(type,ModBlockEntities.OIL_PRESS.get(),level.isClientSide?ManualOilPressBlockEntity::clientTick:ManualOilPressBlockEntity::tick);}
    public static boolean isHandle(BlockPos pos,BlockHitResult hit){
        var v=hit.getLocation().subtract(pos.getX(),pos.getY(),pos.getZ());
        return hit.getDirection()==Direction.UP||v.y>=10.0/16.0;
    }
    public static boolean isHandle(BlockGetter level,BlockPos pos,BlockHitResult hit){
        return level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity&&isHandle(pos,hit);
    }
    private InteractionResult interact(Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide&&player instanceof ServerPlayer serverPlayer&&level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press){
            if(isHandle(level,pos,hit)){
                if(!player.isSpectator())press.tryStart(player);
            }else dev.architectury.registry.menu.MenuRegistry.openMenu(serverPlayer,press);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){interact(level,pos,player,hit);return ItemInteractionResult.sidedSuccess(level.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return interact(level,pos,player,hit);}
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press)press.dropContents();
        super.onRemove(state,level,pos,replacement,moving);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity machine
            ? machine.comparatorOutput() : 0;
    }
}
