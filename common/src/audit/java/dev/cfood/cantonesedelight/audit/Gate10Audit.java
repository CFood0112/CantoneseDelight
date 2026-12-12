package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ClayPotBlock.Stage;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Clay Pot only; no historical full suites or changed shared heat rules. */
public final class Gate10Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16),REMOTE=new BlockPos(16000,200,16000);
    static final AABB BOX=new AABB(POS).inflate(6);
    static final String[] RESULTS={"sizzling_chicken_claypot","hakka_stuffed_tofu_claypot","cantonese_sausage_claypot_rice","fermented_bean_curd_chicken","shrimp_congee","garlic_vermicelli_shrimp_claypot"};
    static final String[][] INPUTS={{"minecraft:chicken","scallion","ginger","garlic","soy_sauce","minecraft:sugar","salt","oyster_sauce"},{"tofu","minced_pork","scallion","salt","soy_sauce"},{"farmersdelight:rice","cantonese_sausage","soy_sauce","minecraft:sugar","oyster_sauce"},{"minecraft:chicken","scallion","ginger","garlic","fermented_bean_curd","soy_sauce","minecraft:sugar"},{"farmersdelight:rice","shrimp","ginger","scallion","salt"},{"vermicelli","shrimp","garlic","scallion","soy_sauce","salt"}};
    static final int[] WATER={0,0,1,0,3,1},TIME={400,400,500,400,600,400},SERVINGS={1,1,1,1,3,1},BOTTLES={2,1,2,1,0,1};
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate10: "+m);}
    static void log(String m){CantoneseDelight.LOGGER.info("GATE10 {}",m);}
    static void clean(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static ClayPotBlockEntity fresh(ServerLevel l,BlockPos p,boolean heat){l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(p.below(),(heat?Blocks.CAMPFIRE:Blocks.STONE).defaultBlockState());l.setBlockAndUpdate(p,ModBlocks.CLAY_POT.get().defaultBlockState());return (ClayPotBlockEntity)l.getBlockEntity(p);}
    static void ticks(ClayPotBlockEntity b,int n){for(int i=0;i<n;i++)ClayPotBlockEntity.tick(b.getLevel(),b.getBlockPos(),b.getBlockState(),b);}
    static void click(ClayPotBlockEntity b,Player p,ItemStack held){p.setItemInHand(InteractionHand.MAIN_HAND,held);b.interact(p,InteractionHand.MAIN_HAND);}
    static void put(ClayPotBlockEntity b,int recipe){var p=actor((ServerLevel)b.getLevel());for(String id:INPUTS[recipe])click(b,p,stack(id,1));}
    static void water(ClayPotBlockEntity b,int n){var p=actor((ServerLevel)b.getLevel());for(int i=0;i<n;i++)click(b,p,PotionContents.createItemStack(Items.POTION,Potions.WATER));}
    static CompoundTag tag(ClayPotBlockEntity b){return b.saveCustomOnly(b.getLevel().registryAccess());}
    static void load(ClayPotBlockEntity b,CompoundTag t){b.loadCustomOnly(t,b.getLevel().registryAccess());b.setChanged();}
    static int glass(ServerLevel l){return drops(l,BOX,Items.GLASS_BOTTLE);}
    static void tickets(ServerLevel l,boolean on){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)l.setChunkForced(x,z,on);}
    static void finish(MinecraftServer s,String platform,String status,Throwable f){pending=false;Gate1Audit.passed=f==null;tickets(s.overworld(),false);s.overworld().setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);if(f==null)log(status+" platform="+platform);else CantoneseDelight.LOGGER.error("GATE10 FAILED platform="+platform,f);s.halt(false);}
    public static void run(MinecraftServer s,String platform){pending=true;tickets(s.overworld(),true);TickEvent.SERVER_POST.register(new TickEvent.Server(){int warm;boolean done;public void tick(MinecraftServer current){if(current!=s||done||++warm<25)return;done=true;try{
        if(Boolean.getBoolean("cantonesedelight.gate10Edges")){extraAndBottleFixtures(s);finish(s,platform,"EXTRA INGREDIENT AND BOTTLE SNAPSHOT PREPARED",null);return;}
        if(Boolean.getBoolean("cantonesedelight.gate10BottleReload")){bottleReload(s);finish(s,platform,"BOTTLE NEW JVM SUCCESS",null);return;}
        if(Boolean.getBoolean("cantonesedelight.gate10Reload")){reload(s);finish(s,platform,"NEW JVM SUCCESS",null);return;}if(Boolean.getBoolean("cantonesedelight.gate10ClientServer")){Gate10ClientFixture.start(s,platform);return;}
        registry(s);SingleBlockRecoveryAudit.run(s);ingredients(s);waterChecks(s);recipes(s);collectAndBreak(s);unload(s,platform);
    }catch(Throwable f){finish(s,platform,"",f);}}});}
    static void registry(MinecraftServer s){check(ModItems.ids().size()==76&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"76 Item /58 Recipe");check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==20&&BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==7,"20 Block /7 BE");check(BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==6&&BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3,"6 Types /3 unchanged Menus");for(String id:RESULTS)check(stack(id,1).has(DataComponents.FOOD),"Gate10.1 food: "+id);check(new ItemStack(ModItems.CRISPY_RICE.get()).has(DataComponents.FOOD),"Gate10.1 crispy rice food");check(s.getRecipeManager().getRecipes().stream().anyMatch(h->h.value().getResultItem(s.registryAccess()).is(ModItems.CLAY_POT.get())),"Gate10.1 clay pot crafting");}
    static void ingredients(MinecraftServer s){
        var l=s.overworld();var b=fresh(l,POS,true);var p=actor(l);water(b,3);
        for(Item item:List.of(Items.CARROT,Items.POTATO,Items.APPLE,Items.BEEF,Items.EGG,Items.SUGAR,Items.PUMPKIN_SEEDS))check(ClayPotBlockEntity.accepts(new ItemStack(item)),"broad cooking material accepted independently: "+item);
        check(ClayPotBlockEntity.accepts(stack("farmersdelight:raw_pasta",1))&&ClayPotBlockEntity.accepts(stack("farmersdelight:rice",1)),"actual FD grain/pasta tags and IDs accepted");
        for(Item item:List.of(Items.DIAMOND,Items.DIRT,Items.COBBLESTONE,Items.IRON_PICKAXE,Items.IRON_SWORD,Items.TORCH)){var held=new ItemStack(item,1);click(b,p,held);check(held.getCount()==1&&b.ingredients().isEmpty(),"non-cooking material rejected without consumption");}
        for(int i=0;i<8;i++)click(b,p,new ItemStack(Items.CARROT,2));var held=new ItemStack(Items.APPLE,2);click(b,p,held);check(b.ingredients().size()==8&&b.ingredients().stream().allMatch(st->st.getCount()==1)&&held.getCount()==2,"8 single-item positions and ninth rejected");ticks(b,10);check(b.stage()==Stage.IDLE&&b.water()==3&&b.progress()==0,"impossible but food-only batch stays inert and does not consume water");p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==7,"LIFO withdraw food from invalid batch");
        b=fresh(l,POS,false);p.setShiftKeyDown(false);click(b,p,new ItemStack(Items.CARROT));click(b,p,new ItemStack(Items.APPLE));p.setShiftKeyDown(true);p.getInventory().clearContent();click(b,p,ItemStack.EMPTY);check(inventoryCount(p,Items.APPLE)==1&&b.ingredients().getFirst().is(Items.CARROT),"exact last-in-first-out");
        check(ClayPotBlockEntity.accepts(new ItemStack(Items.BEEF)),"acceptance does not depend on existing pot contents");log("BROAD INGREDIENTS CAPACITY LIFO SUCCESS");
    }
    static void waterChecks(MinecraftServer s){var l=s.overworld();var b=fresh(l,POS,false);var p=actor(l);
        for(int i=1;i<=3;i++){p.getInventory().clearContent();click(b,p,PotionContents.createItemStack(Items.POTION,Potions.WATER));check(b.water()==i&&inventoryCount(p,Items.GLASS_BOTTLE)==1,"water bottle +1 with immediate glass");}var held=PotionContents.createItemStack(Items.POTION,Potions.WATER);click(b,p,held);check(b.water()==3&&held.getCount()==1,"full reserve refuses bottle without consumption");
        b=fresh(l,POS,false);water(b,1);p.getInventory().clearContent();click(b,p,new ItemStack(Items.WATER_BUCKET));check(b.water()==3&&inventoryCount(p,Items.BUCKET)==1,"bucket tops partial water to3 and returns bucket");held=new ItemStack(Items.WATER_BUCKET);click(b,p,held);check(held.getCount()==1&&b.water()==3,"full reserve refuses bucket");
        for(var invalid:List.of(PotionContents.createItemStack(Items.POTION,Potions.POISON),new ItemStack(Items.MILK_BUCKET),new ItemStack(Items.LAVA_BUCKET))){click(b,p,invalid);check(b.water()==3,"other liquids never add water");}log("WATER CHARGES CONTAINERS SUCCESS");}
    static void recipes(MinecraftServer s){var l=s.overworld();for(int r=0;r<6;r++){
        var b=fresh(l,POS,false);put(b,r);water(b,3);var p=actor(l);p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);ticks(b,5);check(b.stage()==Stage.IDLE&&b.water()==3,"missing ingredient does not match");click(b,p,stack(INPUTS[r][INPUTS[r].length-1],1));ticks(b,5);check(b.stage()==Stage.IDLE&&b.water()==3,"no heat cannot start or debit water");
        var json=s.getRecipeManager().getAllRecipesFor(ModRecipes.CLAY_POT_COOKING.get()).stream().filter(h->h.value().matches(new RecipeInput(){public int size(){return b.ingredients().size();}public ItemStack getItem(int i){return b.ingredients().get(i);}},l)).toList();check(json.size()==1,"unique complete unordered recipe "+RESULTS[r]);var recipe=json.getFirst().value();check(recipe.water()==WATER[r]&&recipe.cookingTime()==TIME[r]&&recipe.servings()==SERVINGS[r]&&recipe.crispyRice()==(r==2),"exact frozen recipe parameters");var ops=RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,s.registryAccess());check(dev.cfood.cantonesedelight.recipe.ClayPotRecipe.CODEC.codec().parse(ops,dev.cfood.cantonesedelight.recipe.ClayPotRecipe.CODEC.codec().encodeStart(ops,recipe).getOrThrow()).getOrThrow().servings()==SERVINGS[r],"codec round trip");
        // Withdraw all, shuffle and reinsert, preserving single-item input count.
        var list=new ArrayList<>(b.ingredients());while(!b.ingredients().isEmpty())click(b,p,ItemStack.EMPTY);p.setShiftKeyDown(false);Collections.shuffle(list,new Random(r));for(var st:list)click(b,p,st.copy());l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());ticks(b,1);check(b.stage()==Stage.COOKING&&b.progress()==1&&b.water()==3-WATER[r],"start charges water once and locks");
        int n=b.ingredients().size();click(b,p,new ItemStack(Items.CARROT));p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==n,"active add/withdraw locked");l.setBlockAndUpdate(POS.below(),Blocks.AIR.defaultBlockState());ticks(b,10);check(b.stage()==Stage.PAUSED&&b.progress()==1&&b.water()==3-WATER[r],"loss of heat pauses without refund");click(b,p,ItemStack.EMPTY);check(b.ingredients().size()==n,"paused lock");l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());ticks(b,TIME[r]-2);check(b.progress()==TIME[r]-1&&b.stage()==Stage.COOKING,"no early completion boundary");clean(l);ticks(b,1);check(b.stage()==Stage.READY&&b.servings()==SERVINGS[r]&&b.ingredients().isEmpty()&&glass(l)==BOTTLES[r],"exact boundary and once-only completion remainders");
        var saved=tag(b);load(b,saved);ticks(b,20);check(glass(l)==BOTTLES[r],"ready load cannot replay completion remainders");p.setShiftKeyDown(false);click(b,p,new ItemStack(Items.CARROT));check(b.stage()==Stage.READY&&b.ingredients().isEmpty(),"READY rejects new ingredients");
    }
        var b=fresh(l,POS,true);put(b,4);water(b,2);ticks(b,10);check(b.stage()==Stage.IDLE&&b.water()==2,"insufficient3 water never charges");water(b,1);ticks(b,1);check(b.water()==0&&b.stage()==Stage.COOKING,"sufficient3 charged once");log("SIX RECIPES BOUNDARIES WATER LOCK REMAINDERS SUCCESS");
    }
    static void malformedReady(MinecraftServer s){
        var l=s.overworld();var p=actor(l);p.getInventory().selected=8;
        for (int recipe : new int[]{2, 4}) {
            var pot = fresh(l,POS,true);
            put(pot,recipe);water(pot,3);ticks(pot,TIME[recipe]);
            if (recipe == 4) click(pot,p,ItemStack.EMPTY);
            var saved = tag(pot);
            saved.putInt("Servings", 64);
            if (recipe == 2) saved.remove("BatchTotal");
            load(pot,saved);
            load(pot,tag(pot));
            int expected = recipe == 2 ? 1 : 2;
            if (recipe == 2) {
                click(pot,p,ItemStack.EMPTY);
                check(inventoryCount(p,item(RESULTS[recipe]))==1 && pot.servings()==0,"one rice even with corrupt positive servings");
            } else {
                pot.dropContents();
                check(drops(l,BOX,item(RESULTS[recipe]))==expected,"only unclaimed congee drops on immediate break after reload");
            }
            p.getInventory().clearContent();
        }
        for(String bad:List.of("missing","wrong type","zero","negative")){
            var b=fresh(l,POS,false);var t=tag(b);t.putString("Stage","ready");t.put("Result",stack(RESULTS[0],1).save(l.registryAccess()));
            t.remove("Servings");if(bad.equals("wrong type"))t.putString("Servings","1");
            if(bad.equals("zero"))t.putInt("Servings",0);if(bad.equals("negative"))t.putInt("Servings",-1);
            var inputs=new ListTag();if(bad.equals("wrong type"))inputs.add(new ItemStack(Items.CARROT).save(l.registryAccess()));t.put("Inputs",inputs);
            load(b,t);ticks(b,1);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);
            if(bad.equals("wrong type"))check(b.ingredients().size()==1&&b.ingredients().getFirst().is(Items.CARROT),"cancelled READY preserves actual input");

            check(b.stage()==Stage.IDLE&&inventoryCount(p,item(RESULTS[0]))==0,"invalid READY has no claim: "+bad);
        }
    }
    static void collectAndBreak(MinecraftServer s){malformedReady(s);var l=s.overworld();var p=actor(l);p.getInventory().selected=8;for(int r=0;r<6;r++){var b=fresh(l,POS,true);put(b,r);water(b,3);ticks(b,TIME[r]);p.getInventory().clearContent();for(int n=1;n<=SERVINGS[r];n++){click(b,p,ItemStack.EMPTY);check(inventoryCount(p,item(RESULTS[r]))==n,"one serving per empty-hand click");}if(r==2){check(b.stage()==Stage.CRISPY_RICE_READY,"rice transitions to guaranteed crispy state");click(b,p,new ItemStack(Items.CARROT));check(b.stage()==Stage.CRISPY_RICE_READY,"crispy state rejects input");click(b,p,ItemStack.EMPTY);check(inventoryCount(p,ModItems.CRISPY_RICE.get())==1,"one crispy rice");}check(b.stage()==Stage.IDLE,"all servings claimed resets batch");click(b,p,ItemStack.EMPTY);check(inventoryCount(p,item(RESULTS[r]))==SERVINGS[r],"no fourth congee or extra meal");}
        for(String mode:List.of("idle","cooking","paused","ready","congee2","crispy","riceReady")){
            var b=fresh(l,POS,true);int r=mode.equals("crispy")||mode.equals("riceReady")?2:4;put(b,r);water(b,3);if(!mode.equals("idle"))ticks(b,mode.equals("cooking")||mode.equals("paused")?17:TIME[r]);if(mode.equals("paused")){l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());ticks(b,1);}if(mode.equals("congee2")||mode.equals("crispy")){p.getInventory().clearContent();click(b,p,ItemStack.EMPTY);}clean(l);
            var expected=new HashMap<Item,Integer>();if(b.stage()==Stage.IDLE||b.stage()==Stage.COOKING||b.stage()==Stage.PAUSED)for(var st:b.ingredients())expected.merge(st.getItem(),st.getCount(),Integer::sum);else if(b.stage()==Stage.CRISPY_RICE_READY)expected.put(ModItems.CRISPY_RICE.get(),1);else{expected.put(item(RESULTS[r]),b.servings());if(r==2)expected.put(ModItems.CRISPY_RICE.get(),1);}expected.put(ModItems.CLAY_POT.get(),1);
            l.destroyBlock(POS,true);var actual=new HashMap<Item,Integer>();for(var e:l.getEntitiesOfClass(ItemEntity.class,BOX))actual.merge(e.getItem().getItem(),e.getItem().getCount(),Integer::sum);check(actual.equals(expected),"break exact conservation and no repeated containers mode="+mode);
        }
        clean(l);var b=fresh(l,POS,true);put(b,0);l.setBlockAndUpdate(POS.below(),Blocks.HOPPER.defaultBlockState());var hopper=(HopperBlockEntity)l.getBlockEntity(POS.below());for(int i=0;i<40;i++)HopperBlockEntity.pushItemsTick(l,POS.below(),l.getBlockState(POS.below()),hopper);check(hopper.isEmpty()&&b.ingredients().size()==8,"not a Container: hopper cannot extract");clean(l);log("SERVINGS CRISPY BREAK AUTOMATION SUCCESS");
    }
    static BlockPos fixture(int i){return POS.offset(i*3,0,0);}
    static void extraAndBottleFixtures(MinecraftServer s){
        var l=s.overworld();var b=fresh(l,POS,true);put(b,1);water(b,3);var p=actor(l);click(b,p,new ItemStack(Items.CARROT));ticks(b,10);check(b.stage()==Stage.IDLE&&b.ingredients().size()==6&&b.water()==3,"valid ingredients plus extra non-recipe carrot retained without start or water debit");p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);ticks(b,1);check(b.stage()==Stage.COOKING&&b.water()==3,"withdrawing extra food restores complete match, dry recipe consumes zero water");
        for(int i=5;i<=6;i++){
            for(int x=-1;x<=1;x++)for(int z=-2;z<=2;z++)l.setBlockAndUpdate(fixture(i).offset(x,-1,z),Blocks.STONE.defaultBlockState());
            l.getEntitiesOfClass(ItemEntity.class,new AABB(fixture(i)).inflate(3)).forEach(ItemEntity::discard);var pot=fresh(l,fixture(i),true);put(pot,0);water(pot,2);ticks(pot,i==5?177:400);if(i==5){l.setBlockAndUpdate(fixture(i).below(),Blocks.STONE.defaultBlockState());ticks(pot,1);check(tag(pot).getList("Remainders",Tag.TAG_COMPOUND).size()==2,"active snapshot contains two bottle returns");}else check(pot.stage()==Stage.READY,"ready bottle fixture");
        }
    }
    static void bottleReload(MinecraftServer s){
        var l=s.overworld();var active=(ClayPotBlockEntity)l.getBlockEntity(fixture(5));check(active.stage()==Stage.PAUSED&&active.progress()==177&&active.water()==2&&tag(active).getList("Remainders",Tag.TAG_COMPOUND).size()==2,"new JVM restores bottle batch, remainder snapshot and unused water");
        var box=new AABB(fixture(5)).inflate(1.4,3,2);check(drops(l,box,Items.GLASS_BOTTLE)==0,"unfinished batch has not emitted bottles");l.setBlockAndUpdate(fixture(5).below(),Blocks.CAMPFIRE.defaultBlockState());ticks(active,223);check(active.stage()==Stage.READY&&drops(l,box,Items.GLASS_BOTTLE)==2,"restarted batch completes exactly once with two bottles");ticks(active,100);check(drops(l,box,Items.GLASS_BOTTLE)==2,"ready ticks do not replay bottles");
        var ready=(ClayPotBlockEntity)l.getBlockEntity(fixture(6));var readyBox=new AABB(fixture(6)).inflate(1.4,3,2);check(ready.stage()==Stage.READY&&tag(ready).getList("Remainders",Tag.TAG_COMPOUND).isEmpty()&&drops(l,readyBox,Items.GLASS_BOTTLE)==2,"new JVM restores already-ready meal and already-emitted two bottle entities");ticks(ready,50);var p=actor(l);click(ready,p,ItemStack.EMPTY);ticks(ready,10);check(drops(l,readyBox,Items.GLASS_BOTTLE)==2,"restart then claim cannot emit bottles again");
    }
    static void saveFixtures(MinecraftServer s){var l=s.overworld();for(int i=0;i<5;i++){var b=fresh(l,fixture(i),true);put(b,i==4?2:4);water(b,3);if(i==0){l.setBlockAndUpdate(fixture(i).below(),Blocks.STONE.defaultBlockState());continue;}ticks(b,i==1?123:i==2?234:i==4?500:600);if(i==1||i==2)l.setBlockAndUpdate(fixture(i).below(),Blocks.STONE.defaultBlockState());if(i==2)ticks(b,1);if(i==3||i==4){var p=actor(l);click(b,p,ItemStack.EMPTY);}}}
    static void reload(MinecraftServer s){var l=s.overworld();for(int i=0;i<5;i++){var b=(ClayPotBlockEntity)l.getBlockEntity(fixture(i));check(b!=null,"new JVM pot restored");if(i==0){check(b.stage()==Stage.IDLE&&b.ingredients().size()==5&&b.water()==3,"idle order/water saved");var p=actor(l);p.setShiftKeyDown(true);click(b,p,ItemStack.EMPTY);check(inventoryCount(p,ModItems.SALT.get())==1,"saved LIFO order");}else if(i==1||i==2){check(b.stage()==Stage.PAUSED&&b.progress()==(i==1?123:234)&&b.water()==0&&b.recipeId()!=null,"new JVM active/paused exact batch preserved");l.setBlockAndUpdate(fixture(i).below(),Blocks.CAMPFIRE.defaultBlockState());ticks(b,600-b.progress());check(b.stage()==Stage.READY&&b.servings()==3,"resumes only remaining ticks");}else if(i==3){check(b.stage()==Stage.READY&&b.servings()==2,"partly collected congee remains2");var p=actor(l);p.getInventory().selected=8;click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inventoryCount(p,ModItems.SHRIMP_CONGEE.get())==2,"no fourth serving after restart");}else{check(b.stage()==Stage.CRISPY_RICE_READY,"unclaimed crispy saved");var p=actor(l);p.getInventory().selected=8;click(b,p,ItemStack.EMPTY);click(b,p,ItemStack.EMPTY);check(inventoryCount(p,ModItems.CRISPY_RICE.get())==1,"crispy only once after restart");}}}
    static void unload(MinecraftServer s,String platform){var l=s.overworld();l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);var initial=fresh(l,REMOTE,true);put(initial,4);water(initial,3);TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,baseline;ClayPotBlockEntity b=initial;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;if(phase==0&&elapsed>=30&&b.progress()>0){l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;elapsed=0;}else if(phase==1&&l.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){baseline=b.progress();phase=2;elapsed=0;}else if(phase==2&&elapsed>=40){check(b.progress()==baseline,"actual unload credits no ticks");l.setDayTime(l.getDayTime()+2400000);l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);l.getChunk(REMOTE);b=(ClayPotBlockEntity)l.getBlockEntity(REMOTE);check(b.progress()==baseline&&b.water()==0,"disk reload no offline catchup or second water debit");phase=3;elapsed=0;}else if(phase==3&&elapsed>=30){check(b.progress()>baseline&&b.progress()-baseline<=30,"real ticking resumes");saveFixtures(s);finish(s,platform,"SERVER SUCCESS",null);}if(elapsed>1400)throw new IllegalStateException("unload timeout");}catch(Throwable f){finish(s,platform,"",f);}}});}
}
