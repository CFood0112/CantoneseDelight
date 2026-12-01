package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create("cantonesedelight",Registries.SOUND_EVENT);
    public static final RegistrySupplier<SoundEvent> WOK_SIZZLE=add("block.wok.sizzle"),WOK_STIR=add("block.wok.stir"),
        WOK_STAGE_READY=add("block.wok.stage_ready"),WOK_DISH_READY=add("block.wok.dish_ready"),
        WOK_OVERCOOK=add("block.wok.overcook"),WOK_BURNT=add("block.wok.burnt"),GROCER_WORK=add("entity.grocer.work"),
        GOOSE_AMBIENT=add("entity.goose.ambient"),GOOSE_WARNING=add("entity.goose.warning"),GOOSE_ATTACK=add("entity.goose.attack"),
        GOOSE_HURT=add("entity.goose.hurt"),GOOSE_DEATH=add("entity.goose.death");
    private static RegistrySupplier<SoundEvent> add(String name){return SOUNDS.register(name,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("cantonesedelight",name)));}
    public static void register(){SOUNDS.register();}
    private ModSounds(){}
}
