package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.world.FishingCandidates;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

@EventBusSubscriber(modid="cantonesedelight")
public final class FishingLootEvents {
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void load(LootTableLoadEvent event){
        if(event.getName().equals(BuiltInLootTables.FISHING_FISH.location())){
            var found=FishingCandidates.findPool(event.getTable());
            if(found.isEmpty()){FishingCandidates.skipped();return;}
            var pool=found.get();
            if(pool.isFrozen())throw new IllegalStateException("Fishing pool frozen before append");
            FishingCandidates.append(pool);
        }
    }
}
