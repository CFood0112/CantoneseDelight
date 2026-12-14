package dev.cfood.cantonesedelight.cookbook;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.*;
import dev.cfood.cantonesedelight.recipe.*;
import dev.cfood.cantonesedelight.world.GrocerTrades;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import java.util.*;
import java.util.function.Supplier;

/** Curated display adapters over existing loaded recipes. Never scans all recipes or executes matching. */
public final class FormalCookbookContent {
    // The manager replaces its immutable recipe map on reload. Keep only a weak reference to its values view.
    private static java.lang.ref.WeakReference<Collection<?>> loggedGeneration=new java.lang.ref.WeakReference<>(null);
    private static final Set<String> loggedEntries=new HashSet<>();
    private static synchronized boolean firstFailure(RecipeManager manager,String entry){
        var generation=manager.getRecipes();
        if(loggedGeneration.get()!=generation){loggedGeneration=new java.lang.ref.WeakReference<>(generation);loggedEntries.clear();}
        return loggedEntries.add(entry);
    }
    private final RecipeManager manager;
    private final HolderLookup.Provider lookup;
    private final RegistryOps<JsonElement> ops;
    private final List<Entry> entries=new ArrayList<>();
    private FormalCookbookContent(RecipeManager manager,HolderLookup.Provider lookup){this.manager=manager;this.lookup=lookup;ops=RegistryOps.create(JsonOps.INSTANCE,lookup);}
    static ResourceLocation id(String name){return ResourceLocation.parse(name.contains(":")?name:"cantonesedelight:"+name);}
    static String key(String name){return "cookbook.cantonesedelight."+name;}
    private Recipe<?> source(String path){return manager.byKey(id(path)).orElseThrow(()->new IllegalStateException("Missing Cookbook source: "+path)).value();}
    @SuppressWarnings({"rawtypes","unchecked"}) private JsonObject json(String path){var r=source(path);com.mojang.serialization.Codec codec=r.getSerializer().codec().codec();return ((JsonElement)codec.encodeStart(ops,r).getOrThrow()).getAsJsonObject();}
    private ItemStack stack(String name,int count){var item=BuiltInRegistries.ITEM.get(id(name));if(item==Items.AIR)throw new IllegalStateException("Missing display item "+name);return new ItemStack(item,count);}
    private ItemStack result(String path){return source(path).getResultItem(lookup).copy();}
    private IngredientNote note(ItemStack stack){return new IngredientNote(Ingredient.of(stack.copyWithCount(1)),stack.getCount());}
    private List<IngredientNote> notes(List<Ingredient> ingredients){
        var result=new LinkedHashMap<String,IngredientNote>();for(var ingredient:ingredients){if(ingredient.isEmpty())continue;String encoded=Ingredient.CODEC_NONEMPTY.encodeStart(ops,ingredient).getOrThrow().toString();var old=result.get(encoded);result.put(encoded,new IngredientNote(ingredient,old==null?1:old.count()+1));}return List.copyOf(result.values());
    }
    private IngredientGroup group(String title,List<IngredientNote> notes,String text){return new IngredientGroup(key("group."+title),notes,text.isEmpty()?"":key("note."+text));}
    /** Output rows are display-only: they never turn green or take a checkmark in the pinned note. */
    private IngredientGroup product(String title,List<IngredientNote> notes,String text){return new IngredientGroup(key("group."+title),notes,text.isEmpty()?"":key("note."+text),false);}
    private IngredientGroup input(String title,String path,String text){return group(title,notes(source(path).getIngredients()),text);}
    private Entry entry(String name,Category category,ItemStack result,String method,List<IngredientGroup> groups,String description,String... sources){return new Entry(id("cookbook/"+name),category,category==Category.PROCESSING?key("entry."+name):"item.cantonesedelight."+name,result,key("method."+method),groups,description.contains(".")?key(description):key("note."+description),Arrays.stream(sources).map(FormalCookbookContent::id).toList());}
    private void add(String name,Supplier<Entry> build){try{entries.add(build.get());}catch(RuntimeException failure){if(firstFailure(manager,name))CantoneseDelight.LOGGER.error("Cookbook entry omitted due to unresolved source: "+name,failure);}}
    private Entry wok(String name){String path="wok_cooking/"+name;var r=(WokRecipe)source(path);return entry(name,Category.WOK,r.result(),"wok",List.of(group("stage_one",notes(r.stageOne()),""),group("stage_two",notes(r.stageTwo()),"")),"dish."+name,path);}
    private Entry clay(String name){String path="clay_pot_cooking/"+name;var r=(ClayPotRecipe)source(path);var groups=new ArrayList<IngredientGroup>();groups.add(input("ingredients",path,""));
        groups.add(group("water",r.water()==0?List.of():List.of(note(PotionContents.createItemStack(Items.POTION,Potions.WATER).copyWithCount(r.water()))),""));if(r.crispyRice())groups.add(product("crispy_rice",List.of(note(stack("crispy_rice",1))),""));
        return entry(name,Category.CLAY_POT,r.result().copyWithCount(r.result().getCount()*r.servings()),"clay_pot",groups,"dish."+name,path);
    }
    private Entry steamed(String name){String path="steaming/"+name;var r=(SteamingRecipe)source(path);var ingredients=r.ingredients().stream().map(i->new IngredientNote(i.waterBottle()?Ingredient.of(PotionContents.createItemStack(Items.POTION,Potions.WATER)):i.ingredient(),1)).toList();return entry(name,Category.STEAMER,r.result(),"steamer",List.of(group("ingredients",ingredients,"")),"dish."+name,path);}
    private ItemStack cutResult(String path){return ItemStack.STRICT_CODEC.parse(ops,json(path).getAsJsonArray("result").get(0).getAsJsonObject().get("item")).getOrThrow();}
    private IngredientGroup cutting(String title,String path,String text){var items=new ArrayList<>(notes(source(path).getIngredients()));items.add(new IngredientNote(Ingredient.CODEC_NONEMPTY.parse(ops,json(path).get("tool")).getOrThrow(),1));return group(title,items,text);}
    private Entry roast(String whole){String path="roasting/"+whole,cut="cutting/"+whole;var r=(RoastingRecipe)source(path);String blank=BuiltInRegistries.ITEM.getKey(r.ingredient().getItems()[0].getItem()).getPath();String craft="crafting/"+blank;
        var portion=cutResult(cut);if(portion.getCount()!=3||r.result().getCount()!=1)throw new IllegalStateException("Frozen whole/portion count differs");
        return entry(whole,Category.ROASTING_OVEN,portion,"roasting_oven",List.of(input("prepare_blank",craft,""),group("roast_input",List.of(new IngredientNote(r.ingredient(),1)),""),product("roast_result",List.of(note(r.result())),""),cutting("cutting",cut,"")),"dish."+whole,craft,path,cut);
    }
    private Entry salt(){return entry("salt",Category.PROCESSING,result("smelting/salt"),"salt",List.of(group("ocean_water",List.of(note(new ItemStack(Items.GLASS_BOTTLE))),""),input("furnace","smelting/salt",""),input("cooking_pot","cooking/salt","")),"salt_summary","smelting/salt","cooking/salt");}
    private Entry oil(){var groups=new ArrayList<IngredientGroup>();for(String seed:List.of("soybean","pumpkin_seeds","melon_seeds")){var r=(OilPressingRecipe)source("oil_pressing/"+seed);groups.add(group("oil_"+seed,List.of(new IngredientNote(r.ingredient(),r.ingredientCount()),note(new ItemStack(Items.GLASS_BOTTLE))),""));}return entry("cooking_oil",Category.PROCESSING,result("oil_pressing/soybean"),"oil_press",groups,"oil_summary","oil_pressing/soybean","oil_pressing/pumpkin_seeds","oil_pressing/melon_seeds");}
    private Entry sauce(){var r=(FermentingRecipe)source("fermenting/soy_sauce");var in=new ArrayList<>(notes(r.ingredients()));if(r.water()==1)in.add(note(PotionContents.createItemStack(Items.POTION,Potions.WATER)));return entry("soy_sauce",Category.PROCESSING,r.result(),"fermentation",List.of(input("mash","crafting/soy_sauce_mash",""),group("crock",in,""),group("bottling",List.of(note(new ItemStack(Items.GLASS_BOTTLE,r.result().getCount()))),"")),"sauce_summary","crafting/soy_sauce_mash","fermenting/soy_sauce");}
    private Entry curd(){var r=(FermentingRecipe)source("fermenting/fermented_bean_curd");var milk=new ArrayList<>(notes(source("cooking/soy_milk").getIngredients()));milk.add(note(ItemStack.STRICT_CODEC.parse(ops,json("cooking/soy_milk").get("container")).getOrThrow()));return entry("fermented_bean_curd",Category.PROCESSING,r.result(),"curd",List.of(group("soy_milk",milk,""),input("tofu","cooking/tofu",""),input("crock","fermenting/fermented_bean_curd","")),"curd_summary","cooking/soy_milk","cooking/tofu","fermenting/fermented_bean_curd");}
    private Entry sausage(){return entry("cantonese_sausage",Category.PROCESSING,stack("cantonese_sausage",1),"sausage",List.of(cutting("bacon","farmersdelight:cutting/porkchop",""),cutting("minced_pork","cutting/bacon",""),input("sausage_blank","crafting/raw_cantonese_sausage",""),group("hanging",List.of(note(stack("raw_cantonese_sausage",1))),"")),"sausage_summary","farmersdelight:cutting/porkchop","cutting/bacon","crafting/raw_cantonese_sausage");}
    private Entry grocer(){var groups=new ArrayList<IngredientGroup>();groups.add(input("shelf","crafting/grocery_shelf",""));for(var tier:List.of(GrocerTrades.Tier.NOVICE,GrocerTrades.Tier.APPRENTICE,GrocerTrades.Tier.JOURNEYMAN)){var goods=GrocerTrades.products(tier).stream().filter(p->Set.of("white_vinegar","oyster_sauce","maltose","shrimp_paste","five_spice_powder").contains(p.item().getPath())).map(p->note(stack(p.item().toString(),GrocerTrades.approvedTerms().get(p.item()).count()))).toList();groups.add(group("grocer_"+tier.name().toLowerCase(Locale.ROOT),goods,""));}groups.add(group("convenience",List.of(note(stack("salt",4)),note(stack("soy_sauce",1)),note(stack("fermented_bean_curd",1))),""));return entry("grocer",Category.PROCESSING,stack("grocery_shelf",1),"grocer",groups,"grocer_summary","crafting/grocery_shelf");}
    private Entry taboo(){var burnt=stack("burnt_mess",1);return entry("culinary_taboo",Category.PROCESSING,burnt,"taboo",List.of(product("taboo_warning",List.of(note(burnt)),"")),"taboo_summary");}
    /** v1.2 rice bowls: plain shapeless crafting, so the ingredients come straight from the recipe file. */
    private Entry rice(String name){String path="crafting/"+name;var r=source(path);return entry(name,Category.ROASTING_OVEN,r.getResultItem(lookup),"rice",List.of(input("ingredients",path,"")),"dish."+name,path);}
    /** The pair is chosen at the crafting grid, so the entry lists every legal portion instead of one recipe. */
    private Entry doubleRice(){
        var portions=new ArrayList<IngredientNote>();
        for(var id:List.of("roast_goose_portion","roast_chicken_portion","crispy_roast_pork_portion","char_siu_portion"))portions.add(note(stack(id,1)));
        var extras=new ArrayList<IngredientNote>();
        extras.add(note(stack("farmersdelight:cooked_rice",1)));
        extras.add(note(stack("chinese_kale",1)));
        return entry("siu_mei_double_rice",Category.ROASTING_OVEN,new ItemStack(dev.cfood.cantonesedelight.registry.ModItems.SIU_MEI_DOUBLE_RICE.get()),"rice",
            List.of(group("siu_mei_pick",portions,"siu_mei_pick"),group("ingredients",extras,"")),"dish.siu_mei_double_rice","crafting/siu_mei_double_rice");
    }
    public static CookbookContent create(RecipeManager manager,HolderLookup.Provider lookup){var b=new FormalCookbookContent(manager,lookup);
        for(String name:List.of("beef_chow_fun","shrimp_scrambled_eggs","pineapple_sweet_and_sour_pork","soy_sauce_shrimp","soy_sauce_fried_noodles","ginger_scallion_beef","shrimp_paste_water_spinach","fermented_bean_curd_water_spinach","stir_fried_chinese_kale"))b.add(name,()->b.wok(name));
        for(String name:List.of("sizzling_chicken_claypot","hakka_stuffed_tofu_claypot","cantonese_sausage_claypot_rice","fermented_bean_curd_chicken","shrimp_congee","garlic_vermicelli_shrimp_claypot"))b.add(name,()->b.clay(name));
        for(String name:List.of("steamed_sea_bass","stuffed_bell_pepper","steamed_garlic_vermicelli_shrimp","steamed_egg_custard"))b.add(name,()->b.steamed(name));
        for(String name:List.of("roast_goose","roast_chicken","crispy_roast_pork","char_siu"))b.add(name,()->b.roast(name));
        b.add("salt",b::salt);b.add("cooking_oil",b::oil);b.add("soy_sauce",b::sauce);b.add("fermented_bean_curd",b::curd);b.add("cantonese_sausage",b::sausage);b.add("grocer",b::grocer);b.add("culinary_taboo",b::taboo);
        for(String name:List.of("roast_goose_rice","crispy_roast_pork_rice","roast_chicken_rice","sorrowful_soul_rice"))b.add(name,()->b.rice(name));
        b.add("siu_mei_double_rice",b::doubleRice);return new CookbookContent(b.entries);
    }
}
