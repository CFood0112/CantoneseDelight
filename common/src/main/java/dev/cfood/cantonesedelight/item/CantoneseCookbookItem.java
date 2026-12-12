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
    private static Runnable clientOpener=()->{};
    public CantoneseCookbookItem(Properties properties){super(properties);}
    @Override public boolean isFoil(ItemStack stack){return true;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.translatable("tooltip.cantonesedelight.cantonese_cookbook").withStyle(ChatFormatting.GOLD,ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip.cantonesedelight.cantonese_cookbook.sub").withStyle(ChatFormatting.GRAY));
    }
    public static void setClientOpener(Runnable opener){clientOpener=Objects.requireNonNull(opener);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(level.isClientSide)clientOpener.run();
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
