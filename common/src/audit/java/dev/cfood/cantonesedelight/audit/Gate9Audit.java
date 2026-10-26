package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.SteamerBlock;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.recipe.SteamingRecipe;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.*;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Gate 9 only, plus minimal unchanged roasting-output checks. Never included in release builds. */
public final class Gate9Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16),REMOTE=new BlockPos(16000,200,16000);
    static final AABB BOX=new AABB(POS).inflate(8);
    static final String[] RESULTS={"steamed_egg_custard","stuffed_bell_pepper","steamed_sea_bass","steamed_garlic_vermicelli_shrimp"};
    static final int[] TIMES={600,700,800,900};
    static final String[][] INPUTS={{"minecraft:egg","water","salt"},{"bell_pepper","minced_pork","soy_sauce","oyster_sauce"},{"sea_bass","ginger","scallion","soy_sauce"},{"shrimp","vermicelli","garlic","scallion","soy_sauce","oyster_sauce"}};
    static void check(boolean ok,String m){Gate1Audit.require(ok,"Gate 9: "+m);}
    static void log(String m){CantoneseDelight.LOGGER.info("GATE9 {}",m);}
    static ItemStack waterBottle(){return PotionContents.createItemStack(Items.POTION,Potions.WATER);}
    static ItemStack ingredient(String name){return name.equals("water")?waterBottle():stack(name,1);}
    static void clean(ServerLevel l){l.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static void tickets(ServerLevel l,boolean value){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)l.setChunkForced(x,z,value);}
    static List<SteamerBlockEntity> fresh(ServerLevel l,BlockPos pos,int count,boolean heat){
        l.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());for(int i=1;i<=3;i++)l.setBlockAndUpdate(pos.above(i),Blocks.AIR.defaultBlockState());
        l.setBlockAndUpdate(pos.below(),heat?Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,true):Blocks.STONE.defaultBlockState());
        for(int i=0;i<count;i++)l.setBlockAndUpdate(pos.above(i),ModBlocks.STEAMER.get().defaultBlockState());return SteamerBlockEntity.tower(l,pos);
    }
    static void ticks(SteamerBlockEntity root,int n){for(int i=0;i<n;i++)SteamerBlockEntity.tick(root.getLevel(),root.getBlockPos(),root.getBlockState(),root);}
    static CompoundTag tag(SteamerBlockEntity b){return b.saveCustomOnly(b.getLevel().registryAccess());}
    static void load(SteamerBlockEntity b,CompoundTag tag){b.loadCustomOnly(tag,b.getLevel().registryAccess());b.setChanged();}
    static void charge(SteamerBlockEntity b,int amount){var t=tag(b);t.putInt("Water",amount);load(b,t);}
    static void put(SteamerBlockEntity b,int recipe){for(int i=0;i<6;i++)b.setItem(i,i<INPUTS[recipe].length?ingredient(INPUTS[recipe][i]):ItemStack.EMPTY);}
    static RecipeInput input(SteamerBlockEntity b){return new RecipeInput(){public int size(){return 6;}public ItemStack getItem(int i){return b.getItem(i);}};}
    static void finish(MinecraftServer s,String platform,String status,Throwable failure){
        pending=false;Gate1Audit.passed=failure==null;tickets(s.overworld(),false);s.overworld().setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);
        if(failure==null)log(status+" platform="+platform);else CantoneseDelight.LOGGER.error("GATE9 FAILED platform="+platform,failure);s.halt(false);
    }
    public static void run(MinecraftServer s,String platform){
        pending=true;var l=s.overworld();tickets(l,true);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed;boolean started;public void tick(MinecraftServer current){if(current!=s||started||++elapsed<25)return;started=true;try{
            if(Boolean.getBoolean("cantonesedelight.gate9Reload")){reload(s);finish(s,platform,"NEW JVM RESTART SUCCESS",null);return;}
            if(Boolean.getBoolean("cantonesedelight.gate9ClientServer")){clientServer(s,platform);return;}
            registry(s);placement(s);water(s);recipes(s);parallel(s);menus(s);breaking(s);reloadAndHeat(s);Gate81Audit.roasting(s);unload(s,platform);
        }catch(Throwable f){finish(s,platform,"",f);}}});
    }
    static void registry(MinecraftServer s){
        check(ModItems.ids().size()==58&&s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==39,"58 item IDs /39 recipes");
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==17&&BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==5,"17 blocks /5 BEs");
        check(BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3&&BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==4,"3 menus /4 recipe types");
        for(String id:RESULTS)check(!stack(id,1).has(DataComponents.FOOD),"Owner TBD food properties not invented: "+id);
        check(s.getRecipeManager().getRecipes().stream().noneMatch(h->h.value().getResultItem(s.registryAccess()).is(ModItems.STEAMER.get())),"Owner TBD steamer survival crafting not invented");
    }
    static void placement(MinecraftServer s){
        var l=s.overworld();fresh(l,POS,1,false);l.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());clean(l);var p=actor(l);p.setItemInHand(InteractionHand.MAIN_HAND,stack("steamer",4));
        for(int i=0;i<3;i++){var hit=new BlockHitResult(Vec3.atCenterOf(POS.below().above(i)),Direction.UP,POS.below().above(i),false);var r=p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit));check(r.consumesAction()&&p.getMainHandItem().getCount()==3-i&&SteamerBlockEntity.tower(l,POS).size()==i+1,"actual item forms tower layer="+(i+1));}
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(POS.above(2)),Direction.UP,POS.above(2),false)));check(p.getMainHandItem().getCount()==1&&l.getBlockState(POS.above(3)).isAir(),"fourth layer rejected without item loss");
        for(int i=0;i<3;i++)check(SteamerBlockEntity.base(l,POS.above(i)).equals(POS),"any layer resolves same root");log("PLACEMENT SUCCESS");
        // Use real BlockItem placement on the underside of an existing suspended tower.
        var existing=fresh(l,POS.above(),1,false).getFirst();charge(existing,2400);l.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());p.setItemInHand(InteractionHand.MAIN_HAND,stack("steamer",2));
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(POS.above()),Direction.DOWN,POS.above(),false)));
        check(p.getMainHandItem().getCount()==2&&l.getBlockState(POS).isAir()&&existing.water()==2400,"Owner top-only: inserting below existing tower fails without consuming block or water");
        l.setBlockAndUpdate(POS.below(),ModBlocks.STEAMER.get().defaultBlockState());var lower=(SteamerBlockEntity)l.getBlockEntity(POS.below());charge(lower,3600);
        p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(POS.below()),Direction.UP,POS.below(),false)));
        check(p.getMainHandItem().getCount()==2&&l.getBlockState(POS).isAir()&&existing.water()==2400&&lower.water()==3600,"Owner top-only: joining two towers refused even when combined water would fit");
        l.destroyBlock(POS.above(),false);l.destroyBlock(POS.below(),false);
    }
    static void water(MinecraftServer s){
        var l=s.overworld();var b=fresh(l,POS,1,false).getFirst();
        for(int i=1;i<=6;i++){b.setItem(7,waterBottle());ticks(b,1);check(b.water()==1200*i&&b.getItem(7).is(Items.GLASS_BOTTLE),"each water bottle fully adds1200 and returns glass");b.removeItem(7,1);}
        b.setItem(7,new ItemStack(Items.WATER_BUCKET));ticks(b,1);check(b.water()==7200&&b.getItem(7).is(Items.WATER_BUCKET),"full reserve leaves bucket untouched");charge(b,4000);ticks(b,1);check(b.water()==4000&&b.getItem(7).is(Items.WATER_BUCKET),"insufficient3600 space: no partial fill or loss");charge(b,3600);ticks(b,1);check(b.water()==7200&&b.getItem(7).is(Items.BUCKET),"exact bucket capacity boundary returns bucket");b.removeItem(7,1);
        charge(b,6001);b.setItem(7,waterBottle());ticks(b,1);check(b.water()==6001&&b.getItem(7).is(Items.POTION),"1199 room refuses1200 water bottle");charge(b,6000);ticks(b,1);check(b.water()==7200&&b.getItem(7).is(Items.GLASS_BOTTLE),"exact bottle boundary accepts");b.removeItem(7,1);
        for(var invalid:List.of(new ItemStack(Items.LAVA_BUCKET),new ItemStack(Items.MILK_BUCKET),PotionContents.createItemStack(Items.POTION,Potions.POISON),new ItemStack(Items.DIRT))){b.setItem(7,invalid);ticks(b,1);check(b.getItem(7).isEmpty()&&b.water()==7200,"invalid water source never enters/consumes");}
        log("WATER BOUNDARIES SUCCESS");
    }
    static void recipes(MinecraftServer s){
        var l=s.overworld();
        for(int r=0;r<4;r++){
            var b=fresh(l,POS,1,true).getFirst();put(b,r);var original=s.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).stream().filter(h->h.value().matches(input(b),l)).toList();check(original.size()==1&&original.getFirst().value().cookingTime()==TIMES[r],"unique full recipe and frozen time: "+RESULTS[r]);
            var recipe=original.getFirst().value();var ops=RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,s.registryAccess());check(SteamingRecipe.CODEC.codec().parse(ops,SteamingRecipe.CODEC.codec().encodeStart(ops,recipe).getOrThrow()).getOrThrow().cookingTime()==TIMES[r],"recipe codec round trip including strict water predicate");
            var permutations=new ArrayList<ItemStack>();for(String id:INPUTS[r])permutations.add(ingredient(id));for(int seed=0;seed<30;seed++){Collections.shuffle(permutations,new Random(seed));for(int i=0;i<6;i++)b.setItem(i,i<permutations.size()?permutations.get(i).copy():ItemStack.EMPTY);check(recipe.matches(input(b),l),"unordered recipe permutation seed="+seed+" recipe="+r);}
            charge(b,7200);ticks(b,TIMES[r]-1);check(b.progress()==TIMES[r]-1&&b.locked()&&b.getItem(6).isEmpty(),"no early output at boundary "+(TIMES[r]-1));ticks(b,1);
            check(b.getItem(6).is(item(RESULTS[r]))&&b.getItem(6).getCount()==1&&!b.locked()&&b.water()==7200-TIMES[r],"exact completion boundary "+TIMES[r]);
            int containers=0;for(int i=0;i<6;i++)if(b.getItem(i).is(Items.GLASS_BOTTLE))containers+=b.getItem(i).getCount();check(containers==new int[]{1,2,1,2}[r],"every bottle remainder retained in original input slots");
            int before=b.water();ticks(b,10);check(b.water()==before,"completed layer stops water immediately");
        }
        var b=fresh(l,POS,1,true).getFirst();charge(b,1200);put(b,0);b.setItem(1,PotionContents.createItemStack(Items.POTION,Potions.POISON));ticks(b,10);check(!b.locked()&&b.progress()==0&&b.water()==1200,"poison cannot impersonate egg-custard recipe water");
        put(b,0);b.setItem(1,ItemStack.EMPTY);ticks(b,10);check(!b.locked()&&b.water()==1200,"steam reserve cannot replace water-bottle recipe ingredient");
        b.setItem(0,new ItemStack(Items.DIRT));b.setItem(1,new ItemStack(Items.DIAMOND));ticks(b,10);check(b.getItem(0).is(Items.DIRT)&&b.getItem(1).is(Items.DIAMOND)&&!b.locked()&&b.progress()==0&&b.water()==1200,"arbitrary invalid/incomplete ingredients retained, no locks/progress/water cost");
        log("RECIPE BOUNDARIES REMAINDERS EXPLORATION SUCCESS");
    }
    static void parallel(MinecraftServer s){
        var l=s.overworld();for(int n=1;n<=3;n++){var layers=fresh(l,POS,n,true);var root=layers.getFirst();charge(root,7200);for(var b:layers)put(b,3);ticks(root,31);check(root.water()==7200-31*n,"exact proportional water cost activeLayers="+n);for(var b:layers)check(b.progress()==31,"each layer same speed");}
        var layers=fresh(l,POS,3,true);var root=layers.getFirst();charge(root,7200);put(root,0);ticks(root,50);put(layers.get(1),2);ticks(root,30);put(layers.get(2),3);ticks(root,20);
        check(root.progress()==100&&layers.get(1).progress()==50&&layers.get(2).progress()==20,"mixed staggered starts remain independent");int water=root.water();l.setBlockAndUpdate(POS.below(),Blocks.AIR.defaultBlockState());ticks(root,30);check(root.progress()==100&&root.water()==water&&root.locked(),"removing external heat block pauses rather than destroying batch");
        l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,false));ticks(root,20);check(root.progress()==100,"unlit heat does not advance");l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT,true));ticks(root,1);check(root.progress()==101,"heat restoration resumes original progress");
        charge(root,2);int sum=layers.stream().mapToInt(SteamerBlockEntity::progress).sum();ticks(root,1);check(root.water()==0&&layers.stream().mapToInt(SteamerBlockEntity::progress).sum()==sum+2,"last two water units advance exactly two lanes, never negative");sum=layers.stream().mapToInt(SteamerBlockEntity::progress).sum();ticks(root,10);check(layers.stream().allMatch(SteamerBlockEntity::locked)&&layers.stream().mapToInt(SteamerBlockEntity::progress).sum()==sum,"dry pause keeps all inputs locked and progress fixed");root.setItem(7,waterBottle());ticks(root,1);check(root.water()==1197,"refill resumes three active layers");
        layers=fresh(l,POS,3,true);root=layers.getFirst();charge(root,7200);for(var b:layers)put(b,0);ticks(root,599);check(layers.stream().allMatch(b->b.progress()==599&&b.getItem(6).isEmpty()),"three layers at599");ticks(root,1);check(layers.stream().allMatch(b->b.getItem(6).is(item(RESULTS[0]))&&!b.locked())&&root.water()==5400,"same-tick triple completion settles exactly once");
        layers=fresh(l,POS,2,true);root=layers.getFirst();put(root,0);put(layers.get(1),3);charge(root,7200);ticks(root,600);int saved=root.water();ticks(root,10);check(root.water()==saved-10&&layers.get(1).progress()==610,"finished/blocked lane no longer consumes water, other continues");
        var thirdPos=POS.above(2);l.setBlockAndUpdate(thirdPos,ModBlocks.STEAMER.get().defaultBlockState());check(layers.get(1).progress()==610,"adding layer preserves existing progress");l.destroyBlock(thirdPos,true);check(layers.get(1).progress()==610,"removing upper layer preserves existing progress");
        log("PARALLEL PAUSE LOCK TIMING SUCCESS");
    }
    static void menus(MinecraftServer s){
        var l=s.overworld();for(int n=1;n<=3;n++){
            var layers=fresh(l,POS,n,true);var root=layers.getFirst();var p=actor(l);var m=new SteamerMenu(1,p.getInventory(),root,layers);check(m.slots.size()==7*n+1+36&&m.layerCount()==n,"dynamic menu exact slot count layers="+n);
            for(int i=0;i<n*7;i++)check(m.getSlot(i).getMaxStackSize()==1,"single-item ingredient/output slots");p.getInventory().setItem(9,new ItemStack(Items.DIRT,8));
            m.clicked(n*7+1,0,ClickType.QUICK_MOVE,p);check(root.getItem(0).is(Items.DIRT)&&root.getItem(0).getCount()==1&&p.getInventory().getItem(9).getCount()==7,"native shift moves one arbitrary wrong item, not recipe filtered");
            m.setCarried(new ItemStack(Items.DIAMOND,4));m.clicked(1,0,ClickType.PICKUP,p);check(root.getItem(1).is(Items.DIAMOND)&&root.getItem(1).getCount()==1&&m.getCarried().getCount()==3,"arbitrary direct input capped1");m.setCarried(ItemStack.EMPTY);
            p.getInventory().setItem(10,new ItemStack(Items.WATER_BUCKET));m.clicked(n*7+2,0,ClickType.QUICK_MOVE,p);ticks(root,1);check(root.water()==3600&&root.getItem(7).is(Items.BUCKET),"water shift prioritizes one shared container slot");
            root.removeItem(0,1);root.removeItem(1,1);put(root,0);var stale=root.getItem(0);ticks(root,1);stale.setCount(0);check(root.getItem(0).getCount()==1,"pre-lock borrowed stack cannot mutate locked batch");
            var before=root.getItem(0).copy();var exposed=root.getItem(0);exposed.setCount(0);root.setItem(0,new ItemStack(Items.STONE));check(root.getItem(0).getCount()==1&&ItemStack.matches(before,root.getItem(0)),"locked getter copies and direct set rejects");check(root.removeItem(0,1).isEmpty()&&root.removeItemNoUpdate(0).isEmpty(),"direct container extraction locked");
            m.clicked(0,0,ClickType.QUICK_MOVE,p);m.clicked(0,0,ClickType.THROW,p);p.getInventory().setItem(0,new ItemStack(Items.DIAMOND));m.clicked(0,0,ClickType.SWAP,p);check(ItemStack.matches(before,root.getItem(0)),"shift, throw and number-key cannot alter working inputs");
            m.setCarried(new ItemStack(Items.DIAMOND));m.clicked(-999,0,ClickType.QUICK_CRAFT,p);m.clicked(0,1,ClickType.QUICK_CRAFT,p);m.clicked(-999,2,ClickType.QUICK_CRAFT,p);check(ItemStack.matches(before,root.getItem(0)),"native drag cannot alter working inputs");m.setCarried(ItemStack.EMPTY);
            charge(root,0);ticks(root,1);m.clicked(0,0,ClickType.PICKUP,p);check(ItemStack.matches(before,root.getItem(0))&&root.locked(),"paused inputs remain locked");
            charge(root,7200);ticks(root,599);check(root.getItem(6).is(item(RESULTS[0])),"menu test actual output");fill(p);var output=root.getItem(6).copy();m.clicked(6,0,ClickType.QUICK_MOVE,p);check(ItemStack.matches(output,root.getItem(6)),"full inventory leaves product in output, no drop");
            m.setCarried(new ItemStack(Items.DIAMOND));m.clicked(6,0,ClickType.PICKUP,p);check(ItemStack.matches(output,root.getItem(6)),"manual output insertion forbidden");
            if(n<3){l.setBlockAndUpdate(POS.above(n),ModBlocks.STEAMER.get().defaultBlockState());check(!m.topologyValid()&&!m.stillValid(p),"old topology invalid after adding layer");}
        }log("NATIVE MENUS INPUT LOCK QUICK MOVE SUCCESS");
    }
    static void breaking(MinecraftServer s){
        var l=s.overworld();for(int remove=2;remove>=0;remove--){
            var layers=fresh(l,POS,3,true);charge(layers.getFirst(),7200);for(int i=0;i<3;i++){put(layers.get(i),i);layers.get(i).setItem(7,i==0?new ItemStack(Items.WATER_BUCKET):ItemStack.EMPTY);}ticks(layers.getFirst(),37);clean(l);
            var expected=new HashMap<Item,Integer>();for(int layer=remove;layer<3;layer++)for(int slot=0;slot<8;slot++){var st=layers.get(layer).getItem(slot);if(!st.isEmpty())expected.merge(st.getItem(),st.getCount(),Integer::sum);}expected.merge(ModItems.STEAMER.get(),3-remove,Integer::sum);
            l.destroyBlock(POS.above(remove),true);var actual=new HashMap<Item,Integer>();for(var e:l.getEntitiesOfClass(ItemEntity.class,BOX))actual.merge(e.getItem().getItem(),e.getItem().getCount(),Integer::sum);check(actual.equals(expected),"break/cascade conserves each removed inventory and block exactly once removeLayer="+remove);
            for(int i=0;i<remove;i++)check(l.getBlockEntity(POS.above(i))==layers.get(i)&&layers.get(i).progress()==37,"unaffected lower layer retains identity and progress");for(int i=remove;i<3;i++)check(l.getBlockState(POS.above(i)).isAir(),"no floating upper layer");
            check(drops(l,BOX,Items.GLASS_BOTTLE)==0,"poured reserve never refunded as water bottles");
        }clean(l);log("STRUCTURE BREAK CONSERVATION SUCCESS");
    }
    static void saveFixtures(MinecraftServer s){
        var layers=fresh(s.overworld(),POS,3,true);charge(layers.getFirst(),7200);for(int i=0;i<3;i++)put(layers.get(i),i);ticks(layers.getFirst(),1);
        layers.getFirst().setItem(7,new ItemStack(Items.WATER_BUCKET));
        for(int i=0;i<3;i++){var t=tag(layers.get(i));t.putInt("Progress",new int[]{123,234,345}[i]);load(layers.get(i),t);}s.overworld().setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());
    }
    static void reload(MinecraftServer s){
        var l=s.overworld();var layers=SteamerBlockEntity.tower(l,POS);check(layers.size()==3&&layers.getFirst().water()==7197,"new JVM restores tower and exact shared water");
        check(layers.getFirst().getItem(7).is(Items.WATER_BUCKET),"new JVM preserves unconsumed water container when full fill cannot fit");
        for(int i=0;i<3;i++)check(layers.get(i).locked()&&layers.get(i).progress()==new int[]{123,234,345}[i]&&layers.get(i).duration()==TIMES[i]&&layers.get(i).recipeId()!=null,"new JVM restores exact independent progress, duration, recipe and lock");
        ticks(layers.getFirst(),30);check(layers.getFirst().progress()==123,"restart without heat stays paused");l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());ticks(layers.getFirst(),600);
        for(int i=0;i<3;i++){check(layers.get(i).getItem(6).is(item(RESULTS[i]))&&!layers.get(i).locked(),"restarted locked batch resumes and returns correct result/remainders");int bottles=0;for(int j=0;j<6;j++)if(layers.get(i).getItem(j).is(Items.GLASS_BOTTLE))bottles++;check(bottles==new int[]{1,2,1}[i],"new JVM preserved remainder snapshots per layer");}
    }
    static void reloadAndHeat(MinecraftServer s){
        var l=s.overworld();var b=fresh(l,POS,1,true).getFirst();put(b,0);charge(b,7200);
        var capturedInput=input(b);var original=List.copyOf(s.getRecipeManager().getRecipes());var duplicate=new ArrayList<RecipeHolder<?>>(original);var recipe=s.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).stream().filter(h->h.value().matches(capturedInput,l)).findFirst().orElseThrow();duplicate.add(new RecipeHolder<>(ResourceLocation.parse("cantonesedelight:audit_ambiguous_steaming"),recipe.value()));
        try{s.getRecipeManager().replaceRecipes(duplicate);ticks(b,5);check(!b.locked()&&b.water()==7200,"ambiguous matching does nothing and consumes no water");}finally{s.getRecipeManager().replaceRecipes(original);}
        ticks(b,17);try{s.getRecipeManager().replaceRecipes(original.stream().filter(h->h.value().getType()!=ModRecipes.STEAMING.get()).toList());ticks(b,583);check(b.getItem(6).is(item(RESULTS[0])),"locked batch snapshots survive recipe-manager reload/removal");}finally{s.getRecipeManager().replaceRecipes(original);}
        for(var source:List.of(Blocks.CAMPFIRE.defaultBlockState(),Blocks.SOUL_CAMPFIRE.defaultBlockState(),BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:stove")).defaultBlockState())){
            b=fresh(l,POS,1,false).getFirst();put(b,0);charge(b,1200);l.setBlockAndUpdate(POS.below(),source.setValue(BlockStateProperties.LIT,true));ticks(b,1);check(b.progress()==1,"direct lit heat works: "+source.getBlock());l.setBlockAndUpdate(POS.below(),source.setValue(BlockStateProperties.LIT,false));ticks(b,3);check(b.progress()==1,"unlit source pauses: "+source.getBlock());
        }
        b=fresh(l,POS,1,true).getFirst();put(b,0);charge(b,1200);ticks(b,600);l.setBlockAndUpdate(POS.below(),Blocks.HOPPER.defaultBlockState());l.setBlockAndUpdate(POS.above(),Blocks.HOPPER.defaultBlockState());
        var bottom=(net.minecraft.world.level.block.entity.HopperBlockEntity)l.getBlockEntity(POS.below());var top=(net.minecraft.world.level.block.entity.HopperBlockEntity)l.getBlockEntity(POS.above());top.setItem(0,new ItemStack(Items.DIRT,3));
        for(int i=0;i<80;i++){net.minecraft.world.level.block.entity.HopperBlockEntity.pushItemsTick(l,POS.below(),l.getBlockState(POS.below()),bottom);net.minecraft.world.level.block.entity.HopperBlockEntity.pushItemsTick(l,POS.above(),l.getBlockState(POS.above()),top);}
        check(bottom.isEmpty()&&top.getItem(0).getCount()==3&&b.getItem(6).is(item(RESULTS[0])),"actual hoppers neither insert nor extract steamer inventories");
        l.setBlockAndUpdate(POS.above(),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());log("UNIQUE RECIPE SNAPSHOT HEAT SOURCES HOPPER SUCCESS");
    }
    static void unload(MinecraftServer s,String platform){
        var l=s.overworld();l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);var initial=fresh(l,REMOTE,2,true).getFirst();charge(initial,7200);for(var b:SteamerBlockEntity.tower(l,REMOTE))put(b,3);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,p,w;SteamerBlockEntity observed=initial;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;
            if(phase==0&&elapsed>=30&&observed.progress()>0){l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;elapsed=0;}
            else if(phase==1&&l.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){p=observed.progress();w=observed.water();phase=2;elapsed=0;}
            else if(phase==2&&elapsed>=40){check(observed.progress()==p&&observed.water()==w,"actually unloaded chunk pauses progress and water");l.setDayTime(l.getDayTime()+2400000);l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);l.getChunk(REMOTE);observed=(SteamerBlockEntity)l.getBlockEntity(REMOTE);check(observed.progress()==p&&observed.water()==w,"disk chunk reload no offline or world-time catchup");phase=3;elapsed=0;}
            else if(phase==3&&elapsed>=30){check(observed.progress()>p&&observed.progress()-p<=30,"real ticking resumes after reload");saveFixtures(s);finish(s,platform,"SERVER AUDIT SUCCESS",null);}
            if(elapsed>1400)throw new IllegalStateException("unload timeout phase="+phase);
        }catch(Throwable f){finish(s,platform,"",f);}}});
    }
    static void clientServer(MinecraftServer s,String platform){Gate9ClientFixture.start(s,platform);}
}
