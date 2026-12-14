package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

public final class CookeryCompletion {
    private static final String THANKED = "cantonesedelight.thanked";
    // Only the shipped milestones count. Extra data-pack advancements cannot block the message.
    private static final List<ResourceLocation> REQUIRED = List.of(
        "root", "first_seasonings", "sausage_master", "cookbook_in_hand",
        "wok_hei", "self_taught_chef", "burnt_taboo", "cantonese_steam",
        "crispy_rice_essence", "siu_mei_chop", "dont_provoke_goose", "god_of_cookery", "master_chef"
    ).stream().map(path -> ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, path)).toList();

    private CookeryCompletion() {}

    private static final class Overflow extends SavedData {
        private final HashSet<UUID> players = new HashSet<>();

        static Overflow load(CompoundTag tag, HolderLookup.Provider lookup) {
            var data = new Overflow();
            for (var id : tag.getList("Players", Tag.TAG_INT_ARRAY)) {
                if (((net.minecraft.nbt.IntArrayTag) id).size() == 4) data.players.add(NbtUtils.loadUUID(id));
            }
            return data;
        }

        @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
            var list = new ListTag();
            players.forEach(id -> list.add(NbtUtils.createUUID(id)));
            tag.put("Players", list);
            return tag;
        }
    }

    public static void onAward(ServerPlayer player, AdvancementHolder earned) {
        if (!REQUIRED.contains(earned.id()) || player.getTags().contains(THANKED)) return;
        var server = player.serverLevel().getServer();
        var progress = player.getAdvancements();
        for (var id : REQUIRED) {
            var milestone = server.getAdvancements().get(id);
            if (milestone == null || !progress.getOrStartProgress(milestone).isDone()) return;
        }
        // World-owned fallback for players who exhausted vanilla's entity-tag limit.
        var overflow = server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(Overflow::new, Overflow::load, null), "cantonesedelight_thanked");
        if (overflow.players.contains(player.getUUID())) return;
        if (!player.addTag(THANKED)) {
            overflow.players.add(player.getUUID());
            overflow.setDirty();
        }
        // The advancement event fires before vanilla posts its chat announcement.
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () ->
            server.getPlayerList().broadcastSystemMessage(
                Component.translatable("message.cantonesedelight.all_advancements"), false)));
    }
}
