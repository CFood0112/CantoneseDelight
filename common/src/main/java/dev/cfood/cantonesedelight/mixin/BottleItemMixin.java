package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.world.Seawater;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.stats.Stats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BottleItem.class)
public abstract class BottleItemMixin extends Item {
    protected BottleItemMixin(Properties properties) { super(properties); }
    // Vanilla has already checked permission, source-only raycast and played pickup feedback.
    @Inject(method="turnBottleIntoItem",at=@At("HEAD"),cancellable=true)
    private void seawater(ItemStack empty, Player player, ItemStack filled, CallbackInfoReturnable<ItemStack> ci) {
        if (!filled.is(Items.POTION)) return; // Dragon breath remains vanilla.
        var hit=getPlayerPOVHitResult(player.level(),player,ClipContext.Fluid.SOURCE_ONLY);
        if(hit.getType()==HitResult.Type.BLOCK && Seawater.canCollect(player.level(),hit.getBlockPos())) {
            player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
            ci.setReturnValue(ItemUtils.createFilledResult(empty,player,new ItemStack(ModItems.SEAWATER_BOTTLE.get())));
        }
    }
}
