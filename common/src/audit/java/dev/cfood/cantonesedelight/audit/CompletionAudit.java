package dev.cfood.cantonesedelight.audit;

import com.mojang.authlib.GameProfile;
import dev.cfood.cantonesedelight.audit.mixin.SoundAuditPlayers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

final class CompletionAudit {
    private static final class Listener extends ServerPlayer {
        int messages;

        Listener(MinecraftServer server, String name) {
            super(server, server.overworld(), new GameProfile(UUID.randomUUID(), name), ClientInformation.createDefault());
            var transport = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
            new io.netty.channel.embedded.EmbeddedChannel(transport);
            connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(server, transport, this,
                net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(), false));
        }

        @Override public void sendSystemMessage(Component text, boolean overlay) {
            if (!overlay && text.getContents() instanceof TranslatableContents translation
                && translation.getKey().equals("message.cantonesedelight.all_advancements")) messages++;
        }
    }

    private static void flushAnnouncements(MinecraftServer server) {
        var barrier = new java.util.concurrent.CompletableFuture<Void>();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> barrier.complete(null)));
        server.managedBlock(barrier::isDone);
    }

    static void verify(MinecraftServer server) {
        var players = ((SoundAuditPlayers) server.getPlayerList()).cantonesedelight$soundAuditPlayers();
        var first = new Listener(server, "ChefA");
        var second = new Listener(server, "ChefB");
        for (int i = 0; i < 1024; i++) second.addTag("full_" + i);
        Gate1Audit.require(!second.addTag("overflow"), "test player has exhausted vanilla tags");
        players.add(first);
        players.add(second);
        try {
            var milestones = server.getAdvancements().getAllAdvancements().stream()
                .filter(a -> a.id().getNamespace().equals("cantonesedelight")).toList();
            Gate1Audit.require(milestones.size() == 12, "all 12 milestones loaded");
            int expected = 0;
            for (var chef : java.util.List.of(first, second)) {
                String last = chef == first ? "self_taught_chef" : "god_of_cookery";
                var progress = chef.getAdvancements();
                var finalEntry = milestones.stream().filter(a -> a.id().getPath().equals(last)).findFirst().orElseThrow();
                for (var entry : milestones) {
                    if (entry.equals(finalEntry)) continue;
                    for (var criterion : entry.value().criteria().keySet()) progress.award(entry, criterion);
                }
                var criteria = finalEntry.value().criteria().keySet().iterator();
                String remaining = criteria.next();
                while (criteria.hasNext()) progress.award(finalEntry, criteria.next());
                Gate1Audit.require(first.messages == expected && second.messages == expected, "no premature thanks");
                progress.award(finalEntry, remaining);
                flushAnnouncements(server);
                expected++;
                Gate1Audit.require(first.messages == expected && second.messages == expected, "both receive thanks for " + last);
                progress.revoke(finalEntry, remaining);
                progress.award(finalEntry, remaining);
                flushAnnouncements(server);
                Gate1Audit.require(first.messages == expected && second.messages == expected, "no duplicate after re-award");
            }
        } finally {
            players.remove(first);
            players.remove(second);
        }
    }
}
