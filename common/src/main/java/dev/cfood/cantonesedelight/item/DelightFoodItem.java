package dev.cfood.cantonesedelight.item;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

/** Shared consumption path; resolve one existing FD effect after registry bootstrap. */
public final class DelightFoodItem extends Item {
    public static final ResourceKey<MobEffect> NOURISHMENT=ResourceKey.create(Registries.MOB_EFFECT,ResourceLocation.parse("farmersdelight:nourishment"));
    public static final ResourceKey<MobEffect> COMFORT=ResourceKey.create(Registries.MOB_EFFECT,ResourceLocation.parse("farmersdelight:comfort"));
    private final ResourceKey<MobEffect> effect;
    private final int effectTicks;
    public DelightFoodItem(Properties properties,ResourceKey<MobEffect> effect,int effectTicks){
        super(properties);this.effect=effect;this.effectTicks=effectTicks;
    }
    public ResourceKey<MobEffect> delightEffect(){return effect;}
    public int delightEffectTicks(){return effectTicks;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> tooltip,TooltipFlag flag){
        if(!FoodEffectTooltip.enabled())return;
        // Read the real food data so data packs and future edits stay authoritative.
        FoodEffectTooltip.append(tooltip,stack.get(net.minecraft.core.component.DataComponents.FOOD));
        FoodEffectTooltip.appendKey(tooltip,effect,effectTicks);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity consumer){
        var result=super.finishUsingItem(stack,level,consumer);
        CookeryCompletion.checkTastings(consumer);
        if(!level.isClientSide){
            consumer.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(effect),effectTicks,0));
        }
        return result;
    }

    @Override public void onCraftedBy(ItemStack stack, Level level, net.minecraft.world.entity.player.Player player) {
        super.onCraftedBy(stack, level, player);
        dev.cfood.cantonesedelight.world.CookbookStudy.learnBowl(player, stack);
        // Crafted dishes (the rice bowls) count as made once here; eating or taking them never counts again.
        dev.cfood.cantonesedelight.world.CookeryStats.onCrafted(player, stack);
    }
}
