package dev.cfood.cantonesedelight.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/** Burnt wok dish: edible at any hunger with unpredictable Cantonese kitchen-disaster outcomes. */
public final class BurntMessItem extends Item {
    public BurntMessItem(Properties properties) {
        super(properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0).alwaysEdible().build()));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cantonesedelight.burnt_mess").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        ItemStack result = super.finishUsingItem(stack, level, consumer);
        if (!level.isClientSide) {
            int roll = level.random.nextInt(100);
            if (roll < 30) {
                // 30%: Choking charcoal smoke — nausea + hunger + 1 generic damage
                consumer.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160, 0));
                consumer.hurt(consumer.damageSources().generic(), 1.0F);
            } else if (roll < 52) {
                // 22%: Pitch-black bitterness — brief blindness + slowness
                consumer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 0));
            } else if (roll < 72) {
                // 20%: Upset stomach — short poison + weakness
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
            } else if (roll < 87) {
                // 15%: Chaotic wok-hei rush — speed + jump boost + hunger
                consumer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
            } else if (roll < 95) {
                // 8%: Forged by fire — fire resistance + haste
                consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0));
            } else {
                // 5%: Rare "Dark God of Cookery" miracle — glowing + luck + absorption
                consumer.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 0));
            }
        }
        return result;
    }
}
