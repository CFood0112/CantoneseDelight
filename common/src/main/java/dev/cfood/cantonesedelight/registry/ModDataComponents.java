package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.item.SiuMeiPair;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

/** v1.2 components; every entry must stay serializable for both save data and network sync. */
public final class ModDataComponents {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(CantoneseDelight.MOD_ID, Registries.DATA_COMPONENT_TYPE);

    public static final RegistrySupplier<DataComponentType<SiuMeiPair>> SIU_MEI_PAIR = COMPONENTS.register("siu_mei_pair",
        () -> DataComponentType.<SiuMeiPair>builder()
            .persistent(SiuMeiPair.CODEC)
            .networkSynchronized(SiuMeiPair.STREAM_CODEC)
            .build());

    public static void register() {
        COMPONENTS.register();
    }

    private ModDataComponents() {}
}
