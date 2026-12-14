package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.world.CookeryStats.CookbookStats;
import java.util.UUID;

/** One request per open book. Never reuse a snapshot or a request ID across screens. */
final class CookeryStatsClient {
    private final UUID requestId = UUID.randomUUID();
    private final UUID owner;
    private CookbookStats snapshot;

    CookeryStatsClient(UUID owner) {
        this.owner = owner;
    }

    UUID requestId() {
        return requestId;
    }

    void accept(UUID replyId, UUID recipient, CookbookStats stats) {
        if (snapshot == null && requestId.equals(replyId) && owner.equals(recipient)) {
            snapshot = stats;
        }
    }

    CookbookStats get() {
        return snapshot;
    }
}
