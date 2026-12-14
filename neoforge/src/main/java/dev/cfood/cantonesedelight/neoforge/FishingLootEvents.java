package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.world.FishingCandidates;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

@EventBusSubscriber(modid="cantonesedelight")
public final class FishingLootEvents {
    private static java.lang.ref.WeakReference<net.minecraft.world.level.storage.loot.LootTable> lastFrozen=new java.lang.ref.WeakReference<>(null);
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void load(LootTableLoadEvent event){
        if(event.getName().equals(BuiltInLootTables.FISHING_FISH.location())){
            var table=event.getTable();
            if(table.isFrozen()){
                if(lastFrozen.get()==table)return;
                lastFrozen=new java.lang.ref.WeakReference<>(table);
                dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn("Frozen fishing table preserved during loot reload");
                return;
            }
            var found=FishingCandidates.findPool(table);
            if(found.isEmpty()){FishingCandidates.skipped();return;}
            var pool=found.get();
            // This event is emitted once for this table in each loot reload.
            if(pool.isFrozen()){
                if(lastFrozen.get()==table)return;
                lastFrozen=new java.lang.ref.WeakReference<>(table);
                dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.warn("Frozen fishing/fish pool preserved during loot reload");
                return;
            }
            FishingCandidates.append(pool);
        }
    }
}
