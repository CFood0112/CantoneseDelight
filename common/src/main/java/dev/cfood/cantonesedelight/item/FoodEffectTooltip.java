package dev.cfood.cantonesedelight.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodProperties;

import java.util.List;
import java.util.function.Supplier;

/**
 * Vanilla-format effect lines for our food, following the Farmers' Delight tooltip switch.
 * The switch is read reflectively so common code never links against a platform-specific config class.
 */
public final class FoodEffectTooltip {
    private static final String FARMERS_DELIGHT_CONFIG = "vectorwing.farmersdelight.common.Configuration";
    private static Boolean farmersDelightEnabled;

    private FoodEffectTooltip() {}

    /** True unless Farmers' Delight is installed and has the food effect tooltip turned off. */
    public static boolean enabled() {
        if (farmersDelightEnabled != null) return farmersDelightEnabled;
        boolean value = true;
        try {
            var field = Class.forName(FARMERS_DELIGHT_CONFIG).getField("ENABLE_FOOD_EFFECT_TOOLTIP");
            if (field.get(null) instanceof Supplier<?> supplier && supplier.get() instanceof Boolean flag) value = flag;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            // Absent or renamed: keep showing real effects instead of silently hiding them.
        }
        farmersDelightEnabled = value;
        return value;
    }

    public static void append(List<Component> tooltip, FoodProperties food) {
        if (food == null) return;
        for (var possible : food.effects()) append(tooltip, possible.effect());
    }

    public static void append(List<Component> tooltip, MobEffectInstance instance) {
        if (instance == null) return;
        var effect = instance.getEffect().value();
        var line = effect.getDisplayName().copy();
        if (instance.getAmplifier() > 0) {
            line = Component.translatable("potion.withAmplifier", line,
                Component.translatable("potion.potency." + instance.getAmplifier()));
        }
        if (instance.getDuration() > 20) {
            line = Component.translatable("potion.withDuration", line,
                MobEffectUtil.formatDuration(instance, 1.0F, 20.0F));
        }
        tooltip.add(line.withStyle(instance.getEffect().value().getCategory().getTooltipFormatting()));
    }

    /** Farmers' Delight nourishment/comfort, stored as a key plus tick count rather than an instance. */
    public static void appendKey(List<Component> tooltip, ResourceKey<MobEffect> key, int ticks) {
        if (key == null || ticks <= 0) return;
        BuiltInRegistries.MOB_EFFECT.getHolder(key)
            .ifPresent(holder -> append(tooltip, new MobEffectInstance(holder, ticks, 0)));
    }
}
