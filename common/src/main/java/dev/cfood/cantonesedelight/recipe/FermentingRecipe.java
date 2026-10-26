package dev.cfood.cantonesedelight.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.List;

public record FermentingRecipe(List<Ingredient> ingredients,int water,int time,ItemStack result) implements Recipe<RecipeInput> {
    public static final MapCodec<FermentingRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(FermentingRecipe::ingredients),
        Codec.intRange(0,1).fieldOf("water").forGetter(FermentingRecipe::water),
        Codec.intRange(1,Integer.MAX_VALUE).fieldOf("fermentation_time").forGetter(FermentingRecipe::time),
        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(FermentingRecipe::result)
    ).apply(i,FermentingRecipe::new));

    public FermentingRecipe {
        ingredients=List.copyOf(ingredients); result=result.copy();
        if(ingredients.isEmpty()||ingredients.size()>8)throw new IllegalArgumentException("Crock needs 1..8 ingredients");
    }
    public boolean accepts(List<ItemStack> items,int charge) {
        return charge<=water && items.size()<=ingredients.size() && assign(items,0,new boolean[ingredients.size()]);
    }
    private boolean assign(List<ItemStack> items,int index,boolean[] used) {
        if(index==items.size())return true;
        for(int i=0;i<ingredients.size();i++)if(!used[i]&&ingredients.get(i).test(items.get(index))) {
            used[i]=true;if(assign(items,index+1,used))return true;used[i]=false;
        }
        return false;
    }
    public boolean complete(List<ItemStack> items,int charge) { return charge==water&&items.size()==ingredients.size()&&accepts(items,charge); }
    @Override public boolean matches(RecipeInput input,Level level) {return false;} // Crock also needs its water charge.
    @Override public ItemStack assemble(RecipeInput input,HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean canCraftInDimensions(int width,int height){return false;}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean isSpecial(){return true;}
    @Override public NonNullList<Ingredient> getIngredients(){var list=NonNullList.<Ingredient>create();list.addAll(ingredients);return list;}
    @Override public RecipeType<?> getType(){return ModRecipes.FERMENTING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.SERIALIZER.get();}

    public static final class Serializer implements RecipeSerializer<FermentingRecipe> {
        @Override public MapCodec<FermentingRecipe> codec(){return CODEC;}
        @Override public StreamCodec<RegistryFriendlyByteBuf,FermentingRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
