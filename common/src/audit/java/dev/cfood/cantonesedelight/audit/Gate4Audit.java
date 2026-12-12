package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock;
import dev.cfood.cantonesedelight.block.FermentationCrockBlock.Stage;
import dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.recipe.FermentingRecipe;
import dev.cfood.cantonesedelight.world.Seawater;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;
import static dev.cfood.cantonesedelight.audit.Gate2Audit.check;

/** Only in audit builds. Calls real vanilla/FD logic and real server ticking, then a second JVM reload. */
public final class Gate4Audit {
    public static boolean pending;
    private static final BlockPos POS=new BlockPos(16,300,16), REMOTE=new BlockPos(16000,200,16000);
    private static final AABB BOX=new AABB(POS).inflate(5);
    static void log(String msg){CantoneseDelight.LOGGER.info("GATE4 {}",msg);}
    static void clear(ServerLevel level){level.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static void click(FermentationCrockBlockEntity crock,Player player,ItemStack held){
        // Simulate switching slots, preserving a returned bucket/bottle or unconsumed held stack.
        var previous=player.getMainHandItem();player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        if(!previous.isEmpty()) {
            boolean stored=false;
            for(int slot=0;slot<36;slot++)if(slot!=player.getInventory().selected&&player.getInventory().getItem(slot).isEmpty()){
                player.getInventory().setItem(slot,previous);stored=true;break;
            }
            if(!stored)player.drop(previous,false);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND,held);crock.interact(player,InteractionHand.MAIN_HAND);
    }
    static FermentationCrockBlockEntity crock(ServerLevel level,BlockPos pos){
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos,ModBlocks.CROCK.get().defaultBlockState());
        return (FermentationCrockBlockEntity)level.getBlockEntity(pos);
    }
    static void ticks(FermentationCrockBlockEntity c,int count){for(int i=0;i<count;i++)FermentationCrockBlockEntity.tick(c.getLevel(),c.getBlockPos(),c.getBlockState(),c);}
    static void soy(FermentationCrockBlockEntity c,Player p){click(c,p,stack("soy_sauce_mash",1));click(c,p,new ItemStack(Items.WATER_BUCKET));click(c,p,ItemStack.EMPTY);}
    static FermentationCrockBlockEntity roundtrip(ServerLevel level,FermentationCrockBlockEntity c){
        var tag=c.saveWithFullMetadata(level.registryAccess());
        var loaded=(FermentationCrockBlockEntity)BlockEntity.loadStatic(c.getBlockPos(),c.getBlockState(),tag,level.registryAccess());
        level.removeBlockEntity(c.getBlockPos());level.setBlockEntity(loaded);return loaded;
    }
    public static void run(MinecraftServer server,String platform)throws Exception {
        var level=server.overworld();for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.getChunk(x,z);
        if(Boolean.getBoolean("cantonesedelight.beanCurdAudit")){beanCurd(server);Gate1Audit.passed=true;log("BEAN CURD FOCUSED AUDIT SUCCESS platform="+platform);return;}
        if(Boolean.getBoolean("cantonesedelight.gate4Reload")){reload(server,platform);Gate1Audit.passed=true;return;}
        for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,true);
        // Previous passes can save a furnace in the crop plot. Allow asynchronous skylight
        // propagation after clearing its roof before asserting vanilla crop placement.
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS.above(),Blocks.AIR.defaultBlockState());
        pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server() {
            int warmup;boolean started;
            public void tick(MinecraftServer current){
                if(started||current!=server||++warmup<20)return;started=true;
                try{
                    Gate3Audit.run(server,platform);water(server);furnace(server);potSalt(server);ferment(server);actualTicking(server,platform);
                }catch(Throwable failure){unforcePlots(level);pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE4 WARMUP AUDIT FAIL platform="+platform,failure);server.halt(false);}
            }
        });
    }
    static void water(MinecraftServer server){
        var level=server.overworld();var player=actor(level);player.setXRot(90);player.setYRot(0);player.setPos(16.5,301,16.5);
        for(String biome:List.of("ocean","deep_ocean","frozen_ocean","river","swamp","plains")){
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),"fillbiome 16 296 16 19 307 19 minecraft:"+biome);
            level.setBlockAndUpdate(POS,Blocks.WATER.defaultBlockState());
            boolean ocean=biome.contains("ocean");check(Seawater.canCollect(level,POS)==ocean,"source biome predicate "+biome);
            for(int count:List.of(1,2)){
                player.getInventory().clearContent();player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.GLASS_BOTTLE,count));
                var outcome=Items.GLASS_BOTTLE.use(level,player,InteractionHand.MAIN_HAND);var result=outcome.getObject();
                int produced=(result.is(ocean?ModItems.SEAWATER_BOTTLE.get():Items.POTION)?result.getCount():0)
                    +inventoryCount(player,ocean?ModItems.SEAWATER_BOTTLE.get():Items.POTION);
                check(produced==1,"real bottle use yields one "+(ocean?"seawater":"vanilla water")+" in "+biome+" stack="+count);
                check((result.is(Items.GLASS_BOTTLE)?result.getCount():0)==count-1,"glass input consumed once");
            }
        }
        level.setBlockAndUpdate(POS,Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,3));
        check(!Seawater.canCollect(level,POS),"flowing water rejected");
        check(!Seawater.canCollect(level,new BlockPos(3000000,64,3000000)),"unloaded source rejected without chunk load");
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());log("SEAWATER SUCCESS");
    }
    static AbstractFurnaceBlockEntity freshFurnace(ServerLevel level){
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());clear(level);level.setBlockAndUpdate(POS,Blocks.FURNACE.defaultBlockState());
        return (AbstractFurnaceBlockEntity)level.getBlockEntity(POS);
    }
    static void furnaceTicks(ServerLevel level,AbstractFurnaceBlockEntity f,int count){for(int i=0;i<count;i++)AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),f);}
    static int bottles(ServerLevel level){return drops(level,BOX,Items.GLASS_BOTTLE);}
    static void furnace(MinecraftServer server){
        var level=server.overworld();
        for(int count:List.of(1,16)){
            var f=freshFurnace(level);f.setItem(0,stack("seawater_bottle",count));f.setItem(1,new ItemStack(Items.COAL,3));furnaceTicks(level,f,200*count+2);
            check(f.getItem(0).isEmpty()&&f.getItem(2).is(ModItems.SALT.get())&&f.getItem(2).getCount()==count&&bottles(level)==count,"furnace real consumption, salt and bottle conserved: stack="+count);
        }
        var f=freshFurnace(level);f.setItem(0,stack("seawater_bottle",2));f.setItem(1,new ItemStack(Items.COAL));f.setItem(2,stack("salt",64));furnaceTicks(level,f,250);
        check(f.getItem(0).getCount()==2&&bottles(level)==0,"full output consumes no input and returns no premature bottle");
        f.setItem(2,ItemStack.EMPTY);furnaceTicks(level,f,200);check(f.getItem(0).getCount()==1&&bottles(level)==1,"freeing output settles exactly one bottle");
        f=freshFurnace(level);f.setItem(0,stack("seawater_bottle",2));furnaceTicks(level,f,250);check(bottles(level)==0&&f.getItem(0).getCount()==2,"no fuel preserves bottles");
        f.setItem(1,new ItemStack(Items.STICK));furnaceTicks(level,f,150);check(bottles(level)==0&&f.getItem(0).getCount()==2,"exhausted short fuel never returns unconsumed bottle");
        f.setItem(1,new ItemStack(Items.COAL));furnaceTicks(level,f,100);
        var saved=f.saveWithFullMetadata(level.registryAccess());
        var loaded=(AbstractFurnaceBlockEntity)BlockEntity.loadStatic(POS,level.getBlockState(POS),saved,level.registryAccess());
        level.removeBlockEntity(POS);level.setBlockEntity(loaded);furnaceTicks(level,loaded,310);
        check(loaded.getItem(0).isEmpty()&&loaded.getItem(2).getCount()==2&&bottles(level)==2,"mid-cook NBT reload resumes with exactly two salt/two glass");
        f=freshFurnace(level);f.setItem(0,stack("seawater_bottle",3));f.setItem(1,new ItemStack(Items.COAL));furnaceTicks(level,f,220);
        level.destroyBlock(POS,true);check(bottles(level)==1&&drops(level,BOX,ModItems.SEAWATER_BOTTLE.get())==2&&drops(level,BOX,ModItems.SALT.get())==1,"breaking furnace drops unconsumed inputs and exactly settled glass");
        f=freshFurnace(level);f.setItem(0,new ItemStack(Items.IRON_ORE,2));f.setItem(1,new ItemStack(Items.COAL));furnaceTicks(level,f,402);
        check(f.getItem(2).is(Items.IRON_INGOT)&&f.getItem(2).getCount()==2&&bottles(level)==0,"ordinary iron smelting unchanged");
        hopper(level);
        // Save a real mid-cook furnace for the next server JVM.
        f=freshFurnace(level);f.setItem(0,stack("seawater_bottle",2));f.setItem(1,new ItemStack(Items.COAL));furnaceTicks(level,f,100);f.setChanged();
        log("FURNACE SUCCESS; mid-cook disk fixture saved");
    }
    static void hopper(ServerLevel level){
        var f=freshFurnace(level);var top=POS.above();var bottom=POS.below();
        level.setBlockAndUpdate(top,Blocks.HOPPER.defaultBlockState());level.setBlockAndUpdate(bottom,Blocks.HOPPER.defaultBlockState());
        var input=(HopperBlockEntity)level.getBlockEntity(top);var output=(HopperBlockEntity)level.getBlockEntity(bottom);
        input.setItem(0,stack("seawater_bottle",3));f.setItem(1,new ItemStack(Items.COAL));
        for(int i=0;i<620;i++){
            level.getServer().getWorldData().overworldData().setGameTime(level.getGameTime()+1);
            HopperBlockEntity.pushItemsTick(level,top,level.getBlockState(top),input);
            AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),f);
            HopperBlockEntity.pushItemsTick(level,bottom,level.getBlockState(bottom),output);
        }
        int salt=0,glass=bottles(level),sea=0;
        for(var c:List.of(input,output,f))for(int slot=0;slot<c.getContainerSize();slot++){
            var s=c.getItem(slot);if(s.is(ModItems.SALT.get()))salt+=s.getCount();if(s.is(Items.GLASS_BOTTLE))glass+=s.getCount();if(s.is(ModItems.SEAWATER_BOTTLE.get()))sea+=s.getCount();
        }
        check(salt==3&&glass==3&&sea==0,"real hopper input/output: three principal results, three bottles across inventory/world");
        level.setBlockAndUpdate(top,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(bottom,Blocks.AIR.defaultBlockState());clear(level);
    }
    static void potSalt(MinecraftServer server)throws Exception{
        var level=server.overworld();var pos=POS.offset(0,0,5);var box=new AABB(pos).inflate(3);level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
        var pot=new Pot(level,pos);pot.set(0,stack("seawater_bottle",3));pot.ticks(302);
        check(pot.get(0).isEmpty()&&pot.total(ModItems.SALT.get())==6&&drops(level,box,Items.GLASS_BOTTLE)==3,"real FD pot: three seawater -> six salt + three native glass remainders in 300 ticks");
        pot=new Pot(level,pos);level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);pot.set(0,stack("seawater_bottle",2));pot.set(6,stack("salt",64));pot.set(8,stack("salt",64));pot.ticks(150);
        check(pot.get(0).getCount()==2&&drops(level,box,Items.GLASS_BOTTLE)==0,"full cooking pot has no consumption/bottle duplication");
        pot.set(6,stack("salt",62));pot.ticks(101);check(pot.get(0).getCount()==1&&drops(level,box,Items.GLASS_BOTTLE)==1,"two freed salt capacity settles one FD bottle");
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.below(),Blocks.AIR.defaultBlockState());level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);log("COOKING POT SALT SUCCESS");
    }
    static void ferment(MinecraftServer server){
        var level=server.overworld();var pos=POS.offset(5,0,0);var p=actor(level);var c=crock(level,pos);
        click(c,p,new ItemStack(Items.DIAMOND,2));check(p.getMainHandItem().getCount()==2&&c.ingredients().isEmpty(),"invalid input refused without consumption");
        click(c,p,stack("tofu",2));check(p.getMainHandItem().getCount()==1&&c.ingredients().size()==1,"one legal ingredient inserted from stack");
        click(c,p,stack("soy_sauce_mash",1));check(c.ingredients().size()==2&&p.getMainHandItem().isEmpty(),"Gate14.0.1: incorrect cooking-material combination remains editable");
        p.setShiftKeyDown(true);click(c,p,ItemStack.EMPTY);click(c,p,ItemStack.EMPTY);p.setShiftKeyDown(false);check(c.ingredients().isEmpty()&&inventoryCount(p,ModItems.TOFU.get())==2&&inventoryCount(p,ModItems.SOY_SAUCE_MASH.get())==1,"sneak empty hand withdraws each ingredient LIFO; unused tofu preserved");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN,"incomplete recipe does not seal");
        p.getInventory().clearContent();soy(c,p);check(c.stage()==Stage.SEALED&&c.remainingTicks()==120000&&c.waterCharge()==1&&inventoryCount(p,Items.BUCKET)==1,"soy mash + water seals five-day eight-serving batch; bucket returned");
        click(c,p,stack("salt",1));check(p.getMainHandItem().getCount()==1&&c.ingredients().size()==1,"sealed inputs locked");
        ticks(c,123);check(c.remainingTicks()==119877,"each explicit server ticker advances by exactly one");
        level.setDayTime(level.getDayTime()+2400000);check(c.remainingTicks()==119877,"day/time jump alone gives no fermentation progress");
        c=roundtrip(level,c);check(c.remainingTicks()==119877&&c.ingredients().size()==1&&c.waterCharge()==1&&c.pendingResult().getCount()==8,"NBT roundtrip keeps batch, progress, water and result snapshot");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN&&c.remainingTicks()==0&&c.waterCharge()==1&&c.ingredients().isEmpty()&&inventoryCount(p,ModItems.SOY_SAUCE_MASH.get())==1,"early opening returns mash, clears progress, keeps previously decanted water without duplicate bucket");
        click(c,p,new ItemStack(Items.GLASS_BOTTLE));check(c.waterCharge()==0&&inventoryCount(p,Items.POTION)==1,"retained water recoverable using supplied glass");
        c=crock(level,pos);p.getInventory().clearContent();click(c,p,stack("soy_sauce_mash",1));click(c,p,PotionContents.createItemStack(Items.POTION,Potions.WATER));
        check(c.waterCharge()==1&&inventoryCount(p,Items.GLASS_BOTTLE)==1,"water potion returns one original glass");click(c,p,ItemStack.EMPTY);ticks(c,119999);
        check(c.stage()==Stage.SEALED&&c.remainingTicks()==1,"soy sauce not ready one tick early");ticks(c,1);check(c.stage()==Stage.READY&&c.pendingResult().getCount()==8&&c.ingredients().isEmpty(),"120000 ticks creates eight unbottled soy sauce servings");
        ticks(c,5000);click(c,p,ItemStack.EMPTY);check(c.pendingResult().getCount()==8,"ready stable; no glass means no bottled result");
        for(int i=0;i<3;i++)click(c,p,new ItemStack(Items.GLASS_BOTTLE));check(c.pendingResult().getCount()==5&&inventoryCount(p,ModItems.SOY_SAUCE.get())==3,"three supplied bottles collect three servings and preserve five");
        c=roundtrip(level,c);check(c.stage()==Stage.READY&&c.pendingResult().getCount()==5,"partly collected ready batch survives NBT reload");
        fill(p);int prior=drops(level,new AABB(pos).inflate(8),ModItems.SOY_SAUCE.get());
        for(int i=0;i<5;i++)click(c,p,new ItemStack(Items.GLASS_BOTTLE));
        check(c.stage()==Stage.OPEN&&c.pendingResult().isEmpty()&&inventoryCount(p,ModItems.SOY_SAUCE.get())+drops(level,new AABB(pos).inflate(8),ModItems.SOY_SAUCE.get())-prior==5,"full inventory preserves five bottled servings in freed hand slot or drops; all eight glass paid once");
        beanCurd(server);
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());clear(level);log("FERMENTATION INTERACTIONS AND FULL-DURATION TICK SIMULATION SUCCESS");
    }
    static void beanCurd(MinecraftServer server){
        var level=server.overworld();var pos=POS.offset(5,0,0);var p=actor(level);var c=crock(level,pos);
        var recipe=server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("cantonesedelight:fermenting/fermented_bean_curd")).orElseThrow().value();
        check(recipe.getResultItem(server.registryAccess()).is(ModItems.FERMENTED_BEAN_CURD.get())&&recipe.getResultItem(server.registryAccess()).getCount()==4,"bean curd recipe loads exactly four servings");
        click(c,p,stack("tofu",1));click(c,p,stack("salt",1));click(c,p,ItemStack.EMPTY);check(c.remainingTicks()==72000&&c.waterCharge()==0&&c.pendingResult().getCount()==4,"bean curd seals four servings without water/heat for 72000 ticks");
        c=roundtrip(level,c);check(c.stage()==Stage.SEALED&&c.pendingResult().getCount()==4&&c.remainingTicks()==72000,"bean curd NBT roundtrip preserves four-serving batch and duration");
        ticks(c,71999);check(c.stage()==Stage.SEALED,"bean curd not ready one tick early");ticks(c,1);ticks(c,1000);
        check(c.stage()==Stage.READY&&c.pendingResult().getCount()==4,"bean curd becomes ready with exactly four servings");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN&&c.pendingResult().isEmpty()&&inventoryCount(p,ModItems.FERMENTED_BEAN_CURD.get())==4,"one empty-hand collection exhausts exactly four bean curd");
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN&&inventoryCount(p,ModItems.FERMENTED_BEAN_CURD.get())==4,"second click cannot duplicate bean curd");
        c=crock(level,pos);click(c,p,stack("tofu",1));click(c,p,stack("salt",1));click(c,p,ItemStack.EMPTY);ticks(c,15);click(c,p,ItemStack.EMPTY);
        check(c.ingredients().isEmpty()&&c.remainingTicks()==0&&inventoryCount(p,ModItems.TOFU.get())==1&&inventoryCount(p,ModItems.SALT.get())==1,"early bean curd opening returns both original inputs");
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
    }
    static int phase,ticks,baseline,unloadedRemaining;static FermentationCrockBlockEntity observed;static boolean unloaded;
    static void actualTicking(MinecraftServer server,String platform){
        var level=server.overworld();level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);
        observed=crock(level,REMOTE);soy(observed,actor(level));pending=true;phase=0;ticks=0;
        TickEvent.SERVER_POST.register(current->{if(!pending||current!=server)return;try{
            ticks++;
            // World generation can delay promotion to block-ticking status under CI load.
            if (phase == 0 && ticks < 400 && observed.remainingTicks() == 120000) return;
            if(phase==0&&ticks>=40){
                check(observed.remainingTicks()<120000,"actual normal server BE ticker progresses without heat");
                baseline=observed.remainingTicks();level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;ticks=0;
            } else if(phase==1){
                if(level.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){unloadedRemaining=observed.remainingTicks();phase=2;ticks=0;unloaded=true;}
                else if(ticks>1200)throw new IllegalStateException("Remote audit chunk failed to unload");
            } else if(phase==2&&ticks>=40){
                check(observed.remainingTicks()==unloadedRemaining,"actual unloaded chunk pauses for forty server ticks");
                level.setDayTime(level.getDayTime()+240000);level.getServer().getWorldData().overworldData().setGameTime(level.getGameTime()+240000);
                check(observed.remainingTicks()==unloadedRemaining,"sleep-equivalent/time world clock jump cannot advance unloaded batch");
                level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);level.getChunk(REMOTE);observed=(FermentationCrockBlockEntity)level.getBlockEntity(REMOTE);
                check(observed.remainingTicks()==unloadedRemaining,"real disk chunk reload has zero offline catch-up");phase=3;ticks=0;baseline=observed.remainingTicks();
            } else if(phase==3&&ticks>=40){
                check(observed.remainingTicks()<baseline&&baseline-observed.remainingTicks()<=40,"real reloaded chunk resumes only elapsed server ticks");
                level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);
                saveFixtures(server);unforcePlots(level);log("SERVER AUDIT SUCCESS platform="+platform+" realUnload="+unloaded);
                pending=false;Gate1Audit.passed=true;server.halt(false);
            }
        }catch(Throwable failure){unforcePlots(level);level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE4 ASYNC FAIL platform="+platform,failure);server.halt(false);}});
    }
    static void unforcePlots(ServerLevel level){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,false);}
    static BlockPos fixture(int index){return new BlockPos(80+index*3,300,80);}
    static void saveFixtures(MinecraftServer server){
        var level=server.overworld();var p=actor(level);
        var sealed=crock(level,fixture(0));soy(sealed,p);ticks(sealed,123);sealed.setChanged();
        var ready=crock(level,fixture(1));soy(ready,p);ticks(ready,120000);click(ready,p,new ItemStack(Items.GLASS_BOTTLE));ready.setChanged();
        var open=crock(level,fixture(2));click(open,p,stack("tofu",1));open.setChanged();
        // Keep the furnace disk fixture away from Gate 3's fixture plot.
        var fp=fixture(3);level.setBlockAndUpdate(fp,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(fp,Blocks.FURNACE.defaultBlockState());var copy=(AbstractFurnaceBlockEntity)level.getBlockEntity(fp);
        copy.setItem(0,stack("seawater_bottle",2));copy.setItem(1,new ItemStack(Items.COAL));
        for(int i=0;i<100;i++)AbstractFurnaceBlockEntity.serverTick(level,fp,level.getBlockState(fp),copy);copy.setChanged();
        var expected=new CompoundTag();expected.put("Furnace",copy.saveWithoutMetadata(level.registryAccess()));
        try{java.nio.file.Files.writeString(java.nio.file.Path.of("gate4-expected.snbt"),expected.toString());}catch(Exception e){throw new RuntimeException(e);}
    }
    static void reload(MinecraftServer server,String platform)throws Exception{
        var level=server.overworld();var c=(FermentationCrockBlockEntity)level.getBlockEntity(fixture(0));
        check(c!=null&&c.stage()==Stage.SEALED&&c.remainingTicks()==119877&&c.waterCharge()==1&&c.ingredients().size()==1&&c.pendingResult().getCount()==8,"real server restart preserved sealed batch/water/exact progress without catch-up");
        var ready=(FermentationCrockBlockEntity)level.getBlockEntity(fixture(1));check(ready.stage()==Stage.READY&&ready.pendingResult().getCount()==7,"real server restart preserved partially bottled ready batch");
        var open=(FermentationCrockBlockEntity)level.getBlockEntity(fixture(2));check(open.stage()==Stage.OPEN&&open.ingredients().size()==1&&open.ingredients().getFirst().is(ModItems.TOFU.get()),"real server restart preserved incomplete open batch");
        var f=(AbstractFurnaceBlockEntity)level.getBlockEntity(fixture(3));
        var expected=TagParser.parseTag(java.nio.file.Files.readString(java.nio.file.Path.of("gate4-expected.snbt"))).getCompound("Furnace");
        check(f.saveWithoutMetadata(level.registryAccess()).equals(expected),"real server restart preserved mid-cook furnace exactly");
        // Complete the disk-restored state in the already entity-tracked spawn fixture plot.
        // A freshly synchronous-loaded distant chunk is not yet visible to entity queries in SERVER_STARTED.
        var restored=f.saveWithFullMetadata(level.registryAccess());
        f=freshFurnace(level);f.loadWithComponents(restored,level.registryAccess());
        int before=bottles(level);
        for(int i=0;i<301;i++)AbstractFurnaceBlockEntity.serverTick(level,POS,level.getBlockState(POS),f);
        log("RESTART FURNACE CHECK input="+f.getItem(0)+" output="+f.getItem(2)+" glassDelta="+(bottles(level)-before));
        check(f.getItem(0).isEmpty()&&f.getItem(2).getCount()==2&&bottles(level)-before==2,"restarted furnace state completes remaining inputs with exact bottle count in tracked plot");
        var persisted=c.saveCustomOnly(level.registryAccess());ticks(c,1);check(c.remainingTicks()==119876,"restarted crock resumes by one actual ticker call");
        c.loadCustomOnly(persisted,level.registryAccess());c.setChanged();
        extraChecks(server);log("DISK RESTART AUDIT SUCCESS platform="+platform);
    }

    static void extraChecks(MinecraftServer server){
        var level=server.overworld();var manager=server.getRecipeManager();var original=new ArrayList<RecipeHolder<?>>(manager.getRecipes());
        var recipes=manager.getAllRecipesFor(ModRecipes.FERMENTING.get());check(recipes.size()==2,"exactly two live fermentation recipes; no extra foods");
        var ops=net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess());
        for(var holder:recipes){
            var recipe=holder.value();var json=FermentingRecipe.CODEC.codec().encodeStart(ops,recipe).getOrThrow();
            var decoded=FermentingRecipe.CODEC.codec().parse(ops,json).getOrThrow();
            var buffer=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),server.registryAccess());
            try{
                ModRecipes.SERIALIZER.get().streamCodec().encode(buffer,decoded);
                var network=ModRecipes.SERIALIZER.get().streamCodec().decode(buffer);
                check(network.time()==recipe.time()&&network.water()==recipe.water()&&ItemStack.matches(network.result(),recipe.result())&&network.ingredients().size()==recipe.ingredients().size(),"JSON and network codec roundtrip: "+holder.id());
            }finally{buffer.release();}
        }
        var p=actor(level);var pos=POS.offset(5,0,0);var c=crock(level,pos);
        click(c,p,stack("tofu",1));click(c,p,new ItemStack(Items.WATER_BUCKET));
        check(c.waterCharge()==1&&inventoryCount(p,Items.BUCKET)==1,"Gate14.0.1: open water charge does not inspect partial recipe candidates");
        c=crock(level,pos);p.getInventory().clearContent();click(c,p,stack("soy_sauce_mash",1));click(c,p,ItemStack.EMPTY);
        check(c.stage()==Stage.OPEN,"soy mash cannot seal without water");
        click(c,p,PotionContents.createItemStack(Items.POTION,Potions.POISON));check(c.waterCharge()==0&&p.getMainHandItem().is(Items.POTION),"poison potion is not accepted as water");
        click(c,p,new ItemStack(Items.WATER_BUCKET));int returned=inventoryCount(p,Items.BUCKET);click(c,p,new ItemStack(Items.WATER_BUCKET));
        check(c.waterCharge()==1&&inventoryCount(p,Items.BUCKET)==returned&&p.getMainHandItem().is(Items.WATER_BUCKET),"second water charge rejected with no extra returned bucket");
        var duplicate=new RecipeHolder<>(net.minecraft.resources.ResourceLocation.parse("gate4audit:duplicate_soy"),recipes.stream().map(RecipeHolder::value).filter(r->r.water()==1).findFirst().orElseThrow());
        try{
            var augmented=new ArrayList<RecipeHolder<?>>(original);augmented.add(duplicate);manager.replaceRecipes(augmented);
            click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.OPEN&&c.ingredients().size()==1&&c.pendingResult().isEmpty(),"isolated ambiguous recipe fixture refuses seal and preserves input");
        }finally{manager.replaceRecipes(original);}
        click(c,p,ItemStack.EMPTY);check(c.stage()==Stage.SEALED,"removing test conflict permits normal sealing");
        try{
            manager.replaceRecipes(original.stream().filter(h->h.value().getType()!=ModRecipes.FERMENTING.get()).toList());ticks(c,10);
            check(c.remainingTicks()==119990&&c.pendingResult().getCount()==8,"locked batch survives recipe removal/reload without rerolling result or time");
        }finally{manager.replaceRecipes(original);}
        ticks(c,119990);fill(p);click(c,p,new ItemStack(Items.GLASS_BOTTLE,2));
        check(p.getMainHandItem().is(Items.GLASS_BOTTLE)&&p.getMainHandItem().getCount()==1&&c.pendingResult().getCount()==7&&drops(level,new AABB(pos).inflate(8),ModItems.SOY_SAUCE.get())>=1,"full inventory with stacked empty bottles consumes one, drops one soy sauce, keeps remaining bottle");
        level.destroyBlock(pos,true);check(drops(level,new AABB(pos).inflate(8),ModItems.SOY_SAUCE.get())==1,"breaking unbottled ready soy sauce invents no additional glass containers");
        c=crock(level,pos);p.getInventory().clearContent();click(c,p,stack("tofu",1));click(c,p,stack("salt",1));click(c,p,ItemStack.EMPTY);ticks(c,8);
        var breakBox=new AABB(pos).inflate(8);int tofuBefore=drops(level,breakBox,ModItems.TOFU.get()),saltBefore=drops(level,breakBox,ModItems.SALT.get());
        level.destroyBlock(pos,true);check(drops(level,breakBox,ModItems.TOFU.get())-tofuBefore==1&&drops(level,breakBox,ModItems.SALT.get())-saltBefore==1,"breaking sealed crock refunds both original solids exactly once");
        level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(8)).forEach(ItemEntity::discard);log("CODECS, CONFLICT GUARD, WATER AND CONTAINER BOUNDARIES SUCCESS");
    }
}
