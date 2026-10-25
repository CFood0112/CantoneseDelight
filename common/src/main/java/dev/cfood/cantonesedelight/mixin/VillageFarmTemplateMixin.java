package dev.cfood.cantonesedelight.mixin;

import com.mojang.datafixers.util.Either;
import dev.cfood.cantonesedelight.world.VillageFarmCrops;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SinglePoolElement.class)
public abstract class VillageFarmTemplateMixin {
    @Shadow @Final protected Either<ResourceLocation,StructureTemplate> template;
    @Inject(method="getSettings",at=@At("RETURN"))
    private void cantonesedelight$addFarmCrops(CallbackInfoReturnable<StructurePlaceSettings> cir){
        template.left().filter(id->id.getNamespace().equals("minecraft")&&id.getPath().startsWith("village/")&&id.getPath().contains("farm"))
            .ifPresent(id->cir.getReturnValue().addProcessor(VillageFarmCrops.processor()));
    }
}
