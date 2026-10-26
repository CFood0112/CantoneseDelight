package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.item.DelightFoodItem;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import java.util.*;

/** Data/registry assertions before world creation; no GUI, game ticking, persistence or old Gate suites. */
public final class Gate91QuickAudit {
    static void check(boolean ok,String m){if(!ok)throw new IllegalStateException("Gate9.1 quick: "+m);CantoneseDelight.LOGGER.info("GATE91 PASS {}",m);}
    public static void run(MinecraftServer server,String platform){try{
        check(server.overworld()==null,"no world loaded; quick data check only");
        var items=List.of(ModItems.STEAMED_SEA_BASS.get(),ModItems.STUFFED_BELL_PEPPER.get(),ModItems.STEAMED_GARLIC_VERMICELLI_SHRIMP.get(),ModItems.STEAMED_EGG_CUSTARD.get());
        var effects=List.of(MobEffects.WATER_BREATHING,MobEffects.ABSORPTION,MobEffects.LUCK,MobEffects.REGENERATION);
        int[] n={5,5,6,4},duration={1200,600,1800,200},nourishment={3600,3600,3600,4800};float[] saturation={8F,7F,9.6F,6.4F};
        // Duration/key are now exposed by the minimally generalized shared food class.
        for(int i=0;i<4;i++){
            var stack=new ItemStack(items.get(i));var f=stack.get(DataComponents.FOOD);check(f!=null&&f.nutrition()==n[i]&&Math.abs(f.saturation()-saturation[i])<.001&&!f.canAlwaysEat(),"exact food and normal hunger requirement: "+BuiltInRegistries.ITEM.getKey(items.get(i)));
            check(f.effects().size()==1,"exactly one vanilla food effect");var entry=f.effects().getFirst();var effect=entry.effect();
            check(entry.probability()==1F&&effect.getEffect().equals(effects.get(i))&&effect.getAmplifier()==0&&effect.getDuration()==duration[i],"exact vanilla effect /amplifier0 /duration /100percent");
            check(items.get(i).getClass()==DelightFoodItem.class&&((DelightFoodItem)items.get(i)).delightEffectTicks()==nourishment[i],"same validated consumption class and exact existing FD nourishment duration");
        }
        check(BuiltInRegistries.MOB_EFFECT.keySet().stream().noneMatch(k->k.getNamespace().equals("cantonesedelight")),"no custom effects registered");check(BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("farmersdelight:nourishment")).isPresent(),"existing FD Nourishment holder available");
        var manager=server.getRecipeManager();check(ModItems.ids().size()==58&&manager.getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==40,"58 items /40 own recipes");
        int[] times={800,700,900,600};for(int i=0;i<4;i++){var id=BuiltInRegistries.ITEM.getKey(items.get(i));var r=manager.byKey(ResourceLocation.parse("cantonesedelight:steaming/"+id.getPath())).orElseThrow();check(r.value().getType()==ModRecipes.STEAMING.get()&&((dev.cfood.cantonesedelight.recipe.SteamingRecipe)r.value()).cookingTime()==times[i]&&r.value().getResultItem(server.registryAccess()).is(items.get(i))&&r.value().getResultItem(server.registryAccess()).getCount()==1,"unchanged steaming output/time: "+id);}
        var r=(CraftingRecipe)manager.byKey(ResourceLocation.parse("cantonesedelight:crafting/steamer")).orElseThrow().value();check(r instanceof ShapedRecipe,"steamer recipe is shaped");
        var grid=new ArrayList<ItemStack>();for(char c:"BSBB BBSB".toCharArray())grid.add(c=='B'?new ItemStack(Items.BAMBOO):c=='S'?new ItemStack(Items.STRING):ItemStack.EMPTY);
        var input=CraftingInput.of(3,3,grid);check(r.matches(input,null),"approved BSB/B B/BSB layout matches");var output=r.assemble(input,server.registryAccess());check(output.is(ModItems.STEAMER.get())&&output.getCount()==1,"six bamboo plus two string produces one steamer");
        grid.set(0,ItemStack.EMPTY);check(!r.matches(CraftingInput.of(3,3,grid),null),"missing bamboo does not match");
        CantoneseDelight.LOGGER.info("GATE91 QUICK SUCCESS platform={} worlds=0 ticks=0 recipes=40",platform);Runtime.getRuntime().halt(0);
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE91 QUICK FAILED platform="+platform,failure);Runtime.getRuntime().halt(1);}}
}
