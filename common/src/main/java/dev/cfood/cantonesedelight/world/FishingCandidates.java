package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.mixin.*;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import java.util.*;

/** Add weighted choices to the existing one-roll fish pool, retaining every original entry object. */
public final class FishingCandidates {
    public static final int WEIGHT=10;
    public static List<LootPoolEntryContainer> entries(LootPool pool){return ((LootPoolAccess)pool).cantonesedelight$entries();}
    public static boolean contains(LootPool pool,Item item){
        return entries(pool).stream().anyMatch(e->e instanceof LootItem && ((LootItemAccess)e).cantonesedelight$item().value()==item);
    }
    public static boolean isFishPool(LootPool pool){return contains(pool,Items.COD)&&contains(pool,Items.SALMON);}
    public static void append(LootPool.Builder builder){
        var snapshot=builder.build();
        if(!contains(snapshot,ModItems.SHRIMP.get()))builder.add(LootItem.lootTableItem(ModItems.SHRIMP.get()).setWeight(WEIGHT));
        if(!contains(snapshot,ModItems.SEA_BASS.get()))builder.add(LootItem.lootTableItem(ModItems.SEA_BASS.get()).setWeight(WEIGHT));
    }
    public static void append(LootPool pool){
        var original=entries(pool);var combined=new ArrayList<>(original);
        if(!contains(pool,ModItems.SHRIMP.get()))combined.add(LootItem.lootTableItem(ModItems.SHRIMP.get()).setWeight(WEIGHT).build());
        if(!contains(pool,ModItems.SEA_BASS.get()))combined.add(LootItem.lootTableItem(ModItems.SEA_BASS.get()).setWeight(WEIGHT).build());
        if(combined.size()!=original.size())((LootPoolAccess)pool).cantonesedelight$entries(List.copyOf(combined));
    }
    public static Optional<LootPool> findPool(LootTable table){
        return ((LootTableAccess)table).cantonesedelight$pools().stream().filter(FishingCandidates::isFishPool).findFirst();
    }
    public static void skipped(){dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.info("Fishing table has no recognizable cod/salmon pool; preserving it without additions.");}
    public static LootPool primaryPool(LootTable table){
        return ((LootTableAccess)table).cantonesedelight$pools().stream().filter(FishingCandidates::isFishPool).findFirst()
            .orElseThrow(()->new IllegalStateException("No recognizable cod/salmon pool; refusing to replace fishing loot"));
    }
}
