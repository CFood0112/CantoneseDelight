package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.neoforged.fml.common.Mod;

@Mod(CantoneseDelight.MOD_ID)
public final class CantoneseDelightNeoForge {
    public CantoneseDelightNeoForge() {
        dev.cfood.cantonesedelight.recipe.RoastingFuel.install(s->s.getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING),net.minecraft.world.item.ItemStack::getCraftingRemainingItem);
        CantoneseDelight.init();
    }
}
