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
import java.util.*;

public record ClayPotRecipe(List<Ingredient> ingredients,int water,int cookingTime,int servings,boolean crispyRice,ItemStack result) implements Recipe<RecipeInput> {
    public static final MapCodec<ClayPotRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Ingredient.CODEC_NONEMPTY.listOf().validate(l->!l.isEmpty()&&l.size()<=8?DataResult.success(l):DataResult.error(()->"Clay pot needs1..8 ingredients")).fieldOf("ingredients").forGetter(ClayPotRecipe::ingredients),
        Codec.intRange(0,3).fieldOf("water_requirement").forGetter(ClayPotRecipe::water),
        Codec.intRange(1,Integer.MAX_VALUE).fieldOf("cooking_time").forGetter(ClayPotRecipe::cookingTime),
        Codec.intRange(1,64).fieldOf("servings").forGetter(ClayPotRecipe::servings),
        Codec.BOOL.fieldOf("crispy_rice").forGetter(ClayPotRecipe::crispyRice),
        ItemStack.STRICT_CODEC.validate(s->s.getCount()==1?DataResult.success(s):DataResult.error(()->"Result must contain one serving")).fieldOf("result").forGetter(ClayPotRecipe::result)
    ).apply(i,ClayPotRecipe::new));
    public ClayPotRecipe {ingredients=List.copyOf(ingredients);result=result.copy();}
    @Override public boolean matches(RecipeInput input,Level level){var stacks=new ArrayList<ItemStack>();for(int i=0;i<input.size();i++){var s=input.getItem(i);if(!s.isEmpty()){if(s.getCount()!=1)return false;stacks.add(s);}}return stacks.size()==ingredients.size()&&assign(stacks,0,new boolean[ingredients.size()]);}
    private boolean assign(List<ItemStack> stacks,int index,boolean[] used){if(index==stacks.size())return true;for(int i=0;i<ingredients.size();i++)if(!used[i]&&ingredients.get(i).test(stacks.get(index))){used[i]=true;if(assign(stacks,index+1,used))return true;used[i]=false;}return false;}
    @Override public ItemStack assemble(RecipeInput input,HolderLookup.Provider lookup){return result.copy();}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean canCraftInDimensions(int w,int h){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public NonNullList<Ingredient> getIngredients(){var list=NonNullList.<Ingredient>create();list.addAll(ingredients);return list;}
    @Override public RecipeType<?> getType(){return ModRecipes.CLAY_POT_COOKING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.CLAY_POT_SERIALIZER.get();}
    public static final class Serializer implements RecipeSerializer<ClayPotRecipe>{
        public MapCodec<ClayPotRecipe> codec(){return CODEC;}
        public StreamCodec<RegistryFriendlyByteBuf,ClayPotRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
