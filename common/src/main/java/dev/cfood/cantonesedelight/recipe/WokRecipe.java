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

/** Two unordered stages, with a strict boundary between stages. Wok-only recipe data. */
public record WokRecipe(List<Ingredient> stageOne,List<Ingredient> stageTwo,ItemStack result) implements Recipe<WokRecipe.Input> {
    private static final Codec<List<Ingredient>> STAGE=Ingredient.CODEC_NONEMPTY.listOf().validate(list->list.isEmpty()?DataResult.error(()->"Empty Wok stage"):DataResult.success(list));
    public static final MapCodec<WokRecipe> CODEC=RecordCodecBuilder.mapCodec(i->i.group(
        STAGE.fieldOf("stage_one").forGetter(WokRecipe::stageOne),
        STAGE.fieldOf("stage_two").forGetter(WokRecipe::stageTwo),
        ItemStack.STRICT_CODEC.validate(s->s.getCount()==1?DataResult.success(s):DataResult.error(()->"Wok result must be one dish")).fieldOf("result").forGetter(WokRecipe::result)
    ).apply(i,WokRecipe::new));
    public WokRecipe {stageOne=List.copyOf(stageOne);stageTwo=List.copyOf(stageTwo);result=result.copy();}
    @Override public ItemStack result(){return result.copy();}
    public record Input(List<ItemStack> stageOne,List<ItemStack> stageTwo) implements RecipeInput {
        public Input {stageOne=stageOne.stream().map(ItemStack::copy).toList();stageTwo=stageTwo.stream().map(ItemStack::copy).toList();}
        public int size(){return stageOne.size()+stageTwo.size();}
        public ItemStack getItem(int index){return index<stageOne.size()?stageOne.get(index):stageTwo.get(index-stageOne.size());}
    }
    public boolean matchesFirst(List<ItemStack> items){return matchesStage(stageOne,items);}
    private static boolean matchesStage(List<Ingredient> wanted,List<ItemStack> items){
        return wanted.size()==items.size()&&items.stream().allMatch(s->!s.isEmpty()&&s.getCount()==1)&&assign(wanted,items,0,new boolean[wanted.size()]);
    }
    private static boolean assign(List<Ingredient> wanted,List<ItemStack> items,int index,boolean[] used){
        if(index==items.size())return true;
        for(int i=0;i<wanted.size();i++)if(!used[i]&&wanted.get(i).test(items.get(index))){used[i]=true;if(assign(wanted,items,index+1,used))return true;used[i]=false;}
        return false;
    }
    @Override public boolean matches(Input input,Level level){return matchesFirst(input.stageOne())&&matchesStage(stageTwo,input.stageTwo());}
    @Override public ItemStack assemble(Input input,HolderLookup.Provider lookup){return result.copy();}
    @Override public ItemStack getResultItem(HolderLookup.Provider lookup){return result.copy();}
    @Override public boolean canCraftInDimensions(int width,int height){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public RecipeType<?> getType(){return ModRecipes.WOK_COOKING.get();}
    @Override public RecipeSerializer<?> getSerializer(){return ModRecipes.WOK_SERIALIZER.get();}
    public static final class Serializer implements RecipeSerializer<WokRecipe>{
        public MapCodec<WokRecipe> codec(){return CODEC;}
        public StreamCodec<RegistryFriendlyByteBuf,WokRecipe> streamCodec(){return ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());}
    }
}
