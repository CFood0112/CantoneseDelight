package dev.cfood.cantonesedelight.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.cfood.cantonesedelight.client.CookeryStatsClient;
import dev.cfood.cantonesedelight.world.CookeryStats;
import net.minecraft.network.RegistryFriendlyByteBuf;

/** Server-to-client snapshot of the local player's cookery records. */
public final class CookeryStatsS2C extends BaseS2CMessage {
    private final CookeryStats.CookbookStats stats;

    public CookeryStatsS2C(CookeryStats.CookbookStats stats) {
        this.stats = stats;
    }

    /** {@code MessageDecoder} constructor used by the Architectury simple network manager. */
    public CookeryStatsS2C(RegistryFriendlyByteBuf buf) {
        this(new CookeryStats.CookbookStats(
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readInt(),
            buf.readUtf(),
            buf.readInt(),
            buf.readUtf(),
            buf.readLong(),
            buf.readBoolean(),
            buf.readInt()));
    }

    @Override public MessageType getType() {
        return CookeryStatsNet.STATS;
    }

    @Override public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(stats.mastered());
        buf.writeInt(stats.totalDishes());
        buf.writeInt(stats.stirs());
        buf.writeInt(stats.siuMei());
        buf.writeInt(stats.burnt());
        buf.writeUtf(stats.bestDish());
        buf.writeInt(stats.bestCount());
        buf.writeUtf(stats.firstLearned());
        buf.writeLong(stats.startedDay());
        buf.writeBoolean(stats.legacyStart());
        buf.writeInt(stats.totalAvailable());
    }

    @Override public void handle(NetworkManager.PacketContext context) {
        // The simple manager already queues decode/handle on the client thread; queueing
        // again keeps the cache write on the client thread even if that ever changes.
        var recipient = context.getPlayer();
        context.queue(() -> CookeryStatsClient.set(recipient, stats));
    }
}
