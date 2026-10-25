package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(CantoneseDelight.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<Item> MINCED_PORK = ITEMS.register("minced_pork", () -> new Item(new Item.Properties()));

    private ModItems() {}

    public static void register() {
        ITEMS.register();
    }
}
