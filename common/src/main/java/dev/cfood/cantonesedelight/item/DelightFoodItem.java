package dev.cfood.cantonesedelight.item;

import net.minecraft.ChatFormatting;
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
    /** Optional ActionBar line shown to the eater, e.g. the Sorrowful Soul Rice easter egg. */
    private final String actionBarKey;
    public DelightFoodItem(Properties properties,ResourceKey<MobEffect> effect,int effectTicks){this(properties,effect,effectTicks,null);}
    public DelightFoodItem(Properties properties,ResourceKey<MobEffect> effect,int effectTicks,String actionBarKey){
        super(properties);this.effect=effect;this.effectTicks=effectTicks;this.actionBarKey=actionBarKey;
    }
    public ResourceKey<MobEffect> delightEffect(){return effect;}
    public int delightEffectTicks(){return effectTicks;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> tooltip,TooltipFlag flag){
        String key=effect.equals(COMFORT)?"tooltip.cantonesedelight.dish.comfort":"tooltip.cantonesedelight.dish.nourishment";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC));
        if(!FoodEffectTooltip.enabled())return;
        // Read the real food data so data packs and future edits stay authoritative.
        FoodEffectTooltip.append(tooltip,stack.get(net.minecraft.core.component.DataComponents.FOOD));
        FoodEffectTooltip.appendKey(tooltip,effect,effectTicks);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity consumer){
        var result=super.finishUsingItem(stack,level,consumer);
        if(!level.isClientSide){
            consumer.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(effect),effectTicks,0));
            if(actionBarKey!=null&&consumer instanceof net.minecraft.server.level.ServerPlayer player)
                player.displayClientMessage(Component.translatable(actionBarKey),true);
        }
        return result;
    }
}
