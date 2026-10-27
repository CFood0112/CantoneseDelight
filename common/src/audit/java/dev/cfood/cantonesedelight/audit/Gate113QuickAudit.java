package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.item.DelightFoodItem;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.*;
import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import java.util.*;

/** Gate 11.3 data-only probe: no worlds, state-machine tests or persistence run. */
public final class Gate113QuickAudit {
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);CantoneseDelight.LOGGER.info("GATE113 PASS {}",message);}
    static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id));}
    static void food(String id,int nutrition,float modifier,int fdTicks,boolean comfort,Holder<MobEffect> vanilla,int ticks){
        var item=item(id);var f=new ItemStack(item).get(DataComponents.FOOD);
        check(f!=null&&f.nutrition()==nutrition&&Float.compare(f.saturation(),nutrition*modifier*2F)==0&&!f.canAlwaysEat(),id+" exact nutrition/saturation and normal hunger");
        check(item.getClass()==DelightFoodItem.class&&((DelightFoodItem)item).delightEffect().equals(comfort?DelightFoodItem.COMFORT:DelightFoodItem.NOURISHMENT)&&((DelightFoodItem)item).delightEffectTicks()==fdTicks,id+" exact existing FD effect only");
        check(f.effects().size()==(vanilla==null?0:1),id+" no extra effects");
        if(vanilla!=null){var e=f.effects().getFirst();check(e.probability()==1F&&e.effect().getEffect().equals(vanilla)&&e.effect().getDuration()==ticks&&e.effect().getAmplifier()==0,id+" exact Vanilla effect/amplifier0/time/100percent");}
    }
    static void crafting(MinecraftServer s,String id,String[] pattern,Item output){
        var manager=s.getRecipeManager();var r=manager.byKey(ResourceLocation.parse("cantonesedelight:crafting/"+id)).orElseThrow().value();
        check(r instanceof ShapedRecipe,id+" shaped recipe loaded");var recipe=(CraftingRecipe)r;
        var grid=new ArrayList<ItemStack>();for(String row:pattern)for(char c:row.toCharArray())grid.add(c=='I'?new ItemStack(Items.IRON_INGOT):c=='S'?new ItemStack(Items.STICK):ItemStack.EMPTY);
        var input=CraftingInput.of(3,3,grid);check(recipe.matches(input,null),id+" exact Owner pattern matches");var result=recipe.assemble(input,s.registryAccess());check(result.is(output)&&result.getCount()==1,id+" outputs exactly one");
        for(int i=0;i<9;i++){var copy=new ArrayList<>(grid);if(!copy.get(i).isEmpty()){copy.set(i,ItemStack.EMPTY);check(!recipe.matches(CraftingInput.of(3,3,copy),null),id+" missing ingredient rejected at "+i);}else{copy.set(i,new ItemStack(Items.IRON_INGOT));check(!recipe.matches(CraftingInput.of(3,3,copy),null),id+" extra ingredient rejected at "+i);}}
        var wrong=new ArrayList<>(grid);if(id.equals("wok")){Collections.swap(wrong,1,7);}else{Collections.swap(wrong,1,4);}
        check(!recipe.matches(CraftingInput.of(3,3,wrong),null),id+" same-count wrong pattern rejected");
        var mirrored=new ArrayList<ItemStack>();for(int y=0;y<3;y++)for(int x=0;x<3;x++)mirrored.add(grid.get(y*3+2-x));check(recipe.matches(CraftingInput.of(3,3,mirrored),null),id+" standard Vanilla mirrored shaped matching");
        check(manager.getRecipes().stream().filter(h->h.value() instanceof CraftingRecipe&&h.value().getResultItem(s.registryAccess()).is(output)).count()==1,id+" only one crafting recipe, no shapeless alternative");
    }
    public static void run(MinecraftServer s,String platform){try{
        check(s.overworld()==null,"worlds=0 ticks=0");
        food("beef_chow_fun",7,.8F,6000,false,MobEffects.MOVEMENT_SPEED,600);
        food("shrimp_scrambled_eggs",5,.8F,4800,false,MobEffects.REGENERATION,100);
        food("pineapple_sweet_and_sour_pork",7,.8F,6000,false,MobEffects.DAMAGE_BOOST,400);
        food("soy_sauce_shrimp",6,.8F,4800,false,MobEffects.DIG_SPEED,600);
        food("soy_sauce_fried_noodles",6,.8F,6000,false,null,0);
        food("ginger_scallion_beef",6,.8F,4800,false,MobEffects.DAMAGE_BOOST,400);
        food("shrimp_paste_water_spinach",4,.7F,3600,false,null,0);
        food("fermented_bean_curd_water_spinach",4,.7F,3600,false,null,0);
        // Shared helper changed only to permit absent Vanilla effects; protect all existing callers.
        food("roast_goose_portion",6,.8F,6000,false,MobEffects.DAMAGE_RESISTANCE,600);
        food("roast_chicken_portion",5,.8F,3600,false,MobEffects.MOVEMENT_SPEED,600);
        food("crispy_roast_pork_portion",5,.8F,3600,false,MobEffects.DAMAGE_BOOST,400);
        food("char_siu_portion",4,.8F,3600,false,MobEffects.DIG_SPEED,900);
        food("steamed_sea_bass",5,.8F,3600,false,MobEffects.WATER_BREATHING,1200);
        food("stuffed_bell_pepper",5,.7F,3600,false,MobEffects.ABSORPTION,600);
        food("steamed_garlic_vermicelli_shrimp",6,.8F,3600,false,MobEffects.LUCK,1800);
        food("steamed_egg_custard",4,.8F,4800,false,MobEffects.REGENERATION,200);
        food("sizzling_chicken_claypot",6,.8F,4800,true,MobEffects.DAMAGE_BOOST,400);
        food("hakka_stuffed_tofu_claypot",5,.8F,4800,true,MobEffects.DAMAGE_RESISTANCE,400);
        food("cantonese_sausage_claypot_rice",7,.8F,6000,true,MobEffects.DIG_SPEED,900);
        food("fermented_bean_curd_chicken",6,.8F,4800,true,MobEffects.FIRE_RESISTANCE,600);
        food("shrimp_congee",3,.6F,2400,true,MobEffects.REGENERATION,100);
        food("garlic_vermicelli_shrimp_claypot",5,.8F,4800,true,MobEffects.MOVEMENT_SPEED,600);
        check(BuiltInRegistries.MOB_EFFECT.getHolder(DelightFoodItem.NOURISHMENT).isPresent()&&BuiltInRegistries.MOB_EFFECT.keySet().stream().noneMatch(k->k.getNamespace().equals("cantonesedelight")),"reuse FD Nourishment, zero custom effect registrations");
        crafting(s,"wok",new String[]{"I I","IIS","III"},ModItems.WOK.get());
        crafting(s,"wok_spatula",new String[]{" I "," S "," S "},ModItems.WOK_SPATULA.get());
        var tool=new ItemStack(ModItems.WOK_SPATULA.get());check(tool.getMaxDamage()==256&&tool.getDamageValue()==0&&tool.getMaxStackSize()==1&&!tool.has(DataComponents.FOOD),"spatula durability256/stack1/plain tool unchanged");
        var recipes=s.getRecipeManager().getAllRecipesFor(ModRecipes.WOK_COOKING.get());check(recipes.size()==8,"all eight formal Wok recipes loaded");
        for(int i=0;i<8;i++){final int index=i;var r=recipes.stream().filter(h->h.id().equals(Gate112Audit.id("wok_cooking/"+Gate112Audit.IDS[index]))).findFirst().orElseThrow().value();check(r.matches(new dev.cfood.cantonesedelight.recipe.WokRecipe.Input(Gate112Audit.stacks(Gate112Audit.ONE[i]),Gate112Audit.stacks(Gate112Audit.TWO[i])),null)&&r.result().is(item(Gate112Audit.IDS[i]))&&r.result().getCount()==1,"unchanged formal stages/output "+Gate112Audit.IDS[i]);}
        check(ModItems.ids().size()==74&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==57,"74 items /57 recipes");
        CantoneseDelight.LOGGER.info("GATE113 QUICK SUCCESS platform={} worlds=0 ticks=0 items=74 recipes=57",platform);Runtime.getRuntime().halt(0);
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE113 QUICK FAILED platform="+platform,failure);Runtime.getRuntime().halt(1);}}
}
