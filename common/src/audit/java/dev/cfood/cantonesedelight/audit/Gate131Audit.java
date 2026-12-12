package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.cookbook.CookbookContent;
import dev.cfood.cantonesedelight.cookbook.CookbookContent.*;
import dev.cfood.cantonesedelight.recipe.*;
import dev.cfood.cantonesedelight.registry.*;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

/** Formal editorial data checks only; never executes any cooking recipe or machine ticker. */
public final class Gate131Audit {
    public static boolean pending;
    public static final String[][] ORDER={
        {"beef_chow_fun","shrimp_scrambled_eggs","pineapple_sweet_and_sour_pork","soy_sauce_shrimp","soy_sauce_fried_noodles","ginger_scallion_beef","shrimp_paste_water_spinach","fermented_bean_curd_water_spinach"},
        {"sizzling_chicken_claypot","hakka_stuffed_tofu_claypot","cantonese_sausage_claypot_rice","fermented_bean_curd_chicken","shrimp_congee","garlic_vermicelli_shrimp_claypot"},
        {"steamed_sea_bass","stuffed_bell_pepper","steamed_garlic_vermicelli_shrimp","steamed_egg_custard"},
        {"roast_goose","roast_chicken","crispy_roast_pork","char_siu"},
        {"salt","cooking_oil","soy_sauce","fermented_bean_curd","cantonese_sausage","grocer","culinary_taboo"}};
    static ResourceLocation id(String path){return ResourceLocation.parse(path.contains(":")?path:"cantonesedelight:"+path);}
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate13.1: "+m);}
    static Recipe<?> recipe(MinecraftServer s,String path){return s.getRecipeManager().byKey(id(path)).orElseThrow().value();}
    static Map<String,Integer> ingredients(MinecraftServer s,List<IngredientNote> notes){var result=new TreeMap<String,Integer>();var ops=RegistryOps.create(JsonOps.INSTANCE,s.registryAccess());for(var n:notes)result.merge(Ingredient.CODEC_NONEMPTY.encodeStart(ops,n.ingredient()).getOrThrow().toString(),n.count(),Integer::sum);return result;}
    static void same(MinecraftServer s,List<IngredientNote> actual,List<Ingredient> expected,String message){check(ingredients(s,actual).equals(ingredients(s,expected.stream().filter(i->!i.isEmpty()).map(i->new IngredientNote(i,1)).toList())),message);}
    @SuppressWarnings({"rawtypes","unchecked"}) static JsonObject json(MinecraftServer s,String path){var r=recipe(s,path);com.mojang.serialization.Codec codec=r.getSerializer().codec().codec();return ((JsonElement)codec.encodeStart(RegistryOps.create(JsonOps.INSTANCE,s.registryAccess()),r).getOrThrow()).getAsJsonObject();}
    static void result(ItemStack actual,ItemStack expected,String message){check(ItemStack.matches(actual,expected),message);}
    public static void verify(MinecraftServer s){
        var content=CookbookContent.release(s.getRecipeManager(),s.registryAccess());var repeat=CookbookContent.release(s.getRecipeManager(),s.registryAccess());
        var keys=new HashSet<String>();
        for(var category:Category.values()){
            var list=content.entries(category);var expected=List.of(ORDER[category.ordinal()]);check(list.stream().map(e->e.id().getPath().substring("cookbook/".length())).toList().equals(expected),"exact stable category list "+category+" count="+list.size());
            check(list.stream().map(Entry::id).toList().equals(repeat.entries(category).stream().map(Entry::id).toList()),"repeat construction has identical ordering");
            for(int n=0;n<list.size();n++){
                var e=list.get(n);String name=expected.get(n);keys.add(e.titleKey());keys.add(e.methodKey());keys.add(e.descriptionKey());
                if(category!=Category.PROCESSING)check(e.descriptionKey().equals("cookbook.cantonesedelight.dish."+name),"per-dish culinary description "+name);
                check(!e.result().isEmpty()&&BuiltInRegistries.ITEM.getKey(e.result().getItem())!=null,"registered result "+name);
                e.sourceRecipes().forEach(r->check(s.getRecipeManager().byKey(r).isPresent(),"existing source "+r));
                for(var group:e.groups()){
                    keys.add(group.titleKey());if(!group.noteKey().isEmpty())keys.add(group.noteKey());
                    for(var note:group.ingredients())check(note.count()>0&&note.ingredient().getItems().length>0&&Arrays.stream(note.ingredient().getItems()).allMatch(stack->BuiltInRegistries.ITEM.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()))),"valid display Ingredient/tag/stack "+name);
                }
                switch(category){
                    case WOK->{var r=(WokRecipe)recipe(s,"wok_cooking/"+name);same(s,e.groups().get(0).ingredients(),r.stageOne(),"Wok Stage1 exact "+name);same(s,e.groups().get(1).ingredients(),r.stageTwo(),"Wok Stage2 exact "+name);result(e.result(),r.result(),"Wok result/count exact");}
                    case CLAY_POT->{var r=(ClayPotRecipe)recipe(s,"clay_pot_cooking/"+name);same(s,e.groups().getFirst().ingredients(),r.ingredients(),"Clay Pot exact ingredients "+name);result(e.result(),r.result().copyWithCount(r.servings()),"actual servings "+name);var water=e.groups().get(1).ingredients();check(r.water()==0?water.isEmpty():water.size()==1&&water.getFirst().count()==r.water()&&dev.cfood.cantonesedelight.block.entity.SteamerWater.isWaterBottle(water.getFirst().ingredient().getItems()[0]),"actual water requirement");check(e.groups().stream().anyMatch(g->g.titleKey().endsWith("crispy_rice"))==r.crispyRice(),"crispy rice only as rice-entry supplement");}
                    case STEAMER->{var r=(SteamingRecipe)recipe(s,"steaming/"+name);var actual=e.groups().getFirst().ingredients();check(actual.size()==r.ingredients().size(),"Steamer input count");for(int j=0;j<actual.size();j++){var in=r.ingredients().get(j);if(in.waterBottle())check(dev.cfood.cantonesedelight.block.entity.SteamerWater.isWaterBottle(actual.get(j).ingredient().getItems()[0]),"custard shows exact plain water potion components");else same(s,List.of(actual.get(j)),List.of(in.ingredient()),"Steamer Ingredient preserved");}result(e.result(),r.result(),"Steamer result exact "+name);}
                    case ROASTING_OVEN->{var r=(RoastingRecipe)recipe(s,"roasting/"+name);same(s,e.groups().get(0).ingredients(),recipe(s,e.sourceRecipes().getFirst().toString()).getIngredients(),"raw blank crafting ingredients exact");same(s,e.groups().get(1).ingredients(),List.of(r.ingredient()),"oven actual input");check(e.groups().get(2).ingredients().getFirst().ingredient().getItems()[0].is(r.result().getItem()),"whole roasting result shown");var cutting=json(s,"cutting/"+name);var stack=ItemStack.STRICT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE,s.registryAccess()),cutting.getAsJsonArray("result").get(0).getAsJsonObject().get("item")).getOrThrow();result(e.result(),stack,"actual portion result/count");check(stack.getCount()==3&&e.groups().get(3).ingredients().getLast().ingredient().getItems().length>1,"three portions and compatible knife alternatives");check(Ingredient.CODEC_NONEMPTY.encodeStart(RegistryOps.create(JsonOps.INSTANCE,s.registryAccess()),e.groups().get(3).ingredients().getLast().ingredient()).getOrThrow().getAsJsonObject().get("tag").getAsString().equals("c:tools/knife"),"Knife tag retained rather than hardcoded knife");}
                    default->{}
                }
            }
        }
        check(s.getRecipeManager().getAllRecipesFor(ModRecipes.WOK_COOKING.get()).size()==8&&s.getRecipeManager().getAllRecipesFor(ModRecipes.CLAY_POT_COOKING.get()).size()==6&&s.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).size()==4&&s.getRecipeManager().getAllRecipesFor(ModRecipes.ROASTING.get()).size()==4,"catalog counts equal formal production recipe counts");
        var processing=content.entries(Category.PROCESSING);for(int i=0;i<3;i++){var r=(OilPressingRecipe)recipe(s,"oil_pressing/"+List.of("soybean","pumpkin_seeds","melon_seeds").get(i));var notes=processing.get(1).groups().get(i).ingredients();check(notes.get(0).count()==r.ingredientCount()&&notes.get(1).count()==1&&notes.get(1).ingredient().getItems()[0].is(Items.GLASS_BOTTLE),"oil source count and bottle "+i);same(s,List.of(new IngredientNote(notes.get(0).ingredient(),1)),List.of(r.ingredient()),"oil source Ingredient exact");result(processing.get(1).result(),r.oil(),"one bottled oil for all routes");}
        result(processing.get(2).result(),recipe(s,"fermenting/soy_sauce").getResultItem(s.registryAccess()),"soy sauce batch8 exact");result(processing.get(3).result(),recipe(s,"fermenting/fermented_bean_curd").getResultItem(s.registryAccess()),"curd batch4 exact");
        same(s,processing.get(0).groups().get(1).ingredients(),recipe(s,"smelting/salt").getIngredients(),"salt furnace input exact");same(s,processing.get(0).groups().get(2).ingredients(),recipe(s,"cooking/salt").getIngredients(),"salt pot input exact");check(recipe(s,"smelting/salt").getResultItem(s.registryAccess()).getCount()==1&&recipe(s,"cooking/salt").getResultItem(s.registryAccess()).getCount()==2,"salt route yield notes reflect actual1/2");
        var sauce=(FermentingRecipe)recipe(s,"fermenting/soy_sauce");var curd=(FermentingRecipe)recipe(s,"fermenting/fermented_bean_curd");check(sauce.result().getCount()==8&&sauce.time()==120000&&sauce.water()==1&&curd.result().getCount()==4&&curd.time()==72000&&curd.water()==0,"fermentation quantity/time/water notes match frozen live recipes");
        check(processing.get(2).groups().get(2).ingredients().getFirst().count()==sauce.result().getCount(),"one glass per soy sauce serving");
        var milkExpected=new ArrayList<>(recipe(s,"cooking/soy_milk").getIngredients());milkExpected.add(Ingredient.of(Items.GLASS_BOTTLE));same(s,processing.get(3).groups().get(0).ingredients(),milkExpected,"soy milk includes exact FD input and separate result bottle");
        var soyOil=(OilPressingRecipe)recipe(s,"oil_pressing/soybean");check(soyOil.byproduct().is(ModItems.SOYBEAN_MEAL.get())&&soyOil.byproduct().getCount()==2&&((OilPressingRecipe)recipe(s,"oil_pressing/pumpkin_seeds")).byproduct().isEmpty()&&((OilPressingRecipe)recipe(s,"oil_pressing/melon_seeds")).byproduct().isEmpty(),"soy meal2 only on soybean route");
        for(String cut:List.of("farmersdelight:cutting/porkchop","cutting/bacon"))check(json(s,cut).getAsJsonArray("result").get(0).getAsJsonObject().getAsJsonObject("item").get("count").getAsInt()==2,"sausage cutting-chain yields2 each, never raw pork straight to mince");
        check(dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity.DRYING_TICKS==48000,"two loaded clear-weather days matches existing drying constant");
        same(s,processing.get(2).groups().get(0).ingredients(),recipe(s,"crafting/soy_sauce_mash").getIngredients(),"mash input exact");same(s,processing.get(3).groups().get(1).ingredients(),recipe(s,"cooking/tofu").getIngredients(),"tofu chain exact");same(s,processing.get(3).groups().get(2).ingredients(),recipe(s,"fermenting/fermented_bean_curd").getIngredients(),"curd inputs exact");
        same(s,processing.get(4).groups().get(2).ingredients(),recipe(s,"crafting/raw_cantonese_sausage").getIngredients(),"sausage blank inputs exact");same(s,processing.get(5).groups().get(0).ingredients(),recipe(s,"crafting/grocery_shelf").getIngredients(),"shelf retains planks tag with counted ingredients");
        check(Ingredient.CODEC_NONEMPTY.encodeStart(RegistryOps.create(JsonOps.INSTANCE,s.registryAccess()),processing.get(5).groups().get(0).ingredients().getFirst().ingredient()).getOrThrow().getAsJsonObject().has("tag"),"compatible planks not collapsed to one wood");
        String[][] goods={{"white_vinegar"},{"oyster_sauce"},{"maltose","shrimp_paste","five_spice_powder"}};for(int i=0;i<3;i++){final int level=i+1;var actual=processing.get(5).groups().get(i+1).ingredients();check(actual.size()==goods[i].length,"curated Grocer tier count");for(int j=0;j<goods[i].length;j++){String name=goods[i][j];check(actual.get(j).ingredient().getItems()[0].is(BuiltInRegistries.ITEM.get(id(name)))&&dev.cfood.cantonesedelight.world.GrocerTrades.PRODUCTS.stream().anyMatch(p->p.item().equals(id(name))&&p.tier().level==level),"actual Grocer tier source "+name);}}
        var taboo=processing.get(6);result(taboo.result(),new ItemStack(ModItems.BURNT_MESS.get()),"culinary taboo shows burnt mess result");check(taboo.groups().getFirst().ingredients().size()==1&&taboo.groups().getFirst().ingredients().getFirst().ingredient().getItems()[0].is(ModItems.BURNT_MESS.get()),"culinary taboo warning icon shows burnt mess");
        var advIds=List.of("root","first_seasonings","sausage_master","cookbook_in_hand","wok_hei","self_taught_chef","burnt_taboo","cantonese_steam","crispy_rice_essence","siu_mei_chop","dont_provoke_goose","god_of_cookery");
        for(String advId:advIds){
            var holder=s.getAdvancements().get(id(advId));check(holder!=null&&holder.value().display().isPresent(),"advancement loaded with display: "+advId);
            if(advId.equals("root"))check(holder.value().parent().isEmpty(),"root advancement defines Cantonese Delight tab");
            else check(holder.value().parent().isPresent()&&holder.value().parent().get().getNamespace().equals("cantonesedelight"),"advancement attached to Cantonese Delight tab: "+advId);
            keys.add("advancement.cantonesedelight."+advId+".title");keys.add("advancement.cantonesedelight."+advId+".description");
        }
        check(s.getAdvancements().get(id("god_of_cookery")).value().criteria().size()==22,"god_of_cookery covers all 22 dishes");
        for(String lang:List.of("en_us","zh_cn","zh_hk")){try(var stream=Gate131Audit.class.getResourceAsStream("/assets/cantonesedelight/lang/"+lang+".json")){var translations=JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(stream),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();for(String key:keys)check(translations.has(key)&&!translations.get(key).getAsString().isBlank(),"formal key "+lang+"/"+key);}catch(java.io.IOException failure){throw new IllegalStateException(failure);}}
        check(ModItems.ids().size()==75&&Gate120Audit.count(BuiltInRegistries.BLOCK)==20&&Gate120Audit.count(BuiltInRegistries.BLOCK_ENTITY_TYPE)==7&&Gate120Audit.count(BuiltInRegistries.MENU)==3&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"registry and58 Recipe unchanged");
        CantoneseDelight.LOGGER.info("GATE131 FORMAL DATA SUCCESS entries=29 categories=8,6,4,4,7");
    }

    public static void run(MinecraftServer s,String platform){pending=true;var l=s.overworld();l.getChunk(1,1);
        dev.architectury.event.events.common.TickEvent.SERVER_POST.register(new dev.architectury.event.events.common.TickEvent.Server(){int age;boolean ready,joined,finished;ServerPlayer player;List<ItemStack> before;
            public void tick(MinecraftServer current){if(current!=s||finished)return;try{if(++age==10){verify(s);if(!Boolean.getBoolean("cantonesedelight.gate131ClientServer")){finish(true,null);return;}l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s);l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,s);l.setDayTime(6000);for(int x=13;x<=20;x++)for(int z=13;z<=20;z++)l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());ready=true;CantoneseDelight.LOGGER.info("GATE131 CLIENT SERVER READY platform={}",platform);}
                var players=s.getPlayerList().getPlayers();if(ready&&!joined&&!players.isEmpty()){player=players.getFirst();player.getInventory().clearContent();player.teleportTo(16.5,300,16.5);player.getInventory().setItem(0,new ItemStack(ModItems.CANTONESE_COOKBOOK.get()));player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();before=Gate130Audit.inventory(player);joined=true;}if(joined&&players.isEmpty()){Gate130Audit.same(before,player);finish(true,null);}if(age>4800)throw new IllegalStateException("client timeout");
            }catch(Throwable failure){finish(false,failure);}}
            void finish(boolean ok,Throwable failure){finished=true;pending=false;Gate1Audit.passed=ok;if(ok)CantoneseDelight.LOGGER.info("GATE131 {} SUCCESS platform={}",joined?"CLIENT SERVER":"DEDICATED",platform);else CantoneseDelight.LOGGER.error("GATE131 FAILED platform="+platform,failure);s.halt(false);}
        });
    }
}
