package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.network.CookeryStatsNet;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

/** One vanilla advancement criterion per dish. Vanilla persists and synchronizes partial progress. */
public final class CookbookStudy {
    private CookbookStudy() {}
    public static final ResourceLocation MASTER = ResourceLocation.parse("cantonesedelight:master_chef");
    public static final List<String> DISHES = List.of(
        "beef_chow_fun",
        "cantonese_sausage_claypot_rice",
        "char_siu",
        "crispy_roast_pork",
        "fermented_bean_curd_chicken",
        "fermented_bean_curd_water_spinach",
        "garlic_vermicelli_shrimp_claypot",
        "ginger_scallion_beef",
        "hakka_stuffed_tofu_claypot",
        "pineapple_sweet_and_sour_pork",
        "roast_chicken",
        "roast_goose",
        "shrimp_congee",
        "shrimp_paste_water_spinach",
        "shrimp_scrambled_eggs",
        "sizzling_chicken_claypot",
        "soy_sauce_fried_noodles",
        "soy_sauce_shrimp",
        "steamed_egg_custard",
        "steamed_garlic_vermicelli_shrimp",
        "steamed_sea_bass",
        "stuffed_bell_pepper",
        // v1.2 extension: the five siu mei rice bowls, appended so the original indices never move.
        "roast_goose_rice",
        "crispy_roast_pork_rice",
        "roast_chicken_rice",
        "sorrowful_soul_rice",
        "siu_mei_double_rice",
        "stir_fried_chinese_kale");

    /**
     * The first 22 entries are the v1.1.0 set and must never be reordered: they alone still
     * transfigure a Tattered Cookbook, exactly as they did before the five bowls were added.
     */
    public static final int TRANSFIGURATION_SIZE = 22;

    private static boolean transfigured(AdvancementProgress progress) {
        for (int i = 0; i < TRANSFIGURATION_SIZE; i++) if (!known(progress, DISHES.get(i))) return false;
        return true;
    }

    public static int index(ItemStack result) {
        var id = BuiltInRegistries.ITEM.getKey(result.getItem());
        return MASTER.getNamespace().equals(id.getNamespace()) ? DISHES.indexOf(id.getPath()) : -1;
    }

    public static boolean known(AdvancementProgress progress, String dish) {
        var criterion = progress == null ? null : progress.getCriterion(dish);
        return criterion != null && criterion.isDone();
    }

    public static boolean carriesFullBook(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (inventory.getItem(i).is(ModItems.CANTONESE_COOKBOOK.get())) return true;
        return false;
    }

    private static AdvancementProgress progress(ServerPlayer player) {
        var goal = player.server.getAdvancements().get(MASTER);
        return goal == null ? null : player.getAdvancements().getOrStartProgress(goal);
    }

    public static boolean mayFill(ServerPlayer player, int index) {
        return index >= 0 && index < DISHES.size()
            && (known(progress(player), DISHES.get(index)) || carriesFullBook(player));
    }

    /** Number of dishes this player has learned; used by the cookbook statistics page and Jade. */
    public static int knownCount(ServerPlayer player) {
        var progress = progress(player);
        return progress == null ? 0 : (int) DISHES.stream().filter(dish -> known(progress, dish)).count();
    }

    public static boolean knows(ServerPlayer player, String dish) {
        return known(progress(player), dish);
    }

    public static boolean knows(ServerPlayer player, ItemStack dish) {
        int id = index(dish);
        return id >= 0 && knows(player, DISHES.get(id));
    }

    public static boolean studyPage(ServerPlayer player) {
        var progress = progress(player);
        if (progress == null) return false;
        var missing = DISHES.stream().filter(d -> !known(progress, d)).toList();
        if (missing.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.cantonesedelight.all_known"), true);
            return false;
        }
        return learn(player, missing.get(player.getRandom().nextInt(missing.size())));
    }

    public static void learnBowl(Player player, ItemStack dish) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (dish.is(ModItems.ROAST_GOOSE_RICE.get()) || dish.is(ModItems.ROAST_CHICKEN_RICE.get())
            || dish.is(ModItems.CRISPY_ROAST_PORK_RICE.get()) || dish.is(ModItems.SORROWFUL_SOUL_RICE.get())
            || dish.is(ModItems.SIU_MEI_DOUBLE_RICE.get())) {
            learn(serverPlayer, BuiltInRegistries.ITEM.getKey(dish.getItem()).getPath());
        }
    }

    private static boolean learn(ServerPlayer player, String dish) {
        var goal = player.server.getAdvancements().get(MASTER);
        if (goal == null) return false;
        // Ensure the ledger exists before the award so an old-save start flag stays accurate.
        CookeryStats.ensure(player);
        int knownBefore = knownCount(player);
        if (!player.getAdvancements().award(goal, dish)) return false;
        CookeryStats.onLearned(player, dish, knownBefore);
        var progress = player.getAdvancements().getOrStartProgress(goal);
        var item = BuiltInRegistries.ITEM.get(MASTER.withPath(dish));
        player.displayClientMessage(Component.translatable("message.cantonesedelight.learned",
            item.getDescription(), DISHES.stream().filter(d -> known(progress, d)).count(), DISHES.size()), true);
        if (transfigured(progress)) upgrade(player);
        return true;
    }

    public static void upgrade(ServerPlayer player) {
        var progress = progress(player);
        if (progress == null || !transfigured(progress)) return;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var book = inv.getItem(i);
            if (book.is(ModItems.TATTERED_COOKBOOK.get())) {
                inv.setItem(i, book.transmuteCopy(ModItems.CANTONESE_COOKBOOK.get(), 1));
                inv.setChanged();
            }
        }
    }

    public static void finish(Level level, UUID cook, ItemStack dish) {
        if (cook == null || level.isClientSide) return;
        int id = index(dish);
        if (id < 0) return;
        var server = level.getServer();
        CookeryStats.onDishFinished(level, cook, DISHES.get(id));
        var player = server.getPlayerList().getPlayer(cook);
        if (player != null) learn(player, DISHES.get(id));
        else {
            var pending = pending(server);
            if (pending.entries.computeIfAbsent(cook, key -> new LinkedHashSet<>()).add(DISHES.get(id))) pending.setDirty();
        }
    }

    public static void onJoin(ServerPlayer player) {
        CookeryCompletion.checkTastings(player);
        // Create the cookery ledger (and mark old-save start) before pending awards replay.
        CookeryStats.onJoin(player);
        if (player.server.getAdvancements().get(MASTER) != null) {
            var pending = pending(player.server);
            var dishes = pending.entries.remove(player.getUUID());
            if (dishes != null) {
                pending.setDirty();
                dishes.forEach(dish -> learn(player, dish));
            }
            upgrade(player);
        }
        CookeryStatsNet.sendTo(player);
    }

    private static Pending pending(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(Pending::new, Pending::load, null), "cantonesedelight_pending_dishes");
    }

    // A chunk can stay ticking after its cook disconnects. Never credit the collector instead.
    private static final class Pending extends SavedData {
        final Map<UUID, Set<String>> entries = new HashMap<>();

        static Pending load(CompoundTag tag, HolderLookup.Provider lookup) {
            var data = new Pending();
            for (var row : tag.getList("Dishes", Tag.TAG_COMPOUND)) {
                var entry = (CompoundTag) row;
                String dish = entry.getString("Dish");
                if (entry.hasUUID("Cook") && DISHES.contains(dish))
                    data.entries.computeIfAbsent(entry.getUUID("Cook"), key -> new LinkedHashSet<>()).add(dish);
            }
            return data;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
            var rows = new ListTag();
            entries.forEach((cook, dishes) -> dishes.forEach(dish -> {
                var entry = new CompoundTag();
                entry.putUUID("Cook", cook);
                entry.putString("Dish", dish);
                rows.add(entry);
            }));
            tag.put("Dishes", rows);
            return tag;
        }
    }
}
