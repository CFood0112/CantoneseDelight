package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

/** Installed by the audit loader entry point, exercising the same lookup as an external item pipe. */
public final class MachineStorageAudit {
    public static BiConsumer<BlockEntity, ItemStack> closed;
    public static Consumer<ManualOilPressBlockEntity> press;
    public static final Direction[] SIDES={null,Direction.UP,Direction.DOWN,Direction.NORTH,Direction.SOUTH,Direction.EAST,Direction.WEST};
    private MachineStorageAudit(){}
}
