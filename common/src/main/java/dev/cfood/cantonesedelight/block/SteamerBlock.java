package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.architectury.registry.menu.MenuRegistry;
import dev.cfood.cantonesedelight.block.entity.SteamerBlockEntity;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class SteamerBlock extends BaseEntityBlock {
    public static final BooleanProperty STEAMING=BooleanProperty.create("steaming");
    public static final BooleanProperty COVERED=BooleanProperty.create("covered");
    public SteamerBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(STEAMING,false).setValue(COVERED,false));}
    @Override public MapCodec<SteamerBlock> codec(){return simpleCodec(SteamerBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(STEAMING,COVERED);}
    @Override protected BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos){
        if(direction==Direction.UP)return state.setValue(COVERED,neighbor.is(this));
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){return state.getValue(COVERED)?ModelInteractionShapes.STEAMER_OPEN_OUTLINE:ModelInteractionShapes.STEAMER_OUTLINE;}
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){return state.getValue(COVERED)?ModelInteractionShapes.STEAMER_OPEN:ModelInteractionShapes.STEAMER;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState state){return new SteamerBlockEntity(p,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.STEAMER.get(),SteamerBlockEntity::tick);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        var level=c.getLevel();var pos=c.getClickedPos();
        // Owner decision: extend from the top only; never insert a new root or join existing towers.
        if(SteamerBlockEntity.isSteamer(level,pos.above()))return null;
        int total=1;for(int n=1;n<=3&&SteamerBlockEntity.isSteamer(level,pos.below(n));n++)total++;
        return total<=3&&canSurvive(defaultBlockState(),level,pos)?defaultBlockState():null;
    }
    @Override protected boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        var below=pos.below();return level.hasChunkAt(below)&&(SteamerBlockEntity.isSteamer(level,below)||SteamerBlockEntity.heatSource(level.getBlockState(below))||Block.canSupportCenter(level,below,Direction.UP));
    }
    private InteractionResult open(Level level,BlockPos pos,Player player){
        if(!level.isClientSide&&player instanceof ServerPlayer sp){var root=SteamerBlockEntity.base(level,pos);if(level.getBlockEntity(root) instanceof SteamerBlockEntity be){int count=SteamerBlockEntity.tower(level,root).size();MenuRegistry.openExtendedMenu(sp,be,buf->{buf.writeBlockPos(root);buf.writeVarInt(count);});}}
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){open(level,pos,player);return ItemInteractionResult.sidedSuccess(level.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return open(level,pos,player);}
    @Override protected void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moving){super.onPlace(state,level,pos,old,moving);if(!old.is(this))SteamerMenu.closeChanged(level);}
    // Losing the external heat block pauses the existing tower. Removing a steamer layer itself cascades below.
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide){
            if(level.getBlockEntity(pos) instanceof SteamerBlockEntity be)be.dropContents();
            for(int i=2;i>=1;i--)if(SteamerBlockEntity.isSteamer(level,pos.above(i))&&(i==1||SteamerBlockEntity.isSteamer(level,pos.above())))level.destroyBlock(pos.above(i),true);
        }
        super.onRemove(state,level,pos,replacement,moving);if(!state.is(replacement.getBlock()))SteamerMenu.closeChanged(level);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){
        if(SteamerBlockEntity.isSteamer(level,pos.above()))return;int active=0;
        for(int i=0;i<3&&SteamerBlockEntity.isSteamer(level,pos.below(i));i++)if(level.getBlockState(pos.below(i)).getValue(STEAMING))active++;
        if(active>0&&random.nextInt(5)<active)level.addParticle(ParticleTypes.CLOUD,pos.getX()+.38+random.nextDouble()*.24,pos.getY()+.36,pos.getZ()+.38+random.nextDouble()*.24,0,.018,0);
    }
}
