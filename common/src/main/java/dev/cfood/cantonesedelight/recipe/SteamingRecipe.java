package dev.cfood.cantonesedelight.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cfood.cantonesedelight.block.entity.SteamerWater;
import dev.cfood.cantonesedelight.registry.ModRecipes;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.*;

/** Exact unordered multiset match; water bottles have a strict local predicate, not a new ingredient registry. */
public record SteamingRecipe(List<Input> ingredients,int cookingTime,ItemStack result) implements Recipe<RecipeInput> {
    public record Input(Ingredient ingredient,boolean waterBottle){
        private static final Codec<Boolean> WATER=Codec.BOOL.validate(b->b?DataResult.success(true):DataResult.error(()->"water_bottle must be true"));
        public static final Codec<Input> CODEC=Codec.either(Ingredient.CODEC_NONEMPTY,WATER.fieldOf("water_bottle").codec()).xmap(
            e->e.map(i->new Input(i,false),b->new Input(Ingredient.of(Items.POTION),true)),
            i->i.waterBottle?Either.right(true):Either.left(i.ingredient));
        public boolean test(ItemStack stack){return waterBottle?SteamerWater.isWaterBottle(stack):ingredient.test(stack);}
    }
    public static final MapCodec<SteamingRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        Input.CODEC.listOf().validate(l->!l.isEmpty()&&l.size()<=6?DataResult.success(l):DataResult.error(()->"Steaming needs 1..6 ingredients")).fieldOf("ingredients").forGetter(SteamingRecipe::ingredients),
        Codec.intRange(1,Integer.MAX_VALUE).fieldOf("cooking_time").forGetter(SteamingRecipe::cookingTime),
        ItemStack.STRICT_CODEC.validate(s->s.getCount()==1?DataResult.success(s):DataResult.error(()->"Steaming result count must be one")).fieldOf("result").forGetter(SteamingRecipe::result)
    ).apply(i,SteamingRecipe::new));
    public SteamingRecipe {ingredients=List.copyOf(ingredients);result=result.copy();if(ingredients.isEmpty()||ingredients.size()>6||cookingTime<1||result.getCount()!=1)throw new IllegalArgumentException("Invalid steaming recipe");}
    @Override public boolean matches(RecipeInput input,Level level){
        var present=new ArrayList<ItemStack>();for(int i=0;i<input.size();i++){var s=input.getItem(i);if(!s.isEmpty()){if(s.getCount()!=1)return false;present.add(s);}}
        return present.size()==ingredients.size()&&assign(present,0,new boolean[ingredients.size()]);
    }
    private boolean assign(List<ItemStack> stacks,int index,boolean[] used){
        if(index==stacks.size())return true;
        for(int i=0;i<ingredients.size();i++)if(!used[i]&&ingredients.get(i).test(stacks.get(index))){used[i]=true;if(assign(stacks,index+1,used))return true;used[i]=false;}
        return false;
    }
    @Override public ItemStack assemble(RecipeInput input,HolderLookup.Provider lookup){return result.copy();}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean canCraftInDimensions(int w,int h){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public NonNullList<Ingredient> getIngredients(){var list=NonNullList.<Ingredient>create();ingredients.forEach(i->list.add(i.ingredient));return list;}
    @Override public RecipeType<?> getType(){return ModRecipes.STEAMING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.STEAMING_SERIALIZER.get();}
    public static final class Serializer implements RecipeSerializer<SteamingRecipe>{
        public MapCodec<SteamingRecipe> codec(){return CODEC;}
        public StreamCodec<RegistryFriendlyByteBuf,SteamingRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
