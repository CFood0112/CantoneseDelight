package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.RoastingOvenBlock;
import dev.cfood.cantonesedelight.block.entity.RoastingOvenBlockEntity;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.recipe.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Gate 8 only; accelerated ticker calls and fixtures never enter release JARs. */
public final class Gate8Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16),REMOTE=new BlockPos(16000,200,16000);
    static final String[] RAW={"raw_roast_goose","raw_roast_chicken","raw_crispy_roast_pork","raw_char_siu"};
    static final String[] DONE={"roast_goose","roast_chicken","crispy_roast_pork","char_siu"};
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Gate 8: "+message);}
    static void log(String message){CantoneseDelight.LOGGER.info("GATE8 {}",message);}
    static RoastingOvenBlockEntity fresh(ServerLevel l,BlockPos p){l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(p,ModBlocks.ROASTING_OVEN.get().defaultBlockState());return (RoastingOvenBlockEntity)l.getBlockEntity(p);}
    static void ticks(RoastingOvenBlockEntity b,int n){for(int i=0;i<n;i++)RoastingOvenBlockEntity.tick(b.getLevel(),b.getBlockPos(),b.getBlockState(),b);}
    static void load(RoastingOvenBlockEntity b,CompoundTag tag){b.loadCustomOnly(tag,b.getLevel().registryAccess());b.setChanged();}
    static CompoundTag tag(RoastingOvenBlockEntity b){return b.saveCustomOnly(b.getLevel().registryAccess());}
    static void tickets(ServerLevel l,boolean on){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)l.setChunkForced(x,z,on);}
    static void finish(MinecraftServer s,String platform,String status){pending=false;Gate1Audit.passed=true;log(status+" platform="+platform);tickets(s.overworld(),false);s.halt(false);}
    static void fail(MinecraftServer s,String platform,Throwable f){pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE8 FAILED platform="+platform,f);tickets(s.overworld(),false);s.overworld().setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);s.halt(false);}
    public static void run(MinecraftServer s,String platform){
        var l=s.overworld();l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,s);pending=true;tickets(l,true);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed;boolean started;public void tick(MinecraftServer current){if(current!=s||started||++elapsed<25)return;started=true;try{
            if(Boolean.getBoolean("cantonesedelight.gate8Reload")){reload(s);finish(s,platform,"DISK RESTART SUCCESS");return;}
            if(Boolean.getBoolean("cantonesedelight.gate8ClientServer")){clientServer(s,platform);return;}
            core(s);menus(s);fuelAndBreak(s);unload(s,platform);
        }catch(Throwable f){fail(s,platform,f);}}});
    }
    static void core(MinecraftServer s){
        var l=s.overworld();
        check(ModItems.ids().size()==49,"49 items, 46 independent and 3 machine block items");
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==16,"16 blocks");
        check(BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==4,"4 block entity types");
        check(BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==2&&BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3,"2 menus, 3 recipe types");
        check(s.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==31,"31 own recipes load without errors");
        for(int r=0;r<4;r++){
            var b=fresh(l,POS);var rec=RoastingOvenBlockEntity.recipe(l,stack(RAW[r],1));
            check(rec!=null&&rec.cookingTime()==1200&&rec.result().is(item(DONE[r]))&&rec.result().getCount()==1,"frozen recipe pair and 1200 time: "+RAW[r]);
            var ops=net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,s.registryAccess());
            var json=RoastingRecipe.CODEC.codec().encodeStart(ops,rec).getOrThrow();check(RoastingRecipe.CODEC.codec().parse(ops,json).getOrThrow().cookingTime()==1200,"recipe codec round trip");
            b.setItem(0,stack(RAW[r],1));b.setItem(6,new ItemStack(Items.COAL));ticks(b,1199);
            check(b.progress(0)==1199&&b.getItem(3).isEmpty()&&b.burnTime()==401&&b.getBlockState().getValue(RoastingOvenBlock.LIT),"1199 boundary and single fire consumption");ticks(b,1);
            check(b.getItem(0).isEmpty()&&b.getItem(3).is(item(DONE[r]))&&b.getItem(3).getCount()==1&&b.burnTime()==400&&!b.getBlockState().getValue(RoastingOvenBlock.LIT),"1200 boundary, output1, input consumed1, finished unlit");
            ticks(b,100);check(b.burnTime()==400,"finished oven does not idle-burn");
        }
        for(int n=1;n<=3;n++)for(boolean mixed:new boolean[]{false,true}){
            var b=fresh(l,POS);for(int i=0;i<n;i++)b.setItem(i,stack(RAW[mixed?i:0],1));b.setItem(6,new ItemStack(Items.COAL));ticks(b,37);
            for(int i=0;i<n;i++)check(b.progress(i)==37,"independent simultaneous lane "+i+" count="+n+" mixed="+mixed);
            check(b.burnTime()==1563,"shared fire consumes 37 ticks for "+n+" active lanes");
        }
        var b=fresh(l,POS);b.setItem(0,stack(RAW[0],1));b.setItem(6,new ItemStack(Items.COAL));ticks(b,600);b.setItem(1,stack(RAW[1],1));ticks(b,100);
        check(b.progress(0)==700&&b.progress(1)==100,"staggered lanes retain independent progress");
        var removed=b.removeItem(0,1);check(removed.is(item(RAW[0]))&&b.progress(0)==0&&!removed.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA),"unfinished extraction returns original raw without progress");
        b.setItem(0,removed);ticks(b,1);check(b.progress(0)==1,"reinsertion begins fresh");
        var t=tag(b);var all=net.minecraft.core.NonNullList.withSize(7,ItemStack.EMPTY);for(int i=0;i<7;i++)all.set(i,b.getItem(i).copy());all.set(3,stack(DONE[0],1));net.minecraft.world.ContainerHelper.saveAllItems(t,all,s.registryAccess());load(b,t);
        int p=b.progress(0),q=b.progress(1),burn=b.burnTime();ticks(b,10);check(b.progress(0)==p&&b.progress(1)==q+10&&b.burnTime()==burn-10,"occupied output blocks only corresponding lane");
        b.removeItem(1,1);burn=b.burnTime();ticks(b,50);check(b.burnTime()==burn&&!b.getBlockState().getValue(RoastingOvenBlock.LIT),"all remaining lanes blocked: heat paused and unlit");b.removeItem(3,1);ticks(b,1);check(b.progress(0)==p+1&&b.burnTime()==burn-1,"unblocking resumes retained progress/heat");
        b=fresh(l,POS);b.setItem(0,stack(RAW[0],1));b.setItem(6,new ItemStack(Items.STICK));ticks(b,100);check(b.progress(0)==100&&b.burnTime()==0&&!b.getBlockState().getValue(RoastingOvenBlock.LIT),"fuel exhaustion pauses unlit");ticks(b,20);check(b.progress(0)==100,"fuel exhaustion retains progress");b.setItem(6,new ItemStack(Items.COAL));ticks(b,1);check(b.progress(0)==101,"new fuel resumes");
        log("RECIPES LANES HEAT BOUNDARIES SUCCESS");
    }
    static void menus(MinecraftServer s){
        var l=s.overworld();var p=actor(l);var b=fresh(l,POS);var m=new RoastingOvenMenu(1,p.getInventory(),b,b.data);
        for(int i=0;i<6;i++)check(m.getSlot(i).getMaxStackSize()==1,"machine lane slot capped1: "+i);
        check(!m.getSlot(3).mayPlace(stack(DONE[0],1))&&!m.getSlot(6).mayPlace(new ItemStack(Items.DIRT)),"output insertion and invalid fuel rejected");
        p.getInventory().setItem(9,stack(RAW[0],8));for(int i=0;i<3;i++){m.clicked(7,0,ClickType.QUICK_MOVE,p);check(p.getInventory().getItem(9).getCount()==7-i&&b.getItem(i).getCount()==1,"native QUICK_MOVE moves exactly one blank per physical click");}
        m.clicked(7,0,ClickType.QUICK_MOVE,p);check(p.getInventory().getItem(9).getCount()==5,"full raw slots stop quick move");
        p.getInventory().setItem(10,new ItemStack(Items.COAL,9));m.clicked(8,0,ClickType.QUICK_MOVE,p);check(b.getItem(6).getCount()==9,"fuel shift-click normal stacking");
        ticks(b,1200);m.clicked(3,0,ClickType.QUICK_MOVE,p);check(b.getItem(3).isEmpty()&&inventoryCount(p,item(DONE[0]))==1,"output shift-click returns to player inventory");
        m.setCarried(stack(DONE[0],4));m.clicked(3,0,ClickType.PICKUP,p);check(b.getItem(3).isEmpty()&&m.getCarried().getCount()==4,"native manual output insertion denied");
        m.setCarried(stack(RAW[1],4));m.clicked(0,0,ClickType.PICKUP,p);check(b.getItem(0).getCount()==1&&m.getCarried().getCount()==3,"native pickup puts at most one raw");
        ticks(b,11);m.setCarried(ItemStack.EMPTY);m.clicked(0,0,ClickType.PICKUP,p);check(b.progress(0)==0&&m.getCarried().getCount()==1,"native pickup extraction resets progress");
        m.setCarried(ItemStack.EMPTY);p.getInventory().setItem(0,stack(RAW[2],8));m.clicked(0,0,ClickType.SWAP,p);check(b.getItem(0).getCount()==1&&p.getInventory().getItem(0).getCount()==7,"native hotbar swap also caps raw slot1");
        p.getInventory().setItem(0,stack(DONE[0],8));m.clicked(3,0,ClickType.SWAP,p);check(b.getItem(3).isEmpty()&&p.getInventory().getItem(0).getCount()==8,"hotbar swap cannot insert output");
        fill(p);var before=b.getItem(4).copy();m.clicked(4,0,ClickType.QUICK_MOVE,p);check(ItemStack.matches(before,b.getItem(4)),"full player inventory leaves output safely in oven");
        var grid=new TransientCraftingContainer(m,3,3);for(int i=0;i<9;i++)grid.setItem(i,new ItemStack(i<3||i>=6?Items.BRICKS:i==4?Items.FURNACE:Items.IRON_BARS));
        check(s.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,grid.asCraftInput(),l).orElseThrow().value().assemble(grid.asCraftInput(),s.registryAccess()).is(ModItems.ROASTING_OVEN.get()),"oven ordinary crafting recipe produces correct block item");
        for(String id:DONE)check(stack(id,1).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.ResourceLocation.parse("c:foods/cooked_meat"))),"new roast common cooked meat tag loads: "+id);
        var t=tag(b);t.putInt("BurnTime",99999);t.putInt("TotalBurnTime",200000);load(b,t);var data=new SimpleContainerData(16);for(int i=0;i<16;i++)data.set(i,(short)b.data.get(i));var client=new RoastingOvenMenu(2,p.getInventory(),new net.minecraft.world.SimpleContainer(7),data);
        check(client.counter(6)==99999&&client.counter(7)==200000,"signed-short wire round trip preserves full fuel counters");
        log("NATIVE MENU SLOTS SHIFT SYNC SUCCESS");
    }
    static void fuelAndBreak(MinecraftServer s){
        var l=s.overworld();var b=fresh(l,POS);check(RoastingFuel.duration(new ItemStack(Items.COAL))==1600&&RoastingFuel.duration(new ItemStack(Items.LAVA_BUCKET))==20000,"loader standard coal/lava fuel durations");
        b.setItem(6,new ItemStack(Items.LAVA_BUCKET));ticks(b,20);check(b.getItem(6).is(Items.LAVA_BUCKET)&&b.burnTime()==0,"no blank never consumes fuel");b.setItem(0,stack(RAW[0],1));ticks(b,1);check(b.getItem(6).is(Items.BUCKET)&&b.burnTime()==19999,"lava consumes1, keeps empty bucket");
        b.setItem(6,new ItemStack(Items.DIRT));check(b.getItem(6).is(Items.BUCKET),"container rejects non-fuel replacement");
        var t=tag(b);var all=net.minecraft.core.NonNullList.withSize(7,ItemStack.EMPTY);for(int i=0;i<3;i++){all.set(i,stack(RAW[i],1));all.set(i+3,stack(DONE[i],1));}all.set(6,new ItemStack(Items.COAL,7));net.minecraft.world.ContainerHelper.saveAllItems(t,all,s.registryAccess());load(b,t);
        var box=new AABB(POS).inflate(5);l.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
        var breaker=(net.minecraft.server.level.ServerPlayer)actor(l);breaker.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_PICKAXE));check(breaker.gameMode.destroyBlock(POS),"real survival pickaxe break succeeds");
        for(int i=0;i<3;i++)check(drops(l,box,item(RAW[i]))==1&&drops(l,box,item(DONE[i]))==1,"break conserves both lane inventories once");check(drops(l,box,Items.COAL)==7&&drops(l,box,ModItems.ROASTING_OVEN.get())==1,"fuel inventory and block drop once, spent heat not refunded");
        check(l.getEntitiesOfClass(ItemEntity.class,box).stream().mapToInt(e->e.getItem().getCount()).sum()==14,"exactly 6 lane items, 7 unburned coal, 1 oven; no extra drops");l.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
        b=fresh(l,POS);check(b.burnTime()==0&&b.progress(0)==0,"fresh oven has no retained progress/heat");
        b.setItem(0,stack(RAW[0],1));b.setItem(6,new ItemStack(Items.COAL));ticks(b,1200);
        l.setBlockAndUpdate(POS.below(),Blocks.HOPPER.defaultBlockState());var bottom=(HopperBlockEntity)l.getBlockEntity(POS.below());
        l.setBlockAndUpdate(POS.above(),Blocks.HOPPER.defaultBlockState());var top=(HopperBlockEntity)l.getBlockEntity(POS.above());top.setItem(0,stack(RAW[1],3));
        for(int i=0;i<100;i++){HopperBlockEntity.pushItemsTick(l,POS.below(),l.getBlockState(POS.below()),bottom);HopperBlockEntity.pushItemsTick(l,POS.above(),l.getBlockState(POS.above()),top);}
        check(bottom.isEmpty()&&top.getItem(0).getCount()==3&&b.getItem(0).isEmpty()&&!b.getItem(3).isEmpty(),"actual hoppers neither insert nor extract");l.setBlockAndUpdate(POS.below(),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(POS.above(),Blocks.AIR.defaultBlockState());
        log("FUEL REMAINDER BREAK HOPPER SUCCESS");
    }
    static void saveFixture(MinecraftServer s){
        var b=fresh(s.overworld(),POS);var t=tag(b);var items=net.minecraft.core.NonNullList.withSize(7,ItemStack.EMPTY);for(int i=0;i<3;i++){items.set(i,stack(RAW[i],1));items.set(i+3,stack(DONE[i],1));}items.set(6,new ItemStack(Items.COAL,13));net.minecraft.world.ContainerHelper.saveAllItems(t,items,s.registryAccess());t.putIntArray("Progress",new int[]{123,456,789});t.putIntArray("Duration",new int[]{1200,1200,1200});t.putInt("BurnTime",777);t.putInt("TotalBurnTime",1600);load(b,t);
    }
    static void reload(MinecraftServer s){
        var l=s.overworld();var b=(RoastingOvenBlockEntity)l.getBlockEntity(POS);check(b!=null,"new JVM recovered oven");for(int i=0;i<3;i++){check(b.getItem(i).is(item(RAW[i]))&&b.getItem(i+3).is(item(DONE[i]))&&b.progress(i)==new int[]{123,456,789}[i],"new JVM slot pair and independent progress preserved lane="+i);b.removeItem(i+3,1);}check(b.getItem(6).getCount()==13&&b.burnTime()==777&&b.totalBurnTime()==1600,"new JVM fuel stack, remaining and total heat preserved");ticks(b,1200);for(int i=0;i<3;i++)check(b.getItem(i).isEmpty()&&b.getItem(i+3).is(item(DONE[i])),"new JVM resumes and completes each lane");
    }
    static void unload(MinecraftServer s,String platform){
        var l=s.overworld();l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);var initial=fresh(l,REMOTE);initial.setItem(0,stack(RAW[0],1));initial.setItem(6,new ItemStack(Items.LAVA_BUCKET));
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,baseline,burn;RoastingOvenBlockEntity b=initial;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;
            if(phase==0&&elapsed>=30&&b.progress(0)>0){l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;elapsed=0;}
            else if(phase==1&&l.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){baseline=b.progress(0);burn=b.burnTime();phase=2;elapsed=0;}
            else if(phase==2&&elapsed>=40){check(b.progress(0)==baseline&&b.burnTime()==burn,"actually unloaded chunk neither cooks nor burns");l.setDayTime(l.getDayTime()+2400000);l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);l.getChunk(REMOTE);b=(RoastingOvenBlockEntity)l.getBlockEntity(REMOTE);check(b.progress(0)==baseline&&b.burnTime()==burn,"actual disk chunk reload exact state, no time catch-up");phase=3;elapsed=0;}
            else if(phase==3&&elapsed>=30){check(b.progress(0)>baseline&&b.progress(0)-baseline<=30,"normal block ticking resumes after reload");l.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);saveFixture(s);finish(s,platform,"SERVER AUDIT SUCCESS");}
            if(elapsed>1400)throw new IllegalStateException("chunk transition timeout phase="+phase);
        }catch(Throwable f){fail(s,platform,f);}}});
    }
    static void clientServer(MinecraftServer s,String platform){
        var l=s.overworld();fresh(l,POS);l.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(30)).forEach(ItemEntity::discard);for(int x=13;x<=21;x++)for(int z=13;z<=21;z++)l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed;boolean joined;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;var ps=s.getPlayerList().getPlayers();if(!joined&&!ps.isEmpty()){joined=true;var p=ps.getFirst();p.teleportTo(16.5,300,19.5);p.getInventory().clearContent();p.getInventory().setItem(0,stack(RAW[0],2));p.getInventory().setItem(1,new ItemStack(Items.COAL,2));p.getInventory().setItem(9,stack(RAW[0],5));p.getInventory().setItem(10,new ItemStack(Items.COAL,2));p.inventoryMenu.broadcastChanges();log("CLIENT PLAYER READY platform="+platform);}if(joined&&ps.isEmpty())finish(s,platform,"NETWORK CLIENT SERVER SUCCESS");if(elapsed>4400)throw new IllegalStateException("client timeout");}catch(Throwable f){fail(s,platform,f);}}});log("CLIENT SERVER READY platform="+platform);
    }
}
