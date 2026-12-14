package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.world.CookeryStats;

/**
 * Last cookery snapshot sent by the server for the local player. The screen only ever
 * renders this cache; with no packet yet it shows a loading placeholder instead of
 * trying to read server-side data on the client.
 */
public final class CookeryStatsClient {
    private CookeryStatsClient() {}

    private static volatile CookeryStats.CookbookStats current;

    public static void set(net.minecraft.world.entity.player.Player recipient, CookeryStats.CookbookStats stats) {
        if (recipient == null || recipient != net.minecraft.client.Minecraft.getInstance().player) return;
        current = stats;
    }

    public static CookeryStats.CookbookStats get() {
        return current;
    }

    public static boolean received() {
        return current != null;
    }

    public static void clear() {
        current = null;
    }
}
