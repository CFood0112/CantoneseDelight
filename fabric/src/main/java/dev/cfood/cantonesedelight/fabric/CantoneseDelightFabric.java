package dev.cfood.cantonesedelight.fabric;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.fabricmc.api.ModInitializer;

public final class CantoneseDelightFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        dev.cfood.cantonesedelight.recipe.RoastingFuel.install(s->{Integer t=net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.get(s.getItem());return t==null?0:t;},s->((net.fabricmc.fabric.api.item.v1.FabricItemStack)(Object)s).getRecipeRemainder());
        CantoneseDelight.init();
        net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key,builder,source,registries)->{
            if(source.isBuiltin()&&key.equals(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH)){
                var added=new java.util.concurrent.atomic.AtomicBoolean();
                builder.modifyPools(pool->{
                    if(!added.get()&&dev.cfood.cantonesedelight.world.FishingCandidates.isFishPool(pool.build())){
                        dev.cfood.cantonesedelight.world.FishingCandidates.append(pool);added.set(true);
                    }
                });
                if(!added.get())throw new IllegalStateException("No recognizable fish pool; refusing loot replacement");
            }
        });
    }
}
