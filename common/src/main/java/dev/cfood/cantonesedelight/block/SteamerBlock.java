package dev.cfood.cantonesedelight.block;

import dev.cfood.cantonesedelight.world.LoadedChunks;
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
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class SteamerBlock extends FacingKitchenBlock {
    public static final BooleanProperty STEAMING=BooleanProperty.create("steaming");
    public static final IntegerProperty LAYERS=IntegerProperty.create("layers",1,3);
    private static final FacingShape[] COLLISION=new FacingShape[3],OUTLINE=new FacingShape[3];
    static {
        var lower=Shapes.empty();
        for(int i=0;i<3;i++){
            double rise=i*ModelInteractionShapes.STEAMER_OPEN.max(Direction.Axis.Y);
            var shape=Shapes.or(lower,ModelInteractionShapes.STEAMER.move(0,rise,0)).optimize();
            COLLISION[i]=new FacingShape(shape);
            OUTLINE[i]=new FacingShape(Shapes.create(shape.bounds()));
            lower=Shapes.or(lower,ModelInteractionShapes.STEAMER_OPEN.move(0,rise,0));
        }
    }
    public SteamerBlock(Properties properties){super(properties);registerDefaultState(defaultBlockState().setValue(STEAMING,false).setValue(LAYERS,1));}
    @Override public MapCodec<SteamerBlock> codec(){return simpleCodec(SteamerBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,STEAMING,LAYERS);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){return OUTLINE[state.getValue(LAYERS)-1].get(state);}
    @Override protected VoxelShape getCollisionShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){return COLLISION[state.getValue(LAYERS)-1].get(state);}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState state){return new SteamerBlockEntity(p,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.STEAMER.get(),SteamerBlockEntity::tick);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        var level=c.getLevel();var pos=c.getClickedPos();
        var existing=level.getBlockState(pos);
        if(existing.is(this))return existing.getValue(LAYERS)<3?existing.cycle(LAYERS):null;
        return !level.getBlockState(pos.below()).is(this)&&canSurvive(defaultBlockState(),level,pos)?super.getStateForPlacement(c):null;
    }
    @Override protected boolean canBeReplaced(BlockState state,BlockPlaceContext c){
        return c.getItemInHand().is(asItem())&&c.getClickedFace()==Direction.UP&&state.getValue(LAYERS)<3;
    }
    @Override protected boolean canSurvive(BlockState state,LevelReader level,BlockPos pos){
        var below=pos.below();return LoadedChunks.contains(level,below)&&(SteamerBlockEntity.heatSource(level.getBlockState(below))||Block.canSupportCenter(level,below,Direction.UP));
    }
    private InteractionResult open(Level level,BlockPos pos,Player player){
        if(player instanceof ServerPlayer sp&&level.getBlockEntity(pos) instanceof SteamerBlockEntity be){
            MenuRegistry.openExtendedMenu(sp,be,buf->{buf.writeBlockPos(pos);buf.writeVarInt(be.layers().size());});
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){if(stack.is(asItem()))return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;open(level,pos,player);return ItemInteractionResult.sidedSuccess(level.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){return open(level,pos,player);}
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);SteamerMenu.closeChanged(level);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof SteamerBlockEntity be)be.dropContents();
        super.onRemove(state,level,pos,replacement,moving);
        if(!state.is(replacement.getBlock()))SteamerMenu.closeChanged(level);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SteamerBlockEntity machine
            ? machine.comparatorOutput() : 0;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!state.getValue(STEAMING)) return;
        int count = state.getValue(LAYERS);
        double top = pos.getY() + OUTLINE[count-1].get(state).max(Direction.Axis.Y);
        if (random.nextInt(5) <= count)
            level.addParticle(ParticleTypes.CLOUD, pos.getX()+.5+random.triangle(0,.19),top,
                pos.getZ()+.5+random.triangle(0,.19),0,.027,0);
        if (count < 2 || random.nextInt(4) != 0) return;
        int seam = 1 + random.nextInt(count-1);
        double angle = random.nextDouble()*Math.PI*2;
        double dx = Math.cos(angle), dz = Math.sin(angle);
        level.addParticle(ParticleTypes.CLOUD, pos.getX()+.5+.38*dx,
            pos.getY()+seam*ModelInteractionShapes.STEAMER_OPEN.max(Direction.Axis.Y),
            pos.getZ()+.5+.38*dz,.019*dx,.008,.019*dz);
    }
}
