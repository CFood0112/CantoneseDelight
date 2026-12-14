package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.world.AcquisitionTrades;
import dev.cfood.cantonesedelight.world.GrocerTrades;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One deterministic hook for both offer appenders; they used to inject at the same point separately. */
@Mixin(AbstractVillager.class)
public abstract class VillagerTradesMixin {
    @Inject(method="getOffers",at=@At("RETURN"))
    private void cantonesedelight$appendOffers(CallbackInfoReturnable<MerchantOffers> cir){
        if((Object)this instanceof Villager villager){
            AcquisitionTrades.append(villager,cir.getReturnValue());
            GrocerTrades.append(villager,cir.getReturnValue());
        }
    }
}
