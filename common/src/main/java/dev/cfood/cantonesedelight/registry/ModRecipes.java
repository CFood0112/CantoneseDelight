package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.recipe.FermentingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.*;

public final class ModRecipes {
    private static final DeferredRegister<RecipeType<?>> TYPES=DeferredRegister.create("cantonesedelight",Registries.RECIPE_TYPE);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS=DeferredRegister.create("cantonesedelight",Registries.RECIPE_SERIALIZER);
    public static final RegistrySupplier<RecipeType<FermentingRecipe>> FERMENTING=TYPES.register("fermenting",()->new RecipeType<>(){public String toString(){return "cantonesedelight:fermenting";}});
    public static final RegistrySupplier<RecipeSerializer<FermentingRecipe>> SERIALIZER=SERIALIZERS.register("fermenting",FermentingRecipe.Serializer::new);
    public static void register(){TYPES.register();SERIALIZERS.register();}
    private ModRecipes(){}
}
