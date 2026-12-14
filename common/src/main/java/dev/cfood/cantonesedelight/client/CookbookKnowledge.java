package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.mixin.client.ClientAdvancementsAccess;
import dev.cfood.cantonesedelight.world.CookbookStudy;
import net.minecraft.client.Minecraft;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import net.minecraft.world.item.ItemStack;

final class CookbookKnowledge {
    private CookbookKnowledge() {}

    static boolean learned(CookbookContent.Entry entry) {
        // Roast entries display a cut portion, but the criterion belongs to the whole roast.
        String path = entry.id().getPath();
        return entry.category() == CookbookContent.Category.PROCESSING
            || learned(path.substring(path.lastIndexOf('/') + 1));
    }

    private static boolean learned(String dish) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        var client = connection.getAdvancements();
        var goal = client.get(CookbookStudy.MASTER);
        if (goal == null) return false;
        var progress = ((ClientAdvancementsAccess) client).cantonesedelight$progress().get(goal);
        return CookbookStudy.known(progress, dish);
    }

    static boolean accessible(CookbookContent.Entry entry) {
        var player = Minecraft.getInstance().player;
        return player != null && (learned(entry) || CookbookStudy.carriesFullBook(player));
    }

    static boolean accessible(ItemStack result) {
        int index = CookbookStudy.index(result);
        if (index < 0) return false;
        var player = Minecraft.getInstance().player;
        return player != null && (learned(CookbookStudy.DISHES.get(index)) || CookbookStudy.carriesFullBook(player));
    }
}
