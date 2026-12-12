package dev.cfood.cantonesedelight.audit.mixin;
import dev.cfood.cantonesedelight.audit.BatchTwoPerformanceAudit;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(RecipeManager.class)
abstract class RecipeScanProbe {
    @Inject(method="getAllRecipesFor",at=@At("HEAD"))
    private void count(RecipeType<?> type,CallbackInfoReturnable<?> result){
        if(!BatchTwoPerformanceAudit.measuring)return;
        if(type==ModRecipes.CLAY_POT_COOKING.get())BatchTwoPerformanceAudit.clay++;
        if(type==ModRecipes.STEAMING.get())BatchTwoPerformanceAudit.steam++;
    }
}
