package dev.cfood.cantonesedelight.block.entity;

import dev.cfood.cantonesedelight.recipe.RoastingFuel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;

public final class SteamerWater {
    public static final int CAPACITY=7200;
    public static boolean isWaterBottle(ItemStack stack){return stack.is(Items.POTION)&&new PotionContents(Potions.WATER).equals(stack.get(DataComponents.POTION_CONTENTS));}
    public static int charge(ItemStack stack){return stack.is(Items.WATER_BUCKET)?3600:isWaterBottle(stack)?1200:0;}
    public static ItemStack remainder(ItemStack stack){
        if(stack.isEmpty())return ItemStack.EMPTY;
        if(isWaterBottle(stack))return new ItemStack(Items.GLASS_BOTTLE);
        // Reuse the existing installed stack-aware Loader remainder bridge; no upstream classes in common.
        return RoastingFuel.remainder(stack);
    }
    private SteamerWater(){}
}
