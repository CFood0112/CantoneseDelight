package dev.cfood.cantonesedelight.cookbook;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.*;

/** Display-only editorial data; never executes or matches gameplay recipes. */
public final class CookbookContent {
    public enum Category {
        WOK("wok"),CLAY_POT("clay_pot"),STEAMER("steamer"),ROASTING_OVEN("roasting_oven"),PROCESSING("processing");
        private final String id;
        Category(String id){this.id=id;}
        public String translationKey(){return "cookbook.cantonesedelight.category."+id;}
        public Component title(){return Component.translatable(translationKey());}
    }
    public record IngredientNote(Ingredient ingredient,int count){
        public IngredientNote{Objects.requireNonNull(ingredient);if(count<1)throw new IllegalArgumentException("Display count must be positive");}
    }
    public record IngredientGroup(String titleKey,List<IngredientNote> ingredients,String noteKey){
        public IngredientGroup(String titleKey,List<IngredientNote> ingredients){this(titleKey,ingredients,"");}
        public IngredientGroup{Objects.requireNonNull(titleKey);ingredients=List.copyOf(ingredients);Objects.requireNonNull(noteKey);}
    }
    public record Entry(ResourceLocation id,Category category,String titleKey,ItemStack result,String methodKey,List<IngredientGroup> groups,String descriptionKey,List<ResourceLocation> sourceRecipes){
        public Entry(ResourceLocation id,Category category,String titleKey,ItemStack result,String methodKey,List<IngredientGroup> groups,String descriptionKey){this(id,category,titleKey,result,methodKey,groups,descriptionKey,List.of());}
        public Entry{
            Objects.requireNonNull(id);Objects.requireNonNull(category);Objects.requireNonNull(titleKey);Objects.requireNonNull(methodKey);Objects.requireNonNull(descriptionKey);
            result=Objects.requireNonNull(result).copy();groups=List.copyOf(groups);sourceRecipes=List.copyOf(sourceRecipes);
        }
        @Override public ItemStack result(){return result.copy();}
        public Component title(){return Component.translatable(titleKey);}
    }
    private static final CookbookContent RELEASE=new CookbookContent(List.of());
    private final List<Entry> entries;
    public CookbookContent(List<Entry> entries){
        this.entries=List.copyOf(entries);
        if(this.entries.stream().map(Entry::id).distinct().count()!=this.entries.size())throw new IllegalArgumentException("Duplicate Cookbook entry ID");
    }
    public List<Entry> entries(Category category){return entries.stream().filter(entry->entry.category()==category).toList();}
    /** Context-free empty catalog retained for foundation audit fixtures; actual books use loaded recipes. */
    @Deprecated public static CookbookContent release(){return RELEASE;}
    public static CookbookContent release(net.minecraft.world.item.crafting.RecipeManager manager,net.minecraft.core.HolderLookup.Provider lookup){return FormalCookbookContent.create(manager,lookup);}
}
