package dev.cfood.cantonesedelight;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import dev.cfood.cantonesedelight.world.NaturalAcquisition;

/** Shared initialization for both Loaders. */
public final class CantoneseDelight {
    public static final String MOD_ID = "cantonesedelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private CantoneseDelight() {}

    public static void init() {
        dev.cfood.cantonesedelight.registry.ModSounds.register();
        ModBlocks.register();
        ModItems.register();
        dev.cfood.cantonesedelight.registry.ModCreativeTabs.register();
        dev.cfood.cantonesedelight.registry.ModVillagers.register();
        dev.cfood.cantonesedelight.registry.ModEntities.register();
        dev.cfood.cantonesedelight.registry.ModBlockEntities.register();
        dev.cfood.cantonesedelight.registry.ModRecipes.register();
        dev.cfood.cantonesedelight.registry.ModMenus.register();
        dev.architectury.event.events.common.LifecycleEvent.SETUP.register(()->net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(ModItems.SOYBEAN_MEAL.get(),.65F));
        NaturalAcquisition.init();
        dev.architectury.event.events.common.PlayerEvent.PLAYER_ADVANCEMENT.register(dev.cfood.cantonesedelight.world.CookeryCompletion::onAward);
        dev.cfood.cantonesedelight.world.GooseSpawning.init();
        LOGGER.info("Cantonese Delight initialized; Java {}", Runtime.version());
    }
}
