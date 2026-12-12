package dev.cfood.cantonesedelight.audit.mixin;
import dev.cfood.cantonesedelight.audit.BatchTwoPerformanceAudit;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ManualOilPressBlockEntity.class)
abstract class PressSyncProbe {
    @Inject(method="syncVisual",at=@At("HEAD"),remap=false)
    private void count(CallbackInfo info){if(BatchTwoPerformanceAudit.measuring)BatchTwoPerformanceAudit.sync++;}
}
