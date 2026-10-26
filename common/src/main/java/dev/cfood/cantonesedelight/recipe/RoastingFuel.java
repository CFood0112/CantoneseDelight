package dev.cfood.cantonesedelight.recipe;

import java.util.function.*;
import net.minecraft.world.item.ItemStack;

/** Installed by each loader using its stack-aware fuel/remainder APIs. */
public final class RoastingFuel {
    private static ToIntFunction<ItemStack> duration=s->0;
    private static Function<ItemStack,ItemStack> remainder=s->ItemStack.EMPTY;
    public static void install(ToIntFunction<ItemStack> fuel,Function<ItemStack,ItemStack> leftover){duration=fuel;remainder=leftover;}
    public static int duration(ItemStack stack){return stack.isEmpty()?0:Math.max(0,duration.applyAsInt(stack));}
    public static ItemStack remainder(ItemStack stack){return remainder.apply(stack.copyWithCount(1)).copy();}
    private RoastingFuel(){}
}
