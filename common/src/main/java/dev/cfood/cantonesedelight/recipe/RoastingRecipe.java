package dev.cfood.cantonesedelight.recipe;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record RoastingRecipe(Ingredient ingredient, ItemStack result, int cookingTime) implements Recipe<SingleRecipeInput> {
    public static final MapCodec<RoastingRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RoastingRecipe::ingredient),
        ItemStack.STRICT_CODEC.validate(s->s.getCount()==1?DataResult.success(s):DataResult.error(()->"Roasting result must contain exactly one item")).fieldOf("result").forGetter(RoastingRecipe::result),
        Codec.intRange(1,Integer.MAX_VALUE).fieldOf("cooking_time").forGetter(RoastingRecipe::cookingTime)
    ).apply(i,RoastingRecipe::new));
    public RoastingRecipe {result=result.copy();if(result.getCount()!=1||cookingTime<1)throw new IllegalArgumentException("Invalid roasting recipe");}
    @Override public boolean matches(SingleRecipeInput input,Level level){return ingredient.test(input.item());}
    @Override public ItemStack assemble(SingleRecipeInput input,HolderLookup.Provider lookup){return result.copy();}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean canCraftInDimensions(int w,int h){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public NonNullList<Ingredient> getIngredients(){return NonNullList.of(Ingredient.EMPTY,ingredient);}
    @Override public RecipeType<?> getType(){return ModRecipes.ROASTING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.ROASTING_SERIALIZER.get();}
    public static final class Serializer implements RecipeSerializer<RoastingRecipe> {
        public MapCodec<RoastingRecipe> codec(){return CODEC;}
        public StreamCodec<RegistryFriendlyByteBuf,RoastingRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
