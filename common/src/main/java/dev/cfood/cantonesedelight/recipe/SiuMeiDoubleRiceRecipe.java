package dev.cfood.cantonesedelight.recipe;

import dev.cfood.cantonesedelight.item.SiuMeiPair;
import dev.cfood.cantonesedelight.item.SiuMeiRiceItem;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Two different siu mei portions + cooked rice + one leafy green, in any arrangement.
 * The two portions must differ, which is the only way to reach the 6 legal combinations.
 */
public final class SiuMeiDoubleRiceRecipe extends CustomRecipe {
    private static final ResourceLocation COOKED_RICE = ResourceLocation.parse("farmersdelight:cooked_rice");
    private static final TagKey<net.minecraft.world.item.Item> LEAFY_GREENS =
        TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.parse("cantonesedelight:leafy_greens"));

    public SiuMeiDoubleRiceRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return assembleParts(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        var parts = assembleParts(input);
        return parts == null ? ItemStack.EMPTY : SiuMeiRiceItem.of(parts);
    }

    /** Returns the normalized pair, or null when the grid is not exactly one legal combination. */
    private static SiuMeiPair assembleParts(CraftingInput input) {
        var portions = new ArrayList<ResourceLocation>(2);
        boolean rice = false;
        boolean greens = false;
        for (int i = 0; i < input.size(); i++) {
            var stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getCount() != 1) return null;
            var portion = SiuMeiRiceItem.portionOf(stack);
            if (portion != null) {
                // Two identical portions are rejected here, so only the 6 real pairings exist.
                if (portions.size() >= 2 || portions.contains(portion)) return null;
                portions.add(portion);
                continue;
            }
            if (!rice && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(COOKED_RICE)) {
                rice = true;
                continue;
            }
            if (!greens && stack.is(LEAFY_GREENS)) {
                greens = true;
                continue;
            }
            return null;
        }
        if (portions.size() != 2 || !rice || !greens) return null;
        return SiuMeiPair.of(portions.get(0), portions.get(1));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // The bowl is the container of the finished dish; nothing else leaves a remainder.
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SIU_MEI_DOUBLE_RICE_SERIALIZER.get();
    }

    /** Exposed for the Cookbook, which shows the 6 legal pairings without executing the recipe. */
    public static List<ResourceLocation> portions() {
        return List.copyOf(SiuMeiRiceItem.PORTIONS);
    }
}
