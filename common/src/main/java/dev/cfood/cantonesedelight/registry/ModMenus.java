package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS=DeferredRegister.create("cantonesedelight",Registries.MENU);
    public static final RegistrySupplier<MenuType<dev.cfood.cantonesedelight.menu.SteamerMenu>> STEAMER=MENUS.register("steamer_menu",()->MenuRegistry.ofExtended(dev.cfood.cantonesedelight.menu.SteamerMenu::new));
    public static final RegistrySupplier<MenuType<dev.cfood.cantonesedelight.menu.RoastingOvenMenu>> ROASTING_OVEN=MENUS.register("roasting_oven_menu",()->new MenuType<>(dev.cfood.cantonesedelight.menu.RoastingOvenMenu::new,net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static final RegistrySupplier<MenuType<ManualOilPressMenu>> OIL_PRESS=MENUS.register("oil_press_menu",()->new MenuType<>(ManualOilPressMenu::new,net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    public static void register(){MENUS.register();}
    private ModMenus(){}
}
