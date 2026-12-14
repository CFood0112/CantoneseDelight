package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.world.CookbookPageLoot;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/** Appends the torn-page pool to the same chest tables the Fabric hook targets. */
@EventBusSubscriber(modid = "cantonesedelight")
public final class ChestLootEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void load(LootTableLoadEvent event) {
        if (!CookbookPageLoot.targets(event.getName())) return;
        if (event.getTable().isFrozen()) {
            dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn(
                "Torn page pool skipped for frozen table {}", event.getName());
            return;
        }
        // Frozen pools belong to an already distributed table; leave it untouched.
        for (var pool : CookbookPageLoot.pools(event.getTable())) {
            if (pool.isFrozen()) {
                dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn(
                    "Torn page pool skipped for frozen table {}", event.getName());
                return;
            }
        }
        if (!CookbookPageLoot.apply(event.getTable())) {
            dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn(
                "Torn page pool not applied to {} (already present)", event.getName());
        }
    }
}
