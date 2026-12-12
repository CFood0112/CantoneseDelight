package dev.cfood.cantonesedelight.audit.mixin;
import dev.cfood.cantonesedelight.audit.BatchTwoHarvestAudit;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class HarvestContextProbe {
    @Inject(method="getDrops",at=@At("HEAD"))
    private void record(LootParams.Builder params,CallbackInfoReturnable<?> result){
        BatchTwoHarvestAudit.record((net.minecraft.world.level.block.state.BlockState)(Object)this,params);
    }
}
