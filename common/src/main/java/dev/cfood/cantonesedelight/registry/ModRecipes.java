package dev.cfood.cantonesedelight.registry;

import dev.architectury.registry.registries.*;
import dev.cfood.cantonesedelight.recipe.FermentingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.*;

public final class ModRecipes {
    private static final DeferredRegister<RecipeType<?>> TYPES=DeferredRegister.create("cantonesedelight",Registries.RECIPE_TYPE);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS=DeferredRegister.create("cantonesedelight",Registries.RECIPE_SERIALIZER);
    public static final RegistrySupplier<RecipeType<dev.cfood.cantonesedelight.recipe.WokRecipe>> WOK_COOKING=TYPES.register("wok_cooking",()->new RecipeType<>(){public String toString(){return "cantonesedelight:wok_cooking";}});
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.WokRecipe>> WOK_SERIALIZER=SERIALIZERS.register("wok_cooking",dev.cfood.cantonesedelight.recipe.WokRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeType<dev.cfood.cantonesedelight.recipe.ClayPotRecipe>> CLAY_POT_COOKING=TYPES.register("clay_pot_cooking",()->new RecipeType<>(){public String toString(){return "cantonesedelight:clay_pot_cooking";}});
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.ClayPotRecipe>> CLAY_POT_SERIALIZER=SERIALIZERS.register("clay_pot_cooking",dev.cfood.cantonesedelight.recipe.ClayPotRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeType<dev.cfood.cantonesedelight.recipe.SteamingRecipe>> STEAMING=TYPES.register("steaming",()->new RecipeType<>(){public String toString(){return "cantonesedelight:steaming";}});
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.SteamingRecipe>> STEAMING_SERIALIZER=SERIALIZERS.register("steaming",dev.cfood.cantonesedelight.recipe.SteamingRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeType<dev.cfood.cantonesedelight.recipe.RoastingRecipe>> ROASTING=TYPES.register("roasting",()->new RecipeType<>(){public String toString(){return "cantonesedelight:roasting";}});
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.RoastingRecipe>> ROASTING_SERIALIZER=SERIALIZERS.register("roasting",dev.cfood.cantonesedelight.recipe.RoastingRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeType<FermentingRecipe>> FERMENTING=TYPES.register("fermenting",()->new RecipeType<>(){public String toString(){return "cantonesedelight:fermenting";}});
    public static final RegistrySupplier<RecipeSerializer<FermentingRecipe>> SERIALIZER=SERIALIZERS.register("fermenting",FermentingRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeType<dev.cfood.cantonesedelight.recipe.OilPressingRecipe>> OIL_PRESSING=TYPES.register("oil_pressing",()->new RecipeType<>(){public String toString(){return "cantonesedelight:oil_pressing";}});
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.OilPressingRecipe>> OIL_SERIALIZER=SERIALIZERS.register("oil_pressing",dev.cfood.cantonesedelight.recipe.OilPressingRecipe.Serializer::new);
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.RiceBowlRecipe>> RICE_BOWL =
        SERIALIZERS.register("rice_bowl", dev.cfood.cantonesedelight.recipe.RiceBowlRecipe.Serializer::new);
    // v1.2: the double rice bowl needs a component, which a plain shapeless recipe cannot attach.
    public static final RegistrySupplier<RecipeSerializer<dev.cfood.cantonesedelight.recipe.SiuMeiDoubleRiceRecipe>> SIU_MEI_DOUBLE_RICE_SERIALIZER=SERIALIZERS.register("siu_mei_double_rice",
        ()->new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(dev.cfood.cantonesedelight.recipe.SiuMeiDoubleRiceRecipe::new));
    public static void register(){TYPES.register();SERIALIZERS.register();}
    private ModRecipes(){}
}
