package dev.cfood.cantonesedelight.network;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.world.CookeryStats;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import java.util.UUID;

/** The client supplies only a correlation ID. The connection determines whose ledger to read. */
public final class CookeryStatsRequest extends BaseC2SMessage {
    private final UUID requestId;

    public CookeryStatsRequest(UUID requestId) {
        this.requestId = requestId;
    }

    CookeryStatsRequest(RegistryFriendlyByteBuf buf) {
        this(buf.readUUID());
    }

    @Override public MessageType getType() {
        return CookeryStatsNet.REQUEST;
    }

    @Override public void write(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(requestId);
    }

    @Override public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            if (!(context.getPlayer() instanceof ServerPlayer player) || !player.isAlive()
                    || player.server.getPlayerList().getPlayer(player.getUUID()) != player
                    || !player.isHolding(ModItems.CANTONESE_COOKBOOK.get())) return;
            new CookeryStatsS2C(requestId, player.getUUID(), CookeryStats.snapshot(player)).sendTo(player);
        });
    }
}
