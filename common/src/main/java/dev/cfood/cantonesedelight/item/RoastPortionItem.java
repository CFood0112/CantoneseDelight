package dev.cfood.cantonesedelight.item;

import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** Resolve FD's existing holder at consumption time, after both loaders finish registry bootstrap. */
public final class RoastPortionItem extends Item {
    private static final ResourceKey<MobEffect> NOURISHMENT=ResourceKey.create(Registries.MOB_EFFECT,ResourceLocation.parse("farmersdelight:nourishment"));
    private final int nourishmentTicks;
    public RoastPortionItem(Properties properties,int nourishmentTicks){super(properties);this.nourishmentTicks=nourishmentTicks;}
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity consumer){
        var result=super.finishUsingItem(stack,level,consumer);
        if(!level.isClientSide)consumer.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolderOrThrow(NOURISHMENT),nourishmentTicks,0));
        return result;
    }
}
