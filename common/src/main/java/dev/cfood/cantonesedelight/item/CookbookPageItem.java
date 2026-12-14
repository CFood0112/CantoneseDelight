package dev.cfood.cantonesedelight.item;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.world.CookbookStudy;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public final class CookbookPageItem extends Item {
    public CookbookPageItem(Properties properties) { super(properties); }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cantonesedelight.cookbook_torn_page"));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && CookbookStudy.studyPage(serverPlayer)) {
            stack.consume(1, player);
            CookeryCompletion.award(player, "study_page");
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
