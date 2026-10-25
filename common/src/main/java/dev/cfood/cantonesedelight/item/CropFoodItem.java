package dev.cfood.cantonesedelight.item;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;

/** Produce is also the planting material. Dirt tolerance is only for an existing dry spinach plant. */
public final class CropFoodItem extends ItemNameBlockItem {
    public CropFoodItem(Block block, Properties properties) { super(block, properties); }
    @Override public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != net.minecraft.core.Direction.UP
            || !(context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof FarmBlock))
            return InteractionResult.PASS;
        return super.useOn(context);
    }
}
