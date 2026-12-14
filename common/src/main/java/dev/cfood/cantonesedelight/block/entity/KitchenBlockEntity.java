package dev.cfood.cantonesedelight.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Persist every real change, but notify comparators only when a signal step changes. */
public abstract class KitchenBlockEntity extends BlockEntity {
    private int lastOutput = -1;

    protected KitchenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract int comparatorOutput();

    protected static int progressSignal(int elapsed, int duration) {
        return duration <= 0 ? 0 : Math.clamp(15L * elapsed / duration, 0, 14);
    }

    @Override public void setChanged() {
        if (level == null || level.isClientSide || isRemoved()) return;
        int signal = comparatorOutput();
        if (signal == lastOutput) {
            level.blockEntityChanged(worldPosition);
            return;
        }
        lastOutput = signal;
        super.setChanged();
        if (reportsAbove()) level.updateNeighbourForOutputSignal(worldPosition.above(), getBlockState().getBlock());
    }

    protected boolean reportsAbove() { return false; }
}
