package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create("cantonesedelight",Registries.BLOCK_ENTITY_TYPE);
    public static final RegistrySupplier<BlockEntityType<FermentationCrockBlockEntity>> CROCK=TYPES.register("fermentation_crock",
        ()->BlockEntityType.Builder.of(FermentationCrockBlockEntity::new,ModBlocks.CROCK.get()).build(null));
    public static void register(){TYPES.register();}
    private ModBlockEntities(){}
}
