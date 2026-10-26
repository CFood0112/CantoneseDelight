package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Incremental portion/food verification only; no old full Gate suites. */
public final class Gate81Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16);
    public static final String[] WHOLE={"roast_goose","roast_chicken","crispy_roast_pork","char_siu"};
    static final String[] RAW={"raw_roast_goose","raw_roast_chicken","raw_crispy_roast_pork","raw_char_siu"};
    static final AABB BOX=new AABB(POS).inflate(6);
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate 8.1: "+m);}
    static void clean(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static void finish(MinecraftServer s,String platform,Throwable failure){
        pending=false;Gate1Audit.passed=failure==null;for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)s.overworld().setChunkForced(x,z,false);
        if(failure==null)CantoneseDelight.LOGGER.info("GATE81 AUDIT SUCCESS platform={}",platform);else CantoneseDelight.LOGGER.error("GATE81 AUDIT FAILED platform="+platform,failure);s.halt(false);
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;var l=s.overworld();for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)l.setChunkForced(x,z,true);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed;boolean started;public void tick(MinecraftServer current){if(current!=s||started||++elapsed<25)return;started=true;try{
            if(Boolean.getBoolean("cantonesedelight.gate81ClientServer")){clientServer(s,platform);return;}
            food(s);cutting(s);roasting(s);finish(s,platform,null);
        }catch(Throwable f){finish(s,platform,f);}}});
    }
    static void food(MinecraftServer s){
        var l=s.overworld();check(ModItems.ids().size()==53&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==35,"53 items /35 recipes");
        var tag=TagKey.create(Registries.ITEM,ResourceLocation.parse("c:foods/cooked_meat"));var nourishment=BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("farmersdelight:nourishment")).orElseThrow();
        var buffs=List.of(MobEffects.DAMAGE_RESISTANCE,MobEffects.MOVEMENT_SPEED,MobEffects.DAMAGE_BOOST,MobEffects.DIG_SPEED);
        int[] nutrition={6,5,5,4},nourishTicks={6000,3600,3600,3600},buffTicks={600,600,400,900};
        for(int i=0;i<4;i++){
            var p=actor(l);var whole=stack(WHOLE[i],1);p.setItemInHand(InteractionHand.MAIN_HAND,whole);p.getFoodData().setFoodLevel(10);
            check(!whole.has(DataComponents.FOOD)&&!whole.is(tag)&&whole.use(l,p,InteractionHand.MAIN_HAND).getResult()==InteractionResult.PASS&&p.getActiveEffects().isEmpty()&&whole.getCount()==1,"whole item cannot eat, has no food/effects/cooked-meat tag: "+WHOLE[i]);
            var portion=stack(WHOLE[i]+"_portion",2);var food=portion.get(DataComponents.FOOD);check(food!=null&&food.nutrition()==nutrition[i]&&Math.abs(food.saturation()-nutrition[i]*1.6)<.001,"frozen portion food properties: "+WHOLE[i]);
            check(portion.is(tag)&&food.effects().size()==1&&food.effects().getFirst().probability()==1F,"portion tag and exactly one deterministic vanilla FoodProperties effect");
            p.getFoodData().setSaturation(0);p.setItemInHand(InteractionHand.MAIN_HAND,portion);
            check(portion.use(l,p,InteractionHand.MAIN_HAND).getResult().consumesAction(),"normal food-use action starts");
            var remainder=portion.finishUsingItem(l,p);p.setItemInHand(InteractionHand.MAIN_HAND,remainder);
            check(remainder.getCount()==1&&p.getFoodData().getFoodLevel()==10+nutrition[i]&&Math.abs(p.getFoodData().getSaturationLevel()-nutrition[i]*1.6)<.001,"actual vanilla eating completion consumes1 and adds exact nutrition/saturation");
            var a=p.getEffect(nourishment);var b=p.getEffect(buffs.get(i));check(a!=null&&a.getAmplifier()==0&&a.getDuration()==nourishTicks[i]&&b!=null&&b.getAmplifier()==0&&b.getDuration()==buffTicks[i],"actual FD Nourishment + frozen vanilla buff exact durations: "+WHOLE[i]);
            check(p.getActiveEffects().size()==2,"no unauthorized extra effects");
        }
        check(stack("raw_goose_meat",1).get(DataComponents.FOOD).equals(net.minecraft.world.food.Foods.CHICKEN)&&stack("cooked_goose_meat",1).get(DataComponents.FOOD).equals(net.minecraft.world.food.Foods.COOKED_CHICKEN)&&stack("cooked_goose_meat",1).is(tag),"ordinary goose meat properties and cooked tag frozen");
        check(s.getRecipeManager().getRecipes().stream().filter(h->Arrays.stream(WHOLE).anyMatch(id->h.value().getResultItem(s.registryAccess()).is(item(id)))).allMatch(h->h.value().getType()==ModRecipes.ROASTING.get()),"only roasting produces whole intermediates; no portion-to-whole reverse recipe");
    }
    @SuppressWarnings({"rawtypes","unchecked"}) static void cutting(MinecraftServer s)throws Exception{
        var l=s.overworld();var knives=BuiltInRegistries.ITEM.stream().filter(i->new ItemStack(i).is(TagKey.create(Registries.ITEM,ResourceLocation.parse("c:tools/knife")))).toList();check(!knives.isEmpty(),"legal knives discovered by tag");
        var inputClass=Class.forName("vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput");var type=BuiltInRegistries.RECIPE_TYPE.get(ResourceLocation.parse("farmersdelight:cutting"));
        for(String id:WHOLE)for(var tool:knives){
            clean(l);l.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(POS,BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cutting_board")).defaultBlockState());
            RecipeInput input=(RecipeInput)inputClass.getConstructor(ItemStack.class,ItemStack.class).newInstance(stack(id,1),new ItemStack(tool));
            var matches=s.getRecipeManager().getRecipes().stream().filter(h->h.value().getType()==type&&((Recipe)h.value()).matches(input,l)).toList();check(matches.size()==1&&matches.getFirst().id().toString().equals("cantonesedelight:cutting/"+id),"unique cutting recipe, no collision: "+id+" / "+BuiltInRegistries.ITEM.getKey(tool));
            var board=l.getBlockEntity(POS);var cls=board.getClass();cls.getMethod("addItem",ItemStack.class).invoke(board,stack(id,2));var process=cls.getMethod("processStoredItemUsingTool",ItemStack.class,Player.class);var p=actor(l);fill(p);var knife=new ItemStack(tool);p.getInventory().setItem(0,knife);
            for(Item other:List.of(Items.SHEARS,Items.IRON_AXE,Items.STICK))check(!(boolean)process.invoke(board,new ItemStack(other),p),"non-knife rejects recipe");
            for(int n=1;n<=2;n++){
                check((boolean)process.invoke(board,knife,p),"actual FD cutting succeeds");check(((ItemStack)cls.getMethod("getStoredItem").invoke(board)).getCount()==2-n&&drops(l,BOX,item(id+"_portion"))==3*n,"each cut consumes1 whole, yields3 portions");
                check(knife.getCount()==1&&(!knife.isDamageableItem()||knife.getDamageValue()==n),"knife retained with normal durability");check(l.getEntitiesOfClass(ItemEntity.class,BOX).stream().allMatch(e->e.getItem().is(item(id+"_portion"))),"no byproducts");
            }
            check(RoastingOvenBlockEntity.recipe(l,stack(id+"_portion",1))==null,"portion is not a roasting blank");
        }clean(l);CantoneseDelight.LOGGER.info("GATE81 CUTTING SUCCESS knifeCount={} recipes=4",knives.size());
    }
    static void roasting(MinecraftServer s){
        var l=s.overworld();for(int i=0;i<4;i++){
            var b=Gate8Audit.fresh(l,POS);var r=RoastingOvenBlockEntity.recipe(l,stack(RAW[i],1));check(r!=null&&r.cookingTime()==1200&&r.result().is(item(WHOLE[i]))&&r.result().getCount()==1,"unchanged roasting recipe "+RAW[i]);
            b.setItem(0,stack(RAW[i],1));b.setItem(6,new ItemStack(Items.COAL));Gate8Audit.ticks(b,1199);check(b.getItem(3).isEmpty(),"no early whole roast at1199");Gate8Audit.ticks(b,1);check(b.getItem(3).is(item(WHOLE[i]))&&!b.getItem(3).has(DataComponents.FOOD)&&b.getItem(0).isEmpty(),"1200 produces correct non-edible whole, not portions");
        }CantoneseDelight.LOGGER.info("GATE81 MINIMAL ROASTING SUCCESS recipes=4");
    }
    static void clientServer(MinecraftServer s,String platform){
        var l=s.overworld();var b=Gate8Audit.fresh(l,POS);clean(l);for(int x=13;x<=21;x++)for(int z=13;z<=21;z++)l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){boolean joined,started;int elapsed;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;var ps=s.getPlayerList().getPlayers();
            if(!joined&&!ps.isEmpty()){joined=true;var p=ps.getFirst();p.getInventory().clearContent();p.removeAllEffects();p.getFoodData().setFoodLevel(10);p.getFoodData().setSaturation(0);p.getInventory().setItem(0,stack("roast_goose_portion",1));p.teleportTo(16.5,300,19.5);p.inventoryMenu.broadcastChanges();}
            if(joined&&!started&&!ps.isEmpty()&&ps.getFirst().containerMenu instanceof RoastingOvenMenu){started=true;b.setItem(0,stack(RAW[0],1));var tag=b.saveCustomOnly(s.registryAccess());tag.putIntArray("Progress",new int[]{1080,0,0});tag.putIntArray("Duration",new int[]{1200,0,0});b.loadCustomOnly(tag,s.registryAccess());b.setItem(6,new ItemStack(Items.COAL));}
            if(joined&&ps.isEmpty()){check(started,"actual roasting GUI opened on network client");finish(s,platform,null);}if(elapsed>2400)throw new IllegalStateException("client timeout");
        }catch(Throwable f){finish(s,platform,f);}}});CantoneseDelight.LOGGER.info("GATE81 CLIENT SERVER READY platform={}",platform);
    }
}
