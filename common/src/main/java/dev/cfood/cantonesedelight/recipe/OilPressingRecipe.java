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

public record OilPressingRecipe(Ingredient ingredient,int ingredientCount,int time,ItemStack oil,ItemStack byproduct) implements Recipe<SingleRecipeInput> {
    /** V1 accepts only these three oil sources, including in data-pack and network recipes. */
    public static boolean isOilSource(ItemStack stack){
        return stack.is(dev.cfood.cantonesedelight.registry.ModItems.SOYBEAN.get())
            ||stack.is(net.minecraft.world.item.Items.PUMPKIN_SEEDS)||stack.is(net.minecraft.world.item.Items.MELON_SEEDS);
    }
    public static final MapCodec<OilPressingRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Ingredient.CODEC_NONEMPTY.validate(ingredient->{
            var items=ingredient.getItems();
            return items.length>0&&java.util.Arrays.stream(items).allMatch(OilPressingRecipe::isOilSource)
                ?DataResult.success(ingredient):DataResult.error(()->"V1 oil sources: soybean, pumpkin seeds, melon seeds");
        }).fieldOf("ingredient").forGetter(OilPressingRecipe::ingredient),
        Codec.intRange(1,64).fieldOf("ingredient_count").forGetter(OilPressingRecipe::ingredientCount),
        Codec.intRange(1,32767).fieldOf("processing_time").forGetter(OilPressingRecipe::time),
        ItemStack.STRICT_CODEC.fieldOf("oil_result").forGetter(OilPressingRecipe::oil),
        ItemStack.STRICT_CODEC.optionalFieldOf("byproduct",ItemStack.EMPTY).forGetter(OilPressingRecipe::byproduct)
    ).apply(i,OilPressingRecipe::new));
    public OilPressingRecipe {oil=oil.copy();byproduct=byproduct.copy();}
    @Override public boolean matches(SingleRecipeInput input,Level level){return isOilSource(input.item())&&input.item().getCount()>=ingredientCount&&ingredient.test(input.item());}
    @Override public ItemStack assemble(SingleRecipeInput input,HolderLookup.Provider lookup){return oil.copy();}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return oil.copy();}
    @Override public boolean canCraftInDimensions(int width,int height){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public NonNullList<Ingredient> getIngredients(){return NonNullList.of(Ingredient.EMPTY,ingredient);}
    @Override public RecipeType<?> getType(){return ModRecipes.OIL_PRESSING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.OIL_SERIALIZER.get();}
    public static final class Serializer implements RecipeSerializer<OilPressingRecipe> {
        @Override public MapCodec<OilPressingRecipe> codec(){return CODEC;}
        @Override public StreamCodec<RegistryFriendlyByteBuf,OilPressingRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
