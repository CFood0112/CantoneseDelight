package dev.cfood.cantonesedelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;
import java.util.Objects;

/** Dedicated-safe item: the callback is installed exclusively by existing client initialization. */
public final class CantoneseCookbookItem extends Item {
    private static java.util.function.Consumer<Boolean> clientOpener = tattered -> {};
    private final boolean tattered;
    public CantoneseCookbookItem(Properties properties){this(properties, false);}
    public CantoneseCookbookItem(Properties properties, boolean tattered){super(properties);this.tattered=tattered;}
    @Override public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity owner, int slot, boolean selected) {
        if (tattered && owner instanceof net.minecraft.server.level.ServerPlayer player && player.tickCount % 20 == 0)
            dev.cfood.cantonesedelight.world.CookbookStudy.upgrade(player);
    }
    @Override public boolean isFoil(ItemStack stack){return !tattered;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.translatable(tattered ? "tooltip.cantonesedelight.tattered_cookbook" : "tooltip.cantonesedelight.cantonese_cookbook").withStyle(ChatFormatting.GOLD,ChatFormatting.ITALIC));
    }
    public static void setClientOpener(java.util.function.Consumer<Boolean> opener){clientOpener=Objects.requireNonNull(opener);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(level.isClientSide)clientOpener.accept(tattered);
        // The full book's records page renders a server snapshot; send it on every open so the
        // cache is fresh even if the player cooked while the book was closed.
        else if(!tattered&&player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
            dev.cfood.cantonesedelight.network.CookeryStatsNet.sendTo(serverPlayer);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
