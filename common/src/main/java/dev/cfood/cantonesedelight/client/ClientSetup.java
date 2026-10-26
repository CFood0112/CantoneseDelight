package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.renderer.RenderType;

public final class ClientSetup {
    public static void init(){
        dev.architectury.registry.client.rendering.RenderTypeRegistry.register(RenderType.cutout(),ModBlocks.all().toArray(net.minecraft.world.level.block.Block[]::new));
    }
    public static void registerScreens(){dev.architectury.registry.menu.MenuRegistry.registerScreenFactory(dev.cfood.cantonesedelight.registry.ModMenus.OIL_PRESS.get(),ManualOilPressScreen::new);dev.architectury.registry.menu.MenuRegistry.registerScreenFactory(dev.cfood.cantonesedelight.registry.ModMenus.ROASTING_OVEN.get(),RoastingOvenScreen::new);}
}
