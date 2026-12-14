package dev.cfood.cantonesedelight.world;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player cookery ledger behind the full Cookbook's "Cookery Records" page.
 * It is purely a record of what a player has cooked and learned; nothing here
 * feeds back into gameplay.
 *
 * <p>Every number is keyed by player UUID in overworld {@link SavedData}, so swapping
 * cookbooks, relogging and changing dimension all keep the same ledger. Cooking
 * completion is credited to the batch's {@code cook}, never to whoever takes the
 * finished dish, so serving a clay pot one bowl at a time or collecting a roast from
 * the oven cannot count twice.</p>
 */
public final class CookeryStats {
    private CookeryStats() {}

    private static final String DATA_NAME = "cantonesedelight_cookery_stats";

    /** Whole roasts only: cutting them into portions and plated rice bowls never count again. */
    public static final Set<String> WHOLE_ROASTS = Set.of(
        "roast_goose", "roast_chicken", "crispy_roast_pork", "char_siu");

    /** Immutable wire/UI snapshot taken on the server; every value is already a display number or dish id. */
    public record CookbookStats(int mastered, int totalDishes, int stirs, int siuMei, int burnt,
                                String bestDish, int bestCount, String firstLearned,
                                long startedDay, boolean legacyStart, int totalAvailable) {
        public CookbookStats {
            bestDish = bestDish == null ? "" : bestDish;
            firstLearned = firstLearned == null ? "" : firstLearned;
        }
    }

    /** Mutable per-player record; only touched on the server thread. */
    private static final class Ledger {
        int totalDishes;
        int stirs;
        int siuMei;
        int burnt;
        final Map<String, Integer> dishCounts = new HashMap<>();
        String firstLearned = "";
        long startedDay;
        boolean legacyStart;
        // The ledger was created by a batch completing while the cook was offline; the
        // old-save flag is resolved when that player next joins and their progress is known.
        boolean offlineCreated;
    }

    private static final class Data extends SavedData {
        private final Map<UUID, Ledger> ledgers = new HashMap<>();

        static Data load(CompoundTag tag, HolderLookup.Provider lookup) {
            var data = new Data();
            for (var row : tag.getList("Players", Tag.TAG_COMPOUND)) {
                var entry = (CompoundTag) row;
                if (!entry.hasUUID("Player")) continue;
                var ledger = new Ledger();
                ledger.totalDishes = Math.max(0, entry.getInt("TotalDishes"));
                ledger.stirs = Math.max(0, entry.getInt("Stirs"));
                ledger.siuMei = Math.max(0, entry.getInt("SiuMei"));
                ledger.burnt = Math.max(0, entry.getInt("Burnt"));
                var counts = entry.getCompound("DishCounts");
                for (var dish : counts.getAllKeys()) {
                    int count = counts.getInt(dish);
                    if (count > 0 && CookbookStudy.DISHES.contains(dish)) ledger.dishCounts.put(dish, count);
                }
                String first = entry.getString("FirstLearned");
                ledger.firstLearned = CookbookStudy.DISHES.contains(first) ? first : "";
                ledger.startedDay = Math.max(0L, entry.getLong("StartedDay"));
                ledger.legacyStart = entry.getBoolean("LegacyStart");
                ledger.offlineCreated = entry.getBoolean("OfflineCreated");
                data.ledgers.put(entry.getUUID("Player"), ledger);
            }
            return data;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
            var rows = new ListTag();
            ledgers.forEach((player, ledger) -> {
                var entry = new CompoundTag();
                entry.putUUID("Player", player);
                entry.putInt("TotalDishes", ledger.totalDishes);
                entry.putInt("Stirs", ledger.stirs);
                entry.putInt("SiuMei", ledger.siuMei);
                entry.putInt("Burnt", ledger.burnt);
                var counts = new CompoundTag();
                ledger.dishCounts.forEach((dish, count) -> {
                    if (count > 0) counts.putInt(dish, count);
                });
                entry.put("DishCounts", counts);
                entry.putString("FirstLearned", ledger.firstLearned);
                entry.putLong("StartedDay", ledger.startedDay);
                entry.putBoolean("LegacyStart", ledger.legacyStart);
                entry.putBoolean("OfflineCreated", ledger.offlineCreated);
                rows.add(entry);
            });
            tag.put("Players", rows);
            return tag;
        }
    }

    private static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(Data::new, Data::load, null), DATA_NAME);
    }

    private static long currentDay(MinecraftServer server) {
        return Math.max(0L, server.overworld().getDayTime() / 24000L);
    }

    /** Existing ledger for a player who is online, creating or upgrading it as needed. */
    private static Ledger ensure(Data data, ServerPlayer player) {
        var ledger = data.ledgers.get(player.getUUID());
        if (ledger == null) {
            ledger = new Ledger();
            ledger.startedDay = currentDay(player.server);
            ledger.legacyStart = CookbookStudy.knownCount(player) > 0;
            data.ledgers.put(player.getUUID(), ledger);
            data.setDirty();
        } else if (ledger.offlineCreated) {
            ledger.offlineCreated = false;
            // Any dish already known at this point predates the ledger, so it is an old-save ledger.
            if (CookbookStudy.knownCount(player) > 0) ledger.legacyStart = true;
            data.setDirty();
        }
        return ledger;
    }

    /** Existing ledger for a UUID event whose cook may be offline; unknown history is resolved on next join. */
    private static Ledger ensure(Data data, MinecraftServer server, UUID cook) {
        var ledger = data.ledgers.get(cook);
        if (ledger != null) return ledger;
        ledger = new Ledger();
        ledger.startedDay = currentDay(server);
        var online = server.getPlayerList().getPlayer(cook);
        if (online != null) ledger.legacyStart = CookbookStudy.knownCount(online) > 0;
        else ledger.offlineCreated = true;
        data.ledgers.put(cook, ledger);
        data.setDirty();
        return ledger;
    }

    private static String dishId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        int index = CookbookStudy.index(stack);
        return index < 0 ? "" : CookbookStudy.DISHES.get(index);
    }

    /**
     * Creates or repairs the player's ledger. Safe to call from any online-player hook;
     * also settles an offline-created ledger's old-save flag against known progress.
     */
    public static void ensure(ServerPlayer player) {
        if (player == null) return;
        ensure(data(player.server), player);
    }

    /** Called from {@code CookbookStudy.onJoin} before pending awards are replayed. */
    public static void onJoin(ServerPlayer player) {
        ensure(player);
    }

    /** Counts one effective spatula stir: stage one and stage two each count once. */
    public static void onStir(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        var data = data(serverPlayer.server);
        ensure(data, serverPlayer).stirs++;
        data.setDirty();
    }

    /** Counts one burnt batch, once, on the OVERCOOKING to BURNT transition. */
    public static void onBurnt(Level level, UUID cook) {
        if (cook == null || level == null || level.isClientSide) return;
        var server = level.getServer();
        if (server == null) return;
        var data = data(server);
        ensure(data, server, cook).burnt++;
        data.setDirty();
    }

    /**
     * Counts one dish at the shared cooking completion hook. Whole roasts also add a
     * siu mei success; crafted rice bowls use {@link #onCrafted} instead.
     */
    public static void onDishFinished(Level level, UUID cook, String dish) {
        if (cook == null || dish == null || dish.isEmpty() || level == null || level.isClientSide) return;
        var server = level.getServer();
        if (server == null) return;
        var data = data(server);
        var ledger = ensure(data, server, cook);
        ledger.totalDishes++;
        ledger.dishCounts.merge(dish, 1, Integer::sum);
        if (WHOLE_ROASTS.contains(dish)) ledger.siuMei++;
        data.setDirty();
    }

    /** Counts one crafted dish (the five rice bowls); reading or eating it never counts again. */
    public static void onCrafted(Player player, ItemStack stack) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        String dish = dishId(stack);
        if (dish.isEmpty()) return;
        var data = data(serverPlayer.server);
        var ledger = ensure(data, serverPlayer);
        ledger.totalDishes++;
        ledger.dishCounts.merge(dish, 1, Integer::sum);
        data.setDirty();
    }

    /**
     * Records the first dish a player ever learns. Reading a torn page only reaches here,
     * so it never changes the cooking counters. A player who already knew dishes before
     * the ledger existed keeps an empty first-learned entry ("before tracking began").
     */
    public static void onLearned(ServerPlayer player, String dish, int knownBefore) {
        if (player == null || dish == null || dish.isEmpty()) return;
        var data = data(player.server);
        var ledger = ensure(data, player);
        if (knownBefore == 0 && ledger.firstLearned.isEmpty()) {
            ledger.firstLearned = dish;
            data.setDirty();
        }
    }

    /** Server-side snapshot for the records page; ensures the ledger exists. */
    public static CookbookStats snapshot(ServerPlayer player) {
        var data = data(player.server);
        var ledger = ensure(data, player);
        int mastered = CookbookStudy.knownCount(player);
        String bestDish = "";
        int bestCount = 0;
        // Iterating DISHES order makes ties resolve to the earlier dish.
        for (String dish : CookbookStudy.DISHES) {
            int count = ledger.dishCounts.getOrDefault(dish, 0);
            if (count > bestCount) {
                bestCount = count;
                bestDish = dish;
            }
        }
        return new CookbookStats(mastered, ledger.totalDishes, ledger.stirs, ledger.siuMei, ledger.burnt,
            bestDish, bestCount, ledger.firstLearned, ledger.startedDay, ledger.legacyStart,
            CookbookStudy.DISHES.size());
    }
}
