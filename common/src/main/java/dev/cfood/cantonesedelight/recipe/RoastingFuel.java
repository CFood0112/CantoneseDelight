package dev.cfood.cantonesedelight.recipe;

import java.util.function.*;
import net.minecraft.world.item.ItemStack;

/** V1 oven burn time is item-based on both loaders. Container returns use the actual single input stack. */
public final class RoastingFuel {
    private static ToIntFunction<ItemStack> duration=s->0;
    private static Function<ItemStack,ItemStack> remainder=s->ItemStack.EMPTY;
    public static void install(ToIntFunction<ItemStack> fuel,Function<ItemStack,ItemStack> leftover){duration=fuel;remainder=leftover;}
    public static int duration(ItemStack stack){return stack.isEmpty()?0:Math.max(0,duration.applyAsInt(stack.getItem().getDefaultInstance()));}
    /** The oven consumes one fuel item and returns its default container on either loader. */
    public static ItemStack fuelRemainder(ItemStack stack){
        var item=stack.getItem().getCraftingRemainingItem();
        return item==null?ItemStack.EMPTY:new ItemStack(item);
    }
    public static ItemStack remainder(ItemStack stack){return remainder.apply(stack.copyWithCount(1)).copy();}
    private RoastingFuel(){}
}
