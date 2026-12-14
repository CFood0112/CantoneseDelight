package dev.cfood.cantonesedelight.item;

import dev.cfood.cantonesedelight.world.CookeryCompletion;
import dev.cfood.cantonesedelight.registry.ModDataComponents;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.Set;

/**
 * Rice bowl whose buffs come from the two portions recorded in {@link ModDataComponents#SIU_MEI_PAIR}.
 * Nothing is granted when the component is missing, so a plain item can never fake the pair.
 */
public final class SiuMeiRiceItem extends Item {
    /** The only portions accepted as siu mei; a data pack cannot widen the buff source. */
    public static final Set<ResourceLocation> PORTIONS = Set.of(
        key("roast_goose_portion"),
        key("roast_chicken_portion"),
        key("crispy_roast_pork_portion"),
        key("char_siu_portion"));

    public SiuMeiRiceItem(Properties properties) {
        super(properties);
    }

    public static ResourceLocation key(String path) {
        return ResourceLocation.fromNamespaceAndPath("cantonesedelight", path);
    }

    /** Portion id for a stack, or null when the stack is not a recognized siu mei portion. */
    public static ResourceLocation portionOf(ItemStack stack) {
        if (stack.isEmpty()) return null;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return PORTIONS.contains(id) ? id : null;
    }

    public static ItemStack of(SiuMeiPair pair) {
        var stack = new ItemStack(ModItems.SIU_MEI_DOUBLE_RICE.get());
        stack.set(ModDataComponents.SIU_MEI_PAIR.get(), pair);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, TooltipFlag flag) {
        var pair = stack.get(ModDataComponents.SIU_MEI_PAIR.get());
        if (pair == null) return;
        tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.cantonesedelight.double_rice",
            nameOf(pair.first()), nameOf(pair.second())).withStyle(net.minecraft.ChatFormatting.GOLD));
        if (!FoodEffectTooltip.enabled()) return;
        int longestNourishment = 0;
        for (var id : pair.ids()) {
            if (!PORTIONS.contains(id)) continue;
            var item = BuiltInRegistries.ITEM.get(id);
            FoodEffectTooltip.append(tooltip, new ItemStack(item).get(DataComponents.FOOD));
            if (item instanceof DelightFoodItem delight) {
                longestNourishment = Math.max(longestNourishment, delight.delightEffectTicks());
            }
        }
        FoodEffectTooltip.appendKey(tooltip, DelightFoodItem.NOURISHMENT, longestNourishment);
    }

    private static net.minecraft.network.chat.Component nameOf(ResourceLocation id) {
        // The combo line names the two roasts, not the portion items ("烧鸡 · 烧鹅", not "例牌烧鸡 · 例牌烧鹅").
        return net.minecraft.network.chat.Component.translatable("tooltip.cantonesedelight.siu_mei." + id.getPath());
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        var pair = stack.get(ModDataComponents.SIU_MEI_PAIR.get());
        var result = super.finishUsingItem(stack, level, consumer);
        CookeryCompletion.checkTastings(consumer);
        if (!level.isClientSide && pair != null) applyPair(consumer, pair);
        return result;
    }

    private static void applyPair(LivingEntity consumer, SiuMeiPair pair) {
        int longestNourishment = 0;
        for (var id : pair.ids()) {
            if (!PORTIONS.contains(id)) continue;
            var item = BuiltInRegistries.ITEM.get(id);
            var sample = new ItemStack(item);
            var food = sample.get(DataComponents.FOOD);
            if (food != null) {
                for (var possible : food.effects()) consumer.addEffect(new MobEffectInstance(possible.effect()));
            }
            if (item instanceof DelightFoodItem delight) {
                longestNourishment = Math.max(longestNourishment, delight.delightEffectTicks());
            }
        }
        int nourishment = longestNourishment;
        if (nourishment > 0) {
            BuiltInRegistries.MOB_EFFECT.getHolder(DelightFoodItem.NOURISHMENT)
                .ifPresent(effect -> consumer.addEffect(new MobEffectInstance(effect, nourishment, 0)));
        }
    }

    @Override public void onCraftedBy(ItemStack stack, Level level, net.minecraft.world.entity.player.Player player) {
        super.onCraftedBy(stack, level, player);
        if (stack.has(ModDataComponents.SIU_MEI_PAIR.get())) CookeryCompletion.award(player, "double_rice");
        dev.cfood.cantonesedelight.world.CookbookStudy.learnBowl(player, stack);
        // Plated rice bowls count as one crafted dish; they never add to the whole-roast siu mei count.
        dev.cfood.cantonesedelight.world.CookeryStats.onCrafted(player, stack);
    }
}
