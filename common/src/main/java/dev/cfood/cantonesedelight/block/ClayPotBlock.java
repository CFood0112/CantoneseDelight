package dev.cfood.cantonesedelight.block;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.block.entity.ClayPotBlockEntity;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class ClayPotBlock extends FacingKitchenBlock {
    public enum Stage implements StringRepresentable {IDLE,COOKING,PAUSED,READY,CRISPY_RICE_READY;public String getSerializedName(){return name().toLowerCase(java.util.Locale.ROOT);}}
    public static final EnumProperty<Stage> STAGE=EnumProperty.create("stage",Stage.class);
    public ClayPotBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(STAGE,Stage.IDLE));}
    @Override public MapCodec<ClayPotBlock> codec(){return simpleCodec(ClayPotBlock::new);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,STAGE);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    private static final FacingShape CLAY_POT_OUTLINE = new FacingShape(ModelInteractionShapes.CLAY_POT_OUTLINE);
    private static final FacingShape CLAY_POT_CLOSED_OUTLINE = new FacingShape(ModelInteractionShapes.CLAY_POT_CLOSED_OUTLINE);
    private static final FacingShape CLAY_POT = new FacingShape(ModelInteractionShapes.CLAY_POT);
    private static final FacingShape CLAY_POT_CLOSED = new FacingShape(ModelInteractionShapes.CLAY_POT_CLOSED);

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(STAGE)) {
            case IDLE, CRISPY_RICE_READY -> CLAY_POT_OUTLINE.get(state);
            default -> CLAY_POT_CLOSED_OUTLINE.get(state);
        };
    }

    @Override protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(STAGE)) {
            case IDLE, CRISPY_RICE_READY -> CLAY_POT.get(state);
            default -> CLAY_POT_CLOSED.get(state);
        };
    }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ClayPotBlockEntity(p,s);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,ModBlockEntities.CLAY_POT.get(),ClayPotBlockEntity::tick);}
    @Override protected ItemInteractionResult useItemOn(ItemStack held,BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){if(!l.isClientSide&&l.getBlockEntity(p) instanceof ClayPotBlockEntity pot)pot.interact(player,hand);return ItemInteractionResult.sidedSuccess(l.isClientSide);}
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){if(!l.isClientSide&&l.getBlockEntity(p) instanceof ClayPotBlockEntity pot)pot.interact(player,InteractionHand.MAIN_HAND);return InteractionResult.sidedSuccess(l.isClientSide);}
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){if(!s.is(next.getBlock())&&!l.isClientSide&&l.getBlockEntity(p) instanceof ClayPotBlockEntity pot)pot.dropContents();super.onRemove(s,l,p,next,moving);}
    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ClayPotBlockEntity machine
            ? machine.comparatorOutput() : 0;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        var stage = state.getValue(STAGE);
        if (stage != Stage.COOKING && stage != Stage.READY) return;
        if (random.nextInt(stage == Stage.COOKING ? 2 : 7) != 0) return;
        if (!(level.getBlockEntity(pos) instanceof ClayPotBlockEntity pot) || !pot.heated()) return;
        var front = state.getValue(FACING);
        var right = front.getClockWise();
        double drift = random.triangle(0, .012);
        level.addParticle(ParticleTypes.CLOUD,
            pos.getX()+.5+.15*right.getStepX()+.03*front.getStepX(), pos.getY()+.51,
            pos.getZ()+.5+.15*right.getStepZ()+.03*front.getStepZ(),
            drift*right.getStepX(), .024, drift*right.getStepZ());
    }
}
