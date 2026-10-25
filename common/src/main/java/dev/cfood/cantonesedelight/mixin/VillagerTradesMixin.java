package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.world.AcquisitionTrades;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
public abstract class VillagerTradesMixin {
    @Inject(method="getOffers",at=@At("RETURN"))
    private void cantonesedelight$appendAcquisitionOffers(CallbackInfoReturnable<MerchantOffers> cir){
        if((Object)this instanceof Villager villager)AcquisitionTrades.append(villager,cir.getReturnValue());
    }
}
