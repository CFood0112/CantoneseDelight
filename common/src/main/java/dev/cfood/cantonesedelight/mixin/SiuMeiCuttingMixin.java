package dev.cfood.cantonesedelight.mixin;

import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.world.CookeryCompletion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Awards the siu mei cut milestone without touching FD's internal recipe lookup or local-variable layout. */
@Mixin(targets = "vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity", remap = false)
abstract class SiuMeiCuttingMixin {
    @Unique private Item cantonesedelight$cuttingItem = Items.AIR;

    @Shadow public abstract ItemStack getStoredItem();

    // require = 0: if a future FD renames the method, the milestone silently stops firing instead of crashing.
    @Inject(method = "processStoredItemUsingTool", at = @At("HEAD"), require = 0)
    private void cantonesedelight$rememberCut(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (player == null || player.level().isClientSide) {
            this.cantonesedelight$cuttingItem = Items.AIR;
            return;
        }
        this.cantonesedelight$cuttingItem = this.getStoredItem().getItem();
    }

    @Inject(method = "processStoredItemUsingTool", at = @At("RETURN"), require = 0)
    private void cantonesedelight$onCut(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> cir) {
        Item item = this.cantonesedelight$cuttingItem;
        this.cantonesedelight$cuttingItem = Items.AIR;
        if (player == null || player.level().isClientSide || !cir.getReturnValueZ() || item == Items.AIR) return;
        if (item == ModItems.ROAST_GOOSE.get() || item == ModItems.ROAST_CHICKEN.get()
            || item == ModItems.CHAR_SIU.get() || item == ModItems.CRISPY_ROAST_PORK.get()) {
            CookeryCompletion.award(player, "siu_mei_chop", "has_roast_portion");
        }
    }
}
