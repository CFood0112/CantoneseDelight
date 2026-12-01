package dev.cfood.cantonesedelight.audit.mixin;

import net.minecraft.server.players.PlayerList;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

/** Audit-only access: NeoForge exposes an unmodifiable public player-list view. */
@Mixin(PlayerList.class)
public interface SoundAuditPlayers {
    @Accessor("players") List<ServerPlayer> cantonesedelight$soundAuditPlayers();
}
