package dev.cfood.cantonesedelight.recipe;

import com.mojang.serialization.MapCodec;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

/** Carry cooked rice's bowl into the meal. Preserve any unrelated crafting remainders. */
public final class RiceBowlRecipe extends ShapelessRecipe {
    private static final ResourceLocation RICE = ResourceLocation.parse("farmersdelight:cooked_rice");

    private RiceBowlRecipe(ShapelessRecipe source) {
        // Vanilla shapeless recipes have a constant, registry-independent result.
        super(source.getGroup(), source.category(), source.getResultItem(null), source.getIngredients());
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
        for (int i = 0; i < input.size(); i++) {
            if (RICE.equals(BuiltInRegistries.ITEM.getKey(input.getItem(i).getItem()))) {
                remaining.set(i, ItemStack.EMPTY);
                break;
            }
        }
        return remaining;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModRecipes.RICE_BOWL.get(); }

    public static final class Serializer implements RecipeSerializer<RiceBowlRecipe> {
        @Override public MapCodec<RiceBowlRecipe> codec() {
            return SHAPELESS_RECIPE.codec().xmap(RiceBowlRecipe::new, recipe -> recipe);
        }
        @Override public StreamCodec<RegistryFriendlyByteBuf, RiceBowlRecipe> streamCodec() {
            return SHAPELESS_RECIPE.streamCodec().map(RiceBowlRecipe::new, recipe -> recipe);
        }
    }
}
