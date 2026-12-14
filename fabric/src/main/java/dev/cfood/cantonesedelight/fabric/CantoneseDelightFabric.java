package dev.cfood.cantonesedelight.fabric;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.fabricmc.api.ModInitializer;
import dev.cfood.cantonesedelight.registry.ModBlockEntities;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;

public final class CantoneseDelightFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        dev.cfood.cantonesedelight.recipe.RoastingFuel.install(s->{Integer t=net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.get(s.getItem());return t==null?0:t;},s->((net.fabricmc.fabric.api.item.v1.FabricItemStack)(Object)s).getRecipeRemainder());
        CantoneseDelight.init(() -> new net.minecraft.world.item.SpawnEggItem(
            dev.cfood.cantonesedelight.registry.ModEntities.GOOSE.get(),
            0xF3F0E4, 0xE49030, new net.minecraft.world.item.Item.Properties()));
        net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(
            dev.cfood.cantonesedelight.registry.ModItems.GOOSE_EGG.get());
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.CHUNK_LOAD.register(dev.cfood.cantonesedelight.block.PairedBlocks::checkChunk);
        ItemStorage.SIDED.registerForBlockEntity((oven,side)->Storage.empty(),ModBlockEntities.ROASTING_OVEN.get());
        ItemStorage.SIDED.registerForBlockEntity((press,side)->InventoryStorage.of(press,side==null?Direction.UP:side),ModBlockEntities.OIL_PRESS.get());
        net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key,builder,source,registries)->{
            if(dev.cfood.cantonesedelight.world.CookbookPageLoot.targets(key.location()))
                builder.pool(dev.cfood.cantonesedelight.world.CookbookPageLoot.pool());
            if(key.equals(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH)){
                var added=new java.util.concurrent.atomic.AtomicBoolean();
                builder.modifyPools(pool->{
                    if(!added.get()&&dev.cfood.cantonesedelight.world.FishingCandidates.isFishPool(pool.build())){
                        dev.cfood.cantonesedelight.world.FishingCandidates.append(pool);added.set(true);
                    }
                });
                if(!added.get())dev.cfood.cantonesedelight.world.FishingCandidates.skipped();
            }
        });
    }
}
