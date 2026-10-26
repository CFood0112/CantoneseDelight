package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity;
import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import dev.cfood.cantonesedelight.recipe.OilPressingRecipe;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.*;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Gate 5 only: no Gate 2/3/4 full suites. All tickets and synthetic fixtures stay in audit builds. */
public final class Gate5Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16),REMOTE=new BlockPos(16000,200,16000);
    private static final AABB BOX=new AABB(POS).inflate(5);
    static void check(boolean value,String message){Gate1Audit.require(value,"Gate 5: "+message);}
    static void log(String message){CantoneseDelight.LOGGER.info("GATE5 {}",message);}
    static void clean(ServerLevel level){level.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static ManualOilPressBlockEntity fresh(ServerLevel level){return fresh(level,POS);}
    static ManualOilPressBlockEntity fresh(ServerLevel level,BlockPos pos){
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());if(pos.equals(POS))clean(level);
        level.setBlockAndUpdate(pos,ModBlocks.OIL_PRESS.get().defaultBlockState());return (ManualOilPressBlockEntity)level.getBlockEntity(pos);
    }
    static void fillPress(ManualOilPressBlockEntity press,String source,int count,int bottles){press.setItem(0,stack(source,count));if(bottles>0)press.setItem(1,new ItemStack(Items.GLASS_BOTTLE,bottles));}
    static void ticks(ManualOilPressBlockEntity press,int count){for(int i=0;i<count;i++)ManualOilPressBlockEntity.tick(press.getLevel(),press.getBlockPos(),press.getBlockState(),press);}
    static ManualOilPressBlockEntity roundtrip(ManualOilPressBlockEntity press){
        var level=(ServerLevel)press.getLevel();var restored=(ManualOilPressBlockEntity)BlockEntity.loadStatic(press.getBlockPos(),press.getBlockState(),press.saveWithFullMetadata(level.registryAccess()),level.registryAccess());
        level.removeBlockEntity(press.getBlockPos());level.setBlockEntity(restored);return restored;
    }
    static void seedOutput(ManualOilPressBlockEntity press,int slot,ItemStack stack){
        var level=press.getLevel();var tag=press.saveCustomOnly(level.registryAccess());var items=NonNullList.withSize(4,ItemStack.EMPTY);
        for(int i=0;i<4;i++)items.set(i,press.getItem(i).copy());items.set(slot,stack);
        net.minecraft.world.ContainerHelper.saveAllItems(tag,items,level.registryAccess());press.loadCustomOnly(tag,level.registryAccess());
    }
    static void forcePlots(ServerLevel level,boolean forced){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,forced);}
    public static void run(MinecraftServer server,String platform)throws Exception{
        var level=server.overworld();for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.getChunk(x,z);
        if(Boolean.getBoolean("cantonesedelight.gate5Reload")){reload(server,platform);Gate1Audit.passed=true;return;}
        forcePlots(level,true);pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int warmup;boolean started;
            public void tick(MinecraftServer current){if(current!=server||started||++warmup<20)return;started=true;
                try{
                    if(Boolean.getBoolean("cantonesedelight.gate5UiServer")){uiServer(server,platform);return;}
                    registryAndCodec(server);cycles(server);menus(server);breakage(server);compost(server);relatedPersistence(server);actualUnload(server,platform);
                }catch(Throwable failure){fail(server,platform,failure);}
            }
        });
    }
    static void fail(MinecraftServer server,String platform,Throwable failure){forcePlots(server.overworld(),false);server.overworld().setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE5 FAIL platform="+platform,failure);server.halt(false);}
    static void registryAndCodec(MinecraftServer server){
        check(BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==44,"44 approved items including goose meat, no extra oil containers");
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==15,"15 approved blocks including Gate 6 technical hanging sausage");
        check(BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3,"crock, press and Gate 6 technical drying clock block entities");
        check(BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==1,"only oil press menu");
        check(server.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==26,"26 own recipes including four Gate 5 and four goose-meat additions");
        var recipes=server.getRecipeManager().getAllRecipesFor(ModRecipes.OIL_PRESSING.get());check(recipes.size()==3,"exactly three oil-source recipes");
        var ops=net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE,server.registryAccess());
        for(var holder:recipes){
            var r=holder.value();var json=OilPressingRecipe.CODEC.codec().encodeStart(ops,r).getOrThrow();var decoded=OilPressingRecipe.CODEC.codec().parse(ops,json).getOrThrow();
            var buf=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),server.registryAccess());
            try{ModRecipes.OIL_SERIALIZER.get().streamCodec().encode(buf,decoded);var net=ModRecipes.OIL_SERIALIZER.get().streamCodec().decode(buf);
                check(net.time()==100&&net.ingredientCount()==r.ingredientCount()&&ItemStack.matches(net.oil(),r.oil())&&ItemStack.matches(net.byproduct(),r.byproduct()),"JSON/network codec preserves oil and optional meal: "+holder.id());
            }finally{buf.release();}
        }
        check(ModItems.COOKING_OIL.get().getCraftingRemainingItem()==Items.GLASS_BOTTLE,"existing oil bottle still defines one empty-glass remainder");
    }
    static void cycles(MinecraftServer server){
        var level=server.overworld();var p=actor(level);
        for(String source:List.of("soybean","minecraft:pumpkin_seeds","minecraft:melon_seeds")){
            int count=source.equals("soybean")?4:8,meal=source.equals("soybean")?2:0;var press=fresh(level);fillPress(press,source,count*2,2);
            check(press.tryStart(p),"starts "+source);check(!press.tryStart(p),"one click cannot start a second "+source+" batch");
            check(press.lockedSource().getCount()==count&&press.lockedBottle().getCount()==1&&press.getItem(0).getCount()==count&&press.getItem(1).getCount()==1,"one batch reserved; extra inputs retained: "+source);
            check(press.getBlockState().getValue(ManualOilPressBlock.PROCESSING),"handle pressed during processing");
            ticks(press,99);check(press.isProcessing()&&press.getItem(2).isEmpty()&&press.getItem(3).isEmpty(),"no early output at 99 ticks");ticks(press,1);
            check(!press.isProcessing()&&press.getItem(2).is(ModItems.COOKING_OIL.get())&&press.getItem(2).getCount()==1&&press.getItem(3).getCount()==meal,"100 ticks settle one oil and correct optional meal: "+source);
            check(!press.getBlockState().getValue(ManualOilPressBlock.PROCESSING),"handle rebounds after completion");ticks(press,200);
            check(press.getItem(2).getCount()==1&&press.getItem(0).getCount()==count&&press.getItem(1).getCount()==1,"no automatic second batch or duplicate output");
        }
        var press=fresh(level);fillPress(press,"soybean",4,0);check(!press.tryStart(p)&&press.getItem(0).getCount()==4,"missing glass cannot start or consume source");
        press.setItem(1,new ItemStack(Items.GLASS_BOTTLE));press.setItem(0,stack("soybean",3));check(!press.tryStart(p),"insufficient source count refuses start");
        press=fresh(level);fillPress(press,"soybean",4,1);seedOutput(press,2,stack("cooking_oil",16));check(!press.tryStart(p)&&press.getItem(1).getCount()==1,"full oil output blocks without spending bottle");
        seedOutput(press,2,ItemStack.EMPTY);seedOutput(press,3,stack("soybean_meal",63));check(!press.tryStart(p)&&press.getItem(0).getCount()==4,"insufficient byproduct capacity blocks entire soybean batch");
        press=fresh(level);fillPress(press,"minecraft:pumpkin_seeds",8,1);seedOutput(press,3,stack("soybean_meal",64));check(press.tryStart(p),"seed-only recipe ignores full unused byproduct slot");ticks(press,100);check(press.getItem(2).getCount()==1&&press.getItem(3).getCount()==64,"seed oil does not alter existing meal");
        press=fresh(level);fillPress(press,"soybean",4,1);seedOutput(press,2,stack("cooking_oil",15));seedOutput(press,3,stack("soybean_meal",62));check(press.tryStart(p),"exact dual-output capacity allows start");
        seedOutput(press,2,stack("cooking_oil",16));ticks(press,150);
        check(press.isProcessing()&&press.progress()==100&&press.getItem(3).getCount()==62&&press.lockedSource().getCount()==4,"unexpected mid-process output blockage retains escrow and settles neither output");
        seedOutput(press,2,stack("cooking_oil",15));ticks(press,1);check(!press.isProcessing()&&press.getItem(2).getCount()==16&&press.getItem(3).getCount()==64,"free capacity commits both outputs once");
        var recipes=new ArrayList<RecipeHolder<?>>(server.getRecipeManager().getRecipes());press=fresh(level);fillPress(press,"soybean",4,1);check(press.tryStart(p),"snapshot batch starts");
        try{server.getRecipeManager().replaceRecipes(recipes.stream().filter(h->h.value().getType()!=ModRecipes.OIL_PRESSING.get()).toList());ticks(press,100);check(press.getItem(2).getCount()==1&&press.getItem(3).getCount()==2,"locked batch survives recipe reload/removal");}finally{server.getRecipeManager().replaceRecipes(recipes);}
        check(!ManualOilPressBlockEntity.isOilSource(new ItemStack(Items.WHEAT_SEEDS)),"no automatic third-party or arbitrary seed acceptance");
        log("CYCLES AND ATOMIC OUTPUTS SUCCESS");
    }
    static void menus(MinecraftServer server){
        var level=server.overworld();var p=actor(level);var press=fresh(level);var menu=new ManualOilPressMenu(7,p.getInventory(),press,press.data);
        p.getInventory().setItem(9,stack("soybean",8));p.getInventory().setItem(10,new ItemStack(Items.GLASS_BOTTLE,2));menu.quickMoveStack(p,4);menu.quickMoveStack(p,5);
        check(press.getItem(0).getCount()==8&&press.getItem(1).getCount()==2,"GUI shift-click loads the two intended input slots");
        check(!menu.getSlot(2).mayPlace(stack("cooking_oil",1))&&!menu.getSlot(3).mayPlace(stack("soybean_meal",1)),"output slots refuse all manual insertion");
        check(press.tryStart(p),"menu-prepared batch starts by server handle action");
        var snapshot=press.saveCustomOnly(level.registryAccess());
        for(ClickType type:List.of(ClickType.PICKUP,ClickType.QUICK_MOVE,ClickType.SWAP,ClickType.THROW,ClickType.PICKUP_ALL)){
            menu.clicked(0,0,type,p);menu.clicked(1,0,type,p);
            check(press.saveCustomOnly(level.registryAccess()).equals(snapshot),"locked inputs unchanged under "+type);
        }
        p.getInventory().setItem(11,stack("soybean",4));p.getInventory().setItem(12,new ItemStack(Items.GLASS_BOTTLE));
        menu.quickMoveStack(p,6);menu.quickMoveStack(p,7);press.setItem(0,stack("soybean",1));press.removeItem(1,1);press.removeItemNoUpdate(0);
        check(press.saveCustomOnly(level.registryAccess()).equals(snapshot),"shift-merge and direct container mutations cannot replace locked inputs");
        var client=new ManualOilPressMenu(7,actor(level).getInventory());
        menu.setSynchronizer(new ContainerSynchronizer(){
            public void sendInitialData(AbstractContainerMenu m,NonNullList<ItemStack> stacks,ItemStack carried,int[] data){for(int i=0;i<stacks.size();i++)client.getSlot(i).set(stacks.get(i).copy());for(int i=0;i<data.length;i++)client.setData(i,(short)data[i]);}
            public void sendSlotChange(AbstractContainerMenu m,int slot,ItemStack stack){client.getSlot(slot).set(stack.copy());}
            public void sendCarriedChange(AbstractContainerMenu m,ItemStack stack){client.setCarried(stack.copy());}
            public void sendDataChange(AbstractContainerMenu m,int index,int value){client.setData(index,(short)value);}
        });
        ticks(press,50);menu.broadcastChanges();check(client.isProcessing()&&client.progressPixels()==12&&!client.getSlot(0).mayPickup(p),"vanilla menu synchronization displays half progress and input lock");
        var peer=actor(level);check(!press.tryStart(peer),"second player cannot start a duplicate batch");
        ticks(press,50);menu.broadcastChanges();check(!client.isProcessing()&&client.getSlot(2).getItem().getCount()==1&&client.getSlot(3).getItem().getCount()==2,"completion synchronizes both outputs and unlocked state");
        menu.quickMoveStack(p,2);menu.quickMoveStack(p,3);check(inventoryCount(p,ModItems.COOKING_OIL.get())==1&&inventoryCount(p,ModItems.SOYBEAN_MEAL.get())==2,"shift-click outputs transfers exactly one oil and two meal");
        check(!ManualOilPressBlock.isHandle(POS,new BlockHitResult(new Vec3(16.5,300.4,16.3),Direction.NORTH,POS,false))&&ManualOilPressBlock.isHandle(POS,new BlockHitResult(new Vec3(16.5,301,16.5),Direction.UP,POS,false)),"body and physical handle have distinct interaction targets");
        press=fresh(level);p.setPos(16.5,300,16.5);
        check(press.createMenu(8,p.getInventory(),p) instanceof ManualOilPressMenu,"registered provider constructs correct server menu; real body-open tested with connected GUI client");
        p.setPos(1000,300,1000);check(!menu.stillValid(p),"out-of-range player cannot keep machine menu valid");
        log("MENU LOCKING AND SYNCHRONIZATION SUCCESS");
    }
    static void breakage(MinecraftServer server){
        var level=server.overworld();var p=actor(level);var press=fresh(level);fillPress(press,"soybean",8,2);
        var name=net.minecraft.network.chat.Component.literal("Gate 5 original bottle");press.getItem(1).set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,name);
        check(press.tryStart(p),"breakage fixture starts");ticks(press,37);press=roundtrip(press);check(press.progress()==37&&press.lockedBottle().getHoverName().equals(name),"NBT retains progress and original named glass bottle");
        level.destroyBlock(POS,true);
        check(drops(level,BOX,ModItems.SOYBEAN.get())==8&&drops(level,BOX,Items.GLASS_BOTTLE)==2&&drops(level,BOX,ModItems.COOKING_OIL.get())==0&&drops(level,BOX,ModItems.SOYBEAN_MEAL.get())==0,"breaking mid-batch returns escrow plus unused inputs, no half-products");
        press=fresh(level);fillPress(press,"soybean",4,1);check(press.tryStart(p),"finished-break fixture starts");ticks(press,100);level.destroyBlock(POS,true);
        check(drops(level,BOX,ModItems.COOKING_OIL.get())==1&&drops(level,BOX,ModItems.SOYBEAN_MEAL.get())==2&&drops(level,BOX,Items.GLASS_BOTTLE)==0&&drops(level,BOX,ModItems.SOYBEAN.get())==0,"breaking after completion drops only generated outputs once");
        clean(level);log("BREAKAGE AND NBT SUCCESS");
    }
    static void compost(MinecraftServer server){
        var level=server.overworld();var p=actor(level);level.setBlockAndUpdate(POS,Blocks.COMPOSTER.defaultBlockState());
        check(Math.abs(ComposterBlock.COMPOSTABLES.getFloat(ModItems.SOYBEAN_MEAL.get())-.65F)<.0001,"soybean meal composter probability is 65 percent");
        check(stack("soybean_meal",1).is(net.minecraft.tags.TagKey.create(Registries.ITEM,net.minecraft.resources.ResourceLocation.parse("cantonesedelight:goose_food"))),"future goose-food tag includes meal without registering goose");
        p.setItemInHand(InteractionHand.MAIN_HAND,stack("soybean_meal",2));var hit=new BlockHitResult(Vec3.atCenterOf(POS),Direction.UP,POS,false);
        level.getBlockState(POS).useItemOn(p.getMainHandItem(),level,p,InteractionHand.MAIN_HAND,hit);
        check(level.getBlockState(POS).getValue(ComposterBlock.LEVEL)==1&&p.getMainHandItem().getCount()==1,"actual vanilla composter accepts meal and consumes exactly one");
        level.setBlockAndUpdate(POS,Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL,7));level.getBlockState(POS).useItemOn(p.getMainHandItem(),level,p,InteractionHand.MAIN_HAND,hit);
        check(p.getMainHandItem().getCount()==1,"full composter does not consume extra meal");level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());log("COMPOSTER SUCCESS");
    }
    static void relatedPersistence(MinecraftServer server){
        // Shared registration and save hooks changed only by additions: check the accepted crock balance/state.
        Gate4Audit.beanCurd(server);
        var soy=server.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("cantonesedelight:fermenting/soy_sauce")).orElseThrow().value();
        check(soy.getResultItem(server.registryAccess()).getCount()==8,"shared recipe registration retains soy sauce eight-serving balance");
    }
    static void actualUnload(MinecraftServer server,String platform){
        var level=server.overworld();level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);var initial=fresh(level,REMOTE);var p=actor(level);p.setPos(16000.5,200,16000.5);fillPress(initial,"soybean",4,1);check(initial.tryStart(p),"remote fixture starts");
        var tag=initial.saveCustomOnly(level.registryAccess());tag.putInt("Duration",1000);initial.loadCustomOnly(tag,level.registryAccess());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,baseline;ManualOilPressBlockEntity observed=initial;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;
                if(phase==0&&elapsed>=30&&observed.progress()>0){check(true,"normal server ticker advances without GUI or fuel");level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;elapsed=0;}
                else if(phase==0&&elapsed>1200)throw new IllegalStateException("Remote press never became ticking: "+observed.getBlockState());
                else if(phase==1){if(level.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){baseline=observed.progress();phase=2;elapsed=0;}else if(elapsed>1200)throw new IllegalStateException("Remote press failed to unload");}
                else if(phase==2&&elapsed>=40){check(observed.progress()==baseline&&observed.isProcessing(),"real unloaded chunk pauses active batch for forty server ticks");level.setDayTime(level.getDayTime()+240000);level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);level.getChunk(REMOTE);
                    observed=(ManualOilPressBlockEntity)level.getBlockEntity(REMOTE);check(observed.progress()==baseline&&observed.lockedBottle().getCount()==1,"actual chunk disk reload restores batch without offline catch-up");phase=3;elapsed=0;}
                else if(phase==3&&elapsed>=30){check(observed.progress()>baseline&&observed.progress()-baseline<=30,"reloaded press resumes actual ticks only");level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);saveFixtures(server);forcePlots(level,false);pending=false;Gate1Audit.passed=true;log("SERVER AUDIT SUCCESS platform="+platform);server.halt(false);}
            }catch(Throwable failure){fail(server,platform,failure);}}
        });
    }
    static BlockPos fixture(int index){return new BlockPos(80+index*3,300,80);}
    static void saveFixtures(MinecraftServer server){
        var level=server.overworld();var p=actor(level);p.setPos(80.5,300,80.5);var press=fresh(level,fixture(0));fillPress(press,"soybean",8,2);check(press.tryStart(p),"restart fixture starts");ticks(press,37);press.setChanged();
        var idle=fresh(level,fixture(1));fillPress(idle,"minecraft:pumpkin_seeds",8,1);idle.setChanged();
        var done=fresh(level,fixture(2));p.setPos(86.5,300,80.5);fillPress(done,"soybean",4,1);check(done.tryStart(p),"completed restart fixture starts");ticks(done,100);done.setChanged();
    }
    static void reload(MinecraftServer server,String platform){
        var level=server.overworld();var press=(ManualOilPressBlockEntity)level.getBlockEntity(fixture(0));
        check(press!=null&&press.isProcessing()&&press.progress()==37&&press.duration()==100&&press.lockedSource().getCount()==4&&press.lockedBottle().getCount()==1&&press.getItem(0).getCount()==4&&press.getItem(1).getCount()==1,"real JVM restart preserves exact progress, escrow, extra inputs and processing state");
        ticks(press,62);check(press.getItem(2).isEmpty()&&press.progress()==99,"restarted batch still requires remaining ticks");ticks(press,1);check(!press.isProcessing()&&press.getItem(2).getCount()==1&&press.getItem(3).getCount()==2,"restarted batch completes exactly one oil plus two meal");ticks(press,100);check(press.getItem(2).getCount()==1,"restart causes no automatic next batch");
        var idle=(ManualOilPressBlockEntity)level.getBlockEntity(fixture(1));check(!idle.isProcessing()&&idle.getItem(0).getCount()==8&&idle.getItem(1).getCount()==1,"unstarted inputs persist without auto-start");
        var done=(ManualOilPressBlockEntity)level.getBlockEntity(fixture(2));check(!done.isProcessing()&&done.getItem(2).getCount()==1&&done.getItem(3).getCount()==2&&done.lockedBottle().isEmpty(),"completed outputs persist without refunded or duplicated batch");log("DISK RESTART AUDIT SUCCESS platform="+platform);
    }
    static void uiServer(MinecraftServer server,String platform){
        var level=server.overworld();for(int x=14;x<=20;x++)for(int z=14;z<=20;z++)level.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());fresh(level);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){boolean joined,verified;int elapsed;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;
                var players=server.getPlayerList().getPlayers();
                if(!joined&&!players.isEmpty()){
                    joined=true;var player=players.getFirst();player.teleportTo(16.5,300,18.5);player.getInventory().clearContent();player.getInventory().setItem(9,stack("soybean",4));player.getInventory().setItem(10,new ItemStack(Items.GLASS_BOTTLE));player.inventoryMenu.broadcastChanges();log("UI PLAYER READY platform="+platform);
                }
                if(joined&&!players.isEmpty()){
                    var p=players.getFirst();var press=(ManualOilPressBlockEntity)level.getBlockEntity(POS);
                    if(inventoryCount(p,ModItems.COOKING_OIL.get())==1&&inventoryCount(p,ModItems.SOYBEAN_MEAL.get())==2&&press.getItem(2).isEmpty()&&press.getItem(3).isEmpty())verified=true;
                }
                if(joined&&players.isEmpty()){
                    check(verified,"actual network GUI client loaded inputs, started handle, and extracted exact outputs");forcePlots(level,false);pending=false;Gate1Audit.passed=true;log("NETWORK UI SERVER SUCCESS platform="+platform);server.halt(false);
                } else if(elapsed>3600)throw new IllegalStateException("GUI client audit timeout");
            }catch(Throwable failure){fail(server,platform,failure);}}
        });log("UI SERVER READY platform="+platform);
    }
}
