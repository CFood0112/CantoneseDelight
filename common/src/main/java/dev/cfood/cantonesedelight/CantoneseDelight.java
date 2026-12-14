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

    public static void init(java.util.function.Supplier<net.minecraft.world.item.Item> gooseEgg) {
        dev.cfood.cantonesedelight.registry.ModSounds.register();
        dev.cfood.cantonesedelight.registry.ModDataComponents.register();
        ModBlocks.register();
        dev.cfood.cantonesedelight.registry.ModEntities.register();
        ModItems.register(gooseEgg);
        net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(ModItems.GOOSE_EGG.get());
        dev.cfood.cantonesedelight.registry.ModCreativeTabs.register();
        dev.cfood.cantonesedelight.registry.ModVillagers.register();
        dev.cfood.cantonesedelight.registry.ModBlockEntities.register();
        dev.cfood.cantonesedelight.registry.ModRecipes.register();
        dev.cfood.cantonesedelight.registry.ModMenus.register();
        dev.architectury.event.events.common.LifecycleEvent.SETUP.register(()->{
            // v1.2: crops, fruit and bean meal are compostable so farm surplus has a use.
            if (!dev.architectury.platform.Platform.isFabric()) return; // NeoForge reads the item data map.
            var compost=net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES;
            compost.put(ModItems.CHINESE_KALE.get(),.65F);
            compost.put(ModItems.CHINESE_KALE_SEEDS.get(),.3F);
            compost.put(ModItems.SOYBEAN_MEAL.get(),.65F);
            compost.put(ModItems.SOYBEAN.get(),.3F);
            compost.put(ModItems.SCALLION.get(),.65F);
            compost.put(ModItems.GINGER.get(),.65F);
            compost.put(ModItems.GARLIC.get(),.65F);
            compost.put(ModItems.WATER_SPINACH.get(),.65F);
            compost.put(ModItems.BELL_PEPPER.get(),.65F);
            compost.put(ModItems.PINEAPPLE.get(),.65F);
            compost.put(ModItems.BEAN_SPROUTS.get(),.3F);
        });
        NaturalAcquisition.init();
        dev.cfood.cantonesedelight.network.CookeryStatsNet.init();
        dev.architectury.event.events.common.PlayerEvent.PLAYER_JOIN.register(dev.cfood.cantonesedelight.world.CookbookStudy::onJoin);
        dev.architectury.event.events.common.PlayerEvent.PLAYER_ADVANCEMENT.register(dev.cfood.cantonesedelight.world.CookeryCompletion::onAward);
        dev.cfood.cantonesedelight.world.GooseSpawning.init();
        LOGGER.info("Cantonese Delight initialized; Java {}", Runtime.version());
    }
}
