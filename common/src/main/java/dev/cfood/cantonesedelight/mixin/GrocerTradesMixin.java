package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.world.GrocerTrades;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
public abstract class GrocerTradesMixin {
    @Inject(method="getOffers",at=@At("RETURN"))
    private void cantonesedelight$appendApprovedGrocerOffers(CallbackInfoReturnable<MerchantOffers> cir){
        if((Object)this instanceof Villager villager)GrocerTrades.append(villager,cir.getReturnValue());
    }
}
