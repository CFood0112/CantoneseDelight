package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.mixin.LootItemAccess;
import dev.cfood.cantonesedelight.mixin.LootPoolAccess;
import dev.cfood.cantonesedelight.mixin.LootTableAccess;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Low-probability torn page in exploration chests. One extra pool per table, never a replacement,
 * so every existing entry keeps its own weight and nothing is removed.
 */
public final class CookbookPageLoot {
    private static final int PAGE_WEIGHT = 12;
    private static final int EMPTY_WEIGHT = 88;

    private static final Set<ResourceLocation> TARGETS = Set.of(
        id("chests/village/village_butcher"),
        id("chests/village/village_fisher"),
        id("chests/village/village_plains_house"),
        id("chests/village/village_desert_house"),
        id("chests/village/village_savanna_house"),
        id("chests/village/village_snowy_house"),
        id("chests/village/village_taiga_house"),
        id("chests/shipwreck_supply"),
        id("chests/simple_dungeon"));

    private CookbookPageLoot() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    public static boolean targets(ResourceLocation table) {
        return TARGETS.contains(table);
    }

    /** ~12% of the affected chests contain exactly one page; the rest roll empty. */
    public static LootPool pool() {
        return LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(LootItem.lootTableItem(ModItems.COOKBOOK_TORN_PAGE.get()).setWeight(PAGE_WEIGHT))
            .add(EmptyLootItem.emptyItem().setWeight(EMPTY_WEIGHT))
            .build();
    }

    public static boolean alreadyPresent(LootTable table) {
        return ((LootTableAccess) table).cantonesedelight$pools().stream()
            .flatMap(pool -> ((LootPoolAccess) pool).cantonesedelight$entries().stream())
            .filter(entry -> entry instanceof LootItem)
            .anyMatch(entry -> ((LootItemAccess) entry).cantonesedelight$item().value() == ModItems.COOKBOOK_TORN_PAGE.get());
    }

    /** Live pool list; platform code may inspect it before appending. */
    public static List<LootPool> pools(LootTable table) {
        return ((LootTableAccess) table).cantonesedelight$pools();
    }

    /** Appends the page pool; returns false when the table already carries one. */
    public static boolean apply(LootTable table) {
        var pools = pools(table);
        if (alreadyPresent(table)) return false;
        var extended = new ArrayList<>(pools);
        extended.add(pool());
        ((LootTableAccess) table).cantonesedelight$pools(List.copyOf(extended));
        return true;
    }
}
