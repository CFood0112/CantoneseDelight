package dev.cfood.cantonesedelight.block;

import net.minecraft.core.particles.ParticleTypes;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class FermentationCrockBlock extends FacingKitchenBlock {
    public enum Stage implements StringRepresentable {
        OPEN,SEALED,READY;
        @Override public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final EnumProperty<Stage> STAGE=EnumProperty.create("stage",Stage.class);
    public FermentationCrockBlock(Properties properties){super(properties);registerDefaultState(defaultBlockState().setValue(STAGE,Stage.OPEN));}
    @Override public MapCodec<FermentationCrockBlock> codec(){return simpleCodec(FermentationCrockBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(FACING,STAGE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    private static final FacingShape FERMENTATION_CROCK_OPEN_OUTLINE = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_OPEN_OUTLINE);
    private static final FacingShape FERMENTATION_CROCK_SEALED_OUTLINE = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_SEALED_OUTLINE);
    private static final FacingShape FERMENTATION_CROCK_READY_OUTLINE = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_READY_OUTLINE);
    private static final FacingShape FERMENTATION_CROCK_OPEN = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_OPEN);
    private static final FacingShape FERMENTATION_CROCK_SEALED = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_SEALED);
    private static final FacingShape FERMENTATION_CROCK_READY = new FacingShape(ModelInteractionShapes.FERMENTATION_CROCK_READY);

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(STAGE)) {
            case OPEN -> FERMENTATION_CROCK_OPEN_OUTLINE.get(state);
            case SEALED -> FERMENTATION_CROCK_SEALED_OUTLINE.get(state);
            case READY -> FERMENTATION_CROCK_READY_OUTLINE.get(state);
        };
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(STAGE)) {
            case OPEN -> FERMENTATION_CROCK_OPEN.get(state);
            case SEALED -> FERMENTATION_CROCK_SEALED.get(state);
            case READY -> FERMENTATION_CROCK_READY.get(state);
        };
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new FermentationCrockBlockEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide?null:createTickerHelper(type,ModBlockEntities.CROCK.get(),FermentationCrockBlockEntity::tick);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(level.isClientSide)return ItemInteractionResult.SUCCESS;
        if(level.getBlockEntity(pos) instanceof FermentationCrockBlockEntity crock)crock.interact(player,hand);
        return ItemInteractionResult.CONSUME; // Reject invalid inputs without placing/using them through the crock.
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!level.isClientSide&&level.getBlockEntity(pos) instanceof FermentationCrockBlockEntity crock)crock.interact(player,InteractionHand.MAIN_HAND);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof FermentationCrockBlockEntity crock)crock.dropContents();
        super.onRemove(state,level,pos,replacement,moving);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FermentationCrockBlockEntity machine
            ? machine.comparatorOutput() : 0;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (state.getValue(STAGE) != Stage.SEALED || random.nextInt(7)!=0) return;
        double a = random.nextDouble()*Math.PI*2;
        level.addParticle(ParticleTypes.BUBBLE_POP,pos.getX()+.5+.24*Math.cos(a),pos.getY()+.82,
            pos.getZ()+.5+.24*Math.sin(a),0,.01,0);
    }
}
