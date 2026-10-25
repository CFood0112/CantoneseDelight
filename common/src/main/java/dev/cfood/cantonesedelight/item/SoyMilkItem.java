package dev.cfood.cantonesedelight.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Crafting remainder and drink remainder are separate; do not also set FoodProperties.usingConvertsTo. */
public final class SoyMilkItem extends Item {
    public SoyMilkItem(Properties properties) { super(properties); }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        ItemStack result = super.finishUsingItem(stack, level, consumer);
        if (consumer instanceof Player player && player.hasInfiniteMaterials()) return result;
        if (result.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
        if (!level.isClientSide) {
            ItemStack remainder = new ItemStack(Items.GLASS_BOTTLE);
            if (consumer instanceof Player player) {
                if (!player.getInventory().add(remainder)) player.drop(remainder, false);
            } else consumer.spawnAtLocation(remainder);
        }
        return result;
    }
}
