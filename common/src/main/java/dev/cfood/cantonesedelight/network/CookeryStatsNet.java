package dev.cfood.cantonesedelight.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.world.CookeryStats;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Registers and sends the cookery records snapshot. */
public final class CookeryStatsNet {
    private CookeryStatsNet() {}

    private static final SimpleNetworkManager NETWORK = SimpleNetworkManager.create(CantoneseDelight.MOD_ID);
    /** {@code registerS2C} installs the client receiver when running on a physical client. */
    public static final MessageType STATS = NETWORK.registerS2C("cookery_stats", CookeryStatsS2C::new);

    public static void init() {
        // On a dedicated server the simple manager skips registration entirely, yet the
        // outbound payload type still has to be known to encode snapshots. The legacy
        // entry point populates the same table Message.toPacket() reads; calling it only
        // on the server avoids registering the payload type twice on a client.
        if (Platform.getEnvironment() == Env.SERVER) registerOutboundPayloadType();
    }

    @SuppressWarnings({"removal", "deprecation"})
    private static void registerOutboundPayloadType() {
        NetworkManager.registerS2CPayloadType(STATS.getId(), List.of());
    }

    /** Sends the player's current snapshot; a no-op only when there is no player to send to. */
    public static void sendTo(ServerPlayer player) {
        if (player == null) return;
        new CookeryStatsS2C(CookeryStats.snapshot(player)).sendTo(player);
    }
}
