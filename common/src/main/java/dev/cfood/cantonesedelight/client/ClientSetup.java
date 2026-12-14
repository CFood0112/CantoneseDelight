package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.renderer.RenderType;

public final class ClientSetup {
    public static void init(){
        dev.cfood.cantonesedelight.block.entity.WokBlockEntity.installClientEffects(WokEffects::new);
        dev.architectury.event.events.client.ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> PinnedRecipeHud.clear());
        dev.cfood.cantonesedelight.item.CantoneseCookbookItem.setClientOpener(tattered -> {
            var client = net.minecraft.client.Minecraft.getInstance();
            var screen = new CookbookScreen(tattered);
            client.setScreen(screen);
            if (client.screen == screen) screen.requestRecords();
        });
        // NeoForge screens use the native registration event; Fabric calls registerScreens below.
        dev.architectury.registry.client.rendering.RenderTypeRegistry.register(RenderType.cutout(),ModBlocks.all().toArray(net.minecraft.world.level.block.Block[]::new));
        dev.architectury.event.events.client.ClientGuiEvent.RENDER_HUD.register(PinnedRecipeHud::render);
    }
    public static void registerScreens(){dev.architectury.registry.menu.MenuRegistry.registerScreenFactory(dev.cfood.cantonesedelight.registry.ModMenus.OIL_PRESS.get(),ManualOilPressScreen::new);dev.architectury.registry.menu.MenuRegistry.registerScreenFactory(dev.cfood.cantonesedelight.registry.ModMenus.ROASTING_OVEN.get(),RoastingOvenScreen::new);dev.architectury.registry.menu.MenuRegistry.registerScreenFactory(dev.cfood.cantonesedelight.registry.ModMenus.STEAMER.get(),SteamerScreen::new);}
}
