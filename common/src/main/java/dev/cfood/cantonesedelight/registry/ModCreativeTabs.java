package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(CantoneseDelight.MOD_ID,Registries.CREATIVE_MODE_TAB);
    public static final RegistrySupplier<CreativeModeTab> MAIN=TABS.register("main",()->CreativeTabRegistry.create(builder->builder
        .title(Component.translatable("itemGroup.cantonesedelight"))
        .icon(()->new ItemStack(ModItems.WOK.get()))
        .displayItems((parameters,output)->ModItems.ids().forEach(id->output.accept(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID,id)))))));
    private ModCreativeTabs() {}
    public static void register(){TABS.register();}
}
