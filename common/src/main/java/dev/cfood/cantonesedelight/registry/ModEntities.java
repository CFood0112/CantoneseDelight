package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.architectury.registry.level.entity.*;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import dev.cfood.cantonesedelight.entity.ThrownGooseEgg;
import dev.cfood.cantonesedelight.world.GooseSpawning;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create("cantonesedelight",Registries.ENTITY_TYPE);
    public static final RegistrySupplier<EntityType<GooseEntity>> GOOSE=TYPES.register("goose",()->EntityType.Builder.of(GooseEntity::new,MobCategory.CREATURE).sized(.8F,1.15F).eyeHeight(.95F).clientTrackingRange(8).updateInterval(3)
        // Fabric API treats a null choice as a mod type without a vanilla DFU schema.
        .build(dev.architectury.platform.Platform.isFabric() ? null : "cantonesedelight:goose"));
    public static final RegistrySupplier<EntityType<ThrownGooseEgg>> THROWN_GOOSE_EGG=TYPES.register("thrown_goose_egg",()->EntityType.Builder.<ThrownGooseEgg>of(ThrownGooseEgg::new,MobCategory.MISC).sized(.25F,.25F).clientTrackingRange(4).updateInterval(10)
        .build(dev.architectury.platform.Platform.isFabric() ? null : "cantonesedelight:thrown_goose_egg"));
    public static void register(){TYPES.register();EntityAttributeRegistry.register(GOOSE,GooseEntity::attributes);SpawnPlacementsRegistry.register(GOOSE,SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,GooseSpawning::canSpawn);}
    private ModEntities(){}
}
