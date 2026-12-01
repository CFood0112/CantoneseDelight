package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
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

public final class ManualOilPressBlock extends BaseEntityBlock {
    public static final BooleanProperty PROCESSING=BooleanProperty.create("processing");
    public ManualOilPressBlock(Properties properties){super(properties.dynamicShape());registerDefaultState(stateDefinition.any().setValue(PROCESSING,false));}
    @Override public MapCodec<ManualOilPressBlock> codec(){return simpleCodec(ManualOilPressBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(PROCESSING);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    // Few structural boxes: no horizontal slice envelopes spanning empty air.
    private static final VoxelShape OUTLINE_BODY=Shapes.or(
        box(1,0,1,15,2,15), box(3.1,2,3.1,12.9,9.4,12.9),
        box(.82,2,5.1,2.08,13.25,10.9), box(13.92,2,5.1,15.18,13.25,10.9),
        box(1.9,11.9,10.8,14.1,13,11.7));
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){float h=level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press?(level instanceof Level world&&world.isClientSide?press.handleHeight(0):press.isProcessing()&&press.duration()>0?(float)press.progress()/press.duration():1F):1F;return Shapes.or(OUTLINE_BODY,box(2.1,10+4*h,6.5,13.9,11.85+4*h,9.5),box(7,9,6.96,9,10.03+4.12*h,9));}
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){float h=level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press?(level instanceof Level world&&world.isClientSide?press.handleHeight(0):press.isProcessing()&&press.duration()>0?(float)press.progress()/press.duration():1F):1F;return Shapes.or(ModelInteractionShapes.MANUAL_OIL_PRESS_BODY,box(2.1,10+4*h,6.5,13.9,11.85+4*h,9.5),box(7,9,6.96,9,10.03+4.12*h,9));}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ManualOilPressBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return createTickerHelper(type,ModBlockEntities.OIL_PRESS.get(),level.isClientSide?ManualOilPressBlockEntity::clientTick:ManualOilPressBlockEntity::tick);}
    public static boolean isHandle(BlockPos pos,BlockHitResult hit){var v=hit.getLocation().subtract(pos.getX(),pos.getY(),pos.getZ());return v.y>=10.0/16&&v.x>=2.1/16&&v.x<=13.9/16&&v.z>=6.5/16&&v.z<=9.5/16;}
    public static boolean isHandle(BlockGetter level,BlockPos pos,BlockHitResult hit){
        if(!(level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press))return false;
        float h=level instanceof Level world&&world.isClientSide?press.handleHeight(0):press.isProcessing()&&press.duration()>0?(float)press.progress()/press.duration():1F;
        double y=hit.getLocation().y-pos.getY();
        return isHandle(pos,hit)&&y>=(10+4*h)/16.0-.001&&y<=(11.85+4*h)/16.0+.001;
    }
    private InteractionResult interact(Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide&&player instanceof ServerPlayer serverPlayer&&level.getBlockEntity(pos) instanceof ManualOilPressBlockEntity press){
            if(isHandle(level,pos,hit)){
                if(!player.isSpectator()&&!press.tryStart(player))player.displayClientMessage(Component.translatable("message.cantonesedelight.oil_press.cannot_start"),true);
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
}
