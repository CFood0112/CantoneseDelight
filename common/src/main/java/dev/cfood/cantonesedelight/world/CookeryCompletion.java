package dev.cfood.cantonesedelight.world;

import dev.cfood.cantonesedelight.CantoneseDelight;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class CookeryCompletion {
    private static final String THANKED = "cantonesedelight.thanked";
    // Only the shipped milestones count. Extra data-pack advancements cannot block the message.
    private static final List<ResourceLocation> REQUIRED = List.of(
        "root", "first_seasonings", "sausage_master", "cookbook_in_hand",
        "wok_hei", "self_taught_chef", "burnt_taboo", "cantonese_steam",
        "crispy_rice_essence", "siu_mei_chop", "dont_provoke_goose", "god_of_cookery"
    ).stream().map(path -> ResourceLocation.fromNamespaceAndPath(CantoneseDelight.MOD_ID, path)).toList();

    private CookeryCompletion() {}

    public static void onAward(ServerPlayer player, AdvancementHolder earned) {
        if (!REQUIRED.contains(earned.id()) || player.getTags().contains(THANKED)) return;
        var server = player.serverLevel().getServer();
        var progress = player.getAdvancements();
        for (var id : REQUIRED) {
            var milestone = server.getAdvancements().get(id);
            if (milestone == null || !progress.getOrStartProgress(milestone).isDone()) return;
        }
        player.addTag(THANKED);
        // The advancement event fires before vanilla posts its chat announcement.
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () ->
            server.getPlayerList().broadcastSystemMessage(
                Component.translatable("message.cantonesedelight.all_advancements"), false)));
    }
}
