package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES=DeferredRegister.create("cantonesedelight",Registries.BLOCK_ENTITY_TYPE);
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.WokBlockEntity>> WOK=TYPES.register("wok",()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.WokBlockEntity::new,ModBlocks.WOK.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.ClayPotBlockEntity>> CLAY_POT=TYPES.register("clay_pot",()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.ClayPotBlockEntity::new,ModBlocks.CLAY_POT.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.SteamerBlockEntity>> STEAMER=TYPES.register("steamer",()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.SteamerBlockEntity::new,ModBlocks.STEAMER.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity>> ROASTING_OVEN=TYPES.register("roasting_oven",()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity::new,ModBlocks.ROASTING_OVEN.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<FermentationCrockBlockEntity>> CROCK=TYPES.register("fermentation_crock",
        ()->BlockEntityType.Builder.of(FermentationCrockBlockEntity::new,ModBlocks.CROCK.get()).build(null));
    public static void register(){TYPES.register();}
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity>> HANGING_SAUSAGE=TYPES.register("hanging_cantonese_sausage",
        ()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity::new,ModBlocks.HANGING_SAUSAGE.get()).build(null));
    public static final RegistrySupplier<BlockEntityType<dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity>> OIL_PRESS=TYPES.register("manual_oil_press",
        ()->BlockEntityType.Builder.of(dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity::new,ModBlocks.OIL_PRESS.get()).build(null));
    private ModBlockEntities(){}
}
