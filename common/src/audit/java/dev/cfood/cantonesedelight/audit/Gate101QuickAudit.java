package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.item.DelightFoodItem;
import dev.cfood.cantonesedelight.registry.ModItems;
import dev.cfood.cantonesedelight.recipe.ClayPotRecipe;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import java.util.*;

/** Gate 10.1 data-only checks before any worlds are created or ticked. */
public final class Gate101QuickAudit {
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);CantoneseDelight.LOGGER.info("GATE101 PASS {}",message);}
    public static void run(MinecraftServer server,String platform){try{
        check(server.overworld()==null,"worlds=0 ticks=0");
        var ids=List.of("sizzling_chicken_claypot","hakka_stuffed_tofu_claypot","cantonese_sausage_claypot_rice","fermented_bean_curd_chicken","shrimp_congee","garlic_vermicelli_shrimp_claypot");
        int[] nutrition={6,5,7,6,3,5},comfort={4800,4800,6000,4800,2400,4800},ticks={400,400,900,600,100,600};
        float[] saturation={9.6F,8F,11.2F,9.6F,3.6F,8F};
        var effects=List.of(MobEffects.DAMAGE_BOOST,MobEffects.DAMAGE_RESISTANCE,MobEffects.DIG_SPEED,MobEffects.FIRE_RESISTANCE,MobEffects.REGENERATION,MobEffects.MOVEMENT_SPEED);
        for(int i=0;i<ids.size();i++){
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+ids.get(i)));
            var food=new ItemStack(item).get(DataComponents.FOOD);
            check(food!=null&&food.nutrition()==nutrition[i]&&Math.abs(food.saturation()-saturation[i])<.001F&&!food.canAlwaysEat(),ids.get(i)+" exact nutrition/saturation, normal hunger");
            check(food.effects().size()==1,"exactly one vanilla effect");var entry=food.effects().getFirst();var effect=entry.effect();
            check(entry.probability()==1F&&effect.getEffect().equals(effects.get(i))&&effect.getAmplifier()==0&&effect.getDuration()==ticks[i],"exact vanilla type/amplifier0/time/100percent");
            check(item.getClass()==DelightFoodItem.class&&((DelightFoodItem)item).delightEffect().equals(DelightFoodItem.COMFORT)&&((DelightFoodItem)item).delightEffectTicks()==comfort[i],"exact FD comfort only; no nourishment");
            var recipe=(ClayPotRecipe)server.getRecipeManager().byKey(ResourceLocation.parse("cantonesedelight:clay_pot_cooking/"+ids.get(i))).orElseThrow().value();
            check(recipe.result().is(item)&&recipe.result().getCount()==1&&recipe.servings()==(i==4?3:1),"unchanged recipe output/servings "+ids.get(i));
        }
        check(BuiltInRegistries.MOB_EFFECT.getHolder(DelightFoodItem.COMFORT).isPresent()&&BuiltInRegistries.MOB_EFFECT.keySet().stream().noneMatch(k->k.getNamespace().equals("cantonesedelight")),"existing FD comfort, no custom effects");
        var crispy=ModItems.CRISPY_RICE.get();var food=new ItemStack(crispy).get(DataComponents.FOOD);
        check(crispy.getClass()==Item.class&&food.nutrition()==2&&Math.abs(food.saturation()-2.4F)<.001F&&food.effects().isEmpty()&&!food.canAlwaysEat(),"crispy rice 2/.6 no effects, normal hunger");
        // The shared class rename must preserve the existing nourishment selection.
        for(String id:List.of("roast_goose_portion","roast_chicken_portion","crispy_roast_pork_portion","char_siu_portion","steamed_sea_bass","stuffed_bell_pepper","steamed_garlic_vermicelli_shrimp","steamed_egg_custard")){
            var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id));
            check(item instanceof DelightFoodItem&&((DelightFoodItem)item).delightEffect().equals(DelightFoodItem.NOURISHMENT),"existing nourishment preserved: "+id);
        }
        var manager=server.getRecipeManager();check(ModItems.ids().size()==65&&manager.getRecipes().stream().filter(r->r.id().getNamespace().equals("cantonesedelight")).count()==47,"65 items /47 recipes");
        var recipe=(CraftingRecipe)manager.byKey(ResourceLocation.parse("cantonesedelight:crafting/clay_pot")).orElseThrow().value();check(recipe instanceof ShapedRecipe,"clay pot shaped recipe loaded");
        var grid=new ArrayList<ItemStack>();for(String row:List.of("B B","B B","BBB"))for(char c:row.toCharArray())grid.add(c=='B'?new ItemStack(Items.BRICK):ItemStack.EMPTY);
        var input=CraftingInput.of(3,3,grid);check(recipe.matches(input,null),"seven brick correct pattern matches");var result=recipe.assemble(input,server.registryAccess());check(result.is(ModItems.CLAY_POT.get())&&result.getCount()==1,"one clay pot output");
        grid.set(0,ItemStack.EMPTY);check(!recipe.matches(CraftingInput.of(3,3,grid),null),"missing brick rejected");grid.set(0,new ItemStack(Items.BRICK));grid.set(4,new ItemStack(Items.BRICK));check(!recipe.matches(CraftingInput.of(3,3,grid),null),"filled center rejected");
        grid.set(4,ItemStack.EMPTY);grid.set(1,new ItemStack(Items.BRICK));grid.set(7,ItemStack.EMPTY);check(!recipe.matches(CraftingInput.of(3,3,grid),null),"same count wrong pattern rejected");
        check(manager.getRecipes().stream().filter(r->r.value() instanceof CraftingRecipe&&r.id().getNamespace().equals("cantonesedelight")&&r.value().getResultItem(server.registryAccess()).is(ModItems.CLAY_POT.get())).count()==1,"no second clay pot crafting recipe");
        CantoneseDelight.LOGGER.info("GATE101 QUICK SUCCESS platform={} worlds=0 ticks=0 recipes=47",platform);Runtime.getRuntime().halt(0);
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE101 QUICK FAILED platform="+platform,failure);Runtime.getRuntime().halt(1);}}
}
