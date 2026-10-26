package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.HangingCantoneseSausageBlock;
import dev.cfood.cantonesedelight.block.entity.HangingCantoneseSausageBlockEntity;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Gate 6 only. Weather changes, forced test tickets and accelerated calls never ship. */
public final class Gate6Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16),REMOTE=new BlockPos(16000,200,16000);
    static final AABB BOX=new AABB(POS).inflate(5);
    static void check(boolean ok,String message){Gate1Audit.require(ok,"Gate 6: "+message);}
    static void log(String message){CantoneseDelight.LOGGER.info("GATE6 {}",message);}
    static void weather(ServerLevel level,boolean rain,boolean thunder){level.setWeatherParameters(0,999999,rain,thunder);level.setRainLevel(rain?1:0);level.setThunderLevel(thunder?1:0);}
    static void clean(ServerLevel level){level.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static HangingCantoneseSausageBlockEntity fresh(ServerLevel level,BlockPos pos){
        level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(pos.above(),Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(pos,ModBlocks.HANGING_SAUSAGE.get().defaultBlockState());return (HangingCantoneseSausageBlockEntity)level.getBlockEntity(pos);
    }
    static int age(HangingCantoneseSausageBlockEntity be){return be.getBlockState().getValue(HangingCantoneseSausageBlock.AGE);}
    static void ticks(HangingCantoneseSausageBlockEntity be,int count){for(int i=0;i<count;i++)HangingCantoneseSausageBlockEntity.tick(be.getLevel(),be.getBlockPos(),be.getBlockState(),be);}
    static void seed(HangingCantoneseSausageBlockEntity be,int progress){var tag=be.saveCustomOnly(be.getLevel().registryAccess());tag.putInt("DryingTicks",progress);be.loadCustomOnly(tag,be.getLevel().registryAccess());be.setChanged();}
    static void tickets(ServerLevel level,boolean force){for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.setChunkForced(x,z,force);}
    public static void run(MinecraftServer server,String platform){
        var level=server.overworld();level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false,server);
        if(Boolean.getBoolean("cantonesedelight.gate6PlacementAudit")){weather(level,false,false);placement(server);log("PLACEMENT FINISH SUCCESS platform="+platform);Gate1Audit.passed=true;return;}
        if(Boolean.getBoolean("cantonesedelight.gate6Reload")){reload(server,platform);Gate1Audit.passed=true;return;}
        weather(level,false,false);tickets(level,true);pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int warmup;boolean started;
            public void tick(MinecraftServer current){if(current!=server||started||++warmup<20)return;started=true;
                try{if(Boolean.getBoolean("cantonesedelight.gate6ClientServer")){clientServer(server,platform);return;}
                    registry(server);placement(server);drying(server);removal(server);persistence(server);actualUnload(server,platform);
                }catch(Throwable failure){fail(server,platform,failure);}
            }
        });
    }
    static void fail(MinecraftServer server,String platform,Throwable failure){tickets(server.overworld(),false);server.overworld().setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE6 FAILED platform="+platform,failure);server.halt(false);}
    static void registry(MinecraftServer server){
        check(BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==42,"42 existing item IDs, no independent hanging-sausage item");
        check(!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse("cantonesedelight:hanging_cantonese_sausage"))&&ModBlocks.HANGING_SAUSAGE.get().asItem()==ModItems.RAW_CANTONESE_SAUSAGE.get(),"technical block aliases raw item only");
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==15,"one new technical block, fifteen total");
        check(BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==3,"one minimal clock BE, three total");
        check(BuiltInRegistries.RECIPE_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==2&&BuiltInRegistries.MENU.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==1,"no drying recipe type or new menu");
        check(server.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==22,"all twenty-two existing recipes retained");
        check(!stack("raw_cantonese_sausage",1).has(net.minecraft.core.component.DataComponents.FOOD)&&stack("cantonese_sausage",1).has(net.minecraft.core.component.DataComponents.FOOD),"raw stays inedible and finished sausage retains food behavior");
    }
    static void placement(MinecraftServer server){
        var level=server.overworld();var player=actor(level);player.setPos(16.5,300,18.5);
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS.above(),Blocks.OAK_PLANKS.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND,stack("raw_cantonese_sausage",2));
        var hit=new BlockHitResult(new Vec3(16.5,301,16.5),Direction.DOWN,POS.above(),false);
        var result=player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
        check(result.consumesAction()&&level.getBlockState(POS).is(ModBlocks.HANGING_SAUSAGE.get())&&player.getMainHandItem().getCount()==1,"actual raw item hangs under beam and spends exactly one");
        check(((HangingCantoneseSausageBlockEntity)level.getBlockEntity(POS)).dryingTicks()==0&&level.getBlockState(POS).getValue(HangingCantoneseSausageBlock.AGE)==0,"placement begins at zero progress/AGE");
        player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
        check(player.getMainHandItem().getCount()==1,"occupied target cannot spend or duplicate a second sausage");
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());
        for(var direction:new Direction[]{Direction.UP,Direction.NORTH}){
            player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(POS.above()),direction,POS.above(),false)));
            check(player.getMainHandItem().getCount()==1,"top/side placement rejected without consuming: "+direction);
        }
        for(var water:new net.minecraft.world.level.block.state.BlockState[]{Blocks.WATER.defaultBlockState(),Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL,3)}){
            level.setBlockAndUpdate(POS,water);player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
            check(player.getMainHandItem().getCount()==1&&level.getBlockState(POS).equals(water)&&level.getBlockEntity(POS)==null,"source/flowing water placement rejected without consuming or replacing water");
        }
        for(var support:new net.minecraft.world.level.block.Block[]{Blocks.STONE,Blocks.IRON_BLOCK,Blocks.OAK_PLANKS}){
            level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS.above(),support.defaultBlockState());player.setItemInHand(InteractionHand.MAIN_HAND,stack("raw_cantonese_sausage",2));
            player.getMainHandItem().useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
            check(level.getBlockState(POS).is(ModBlocks.HANGING_SAUSAGE.get())&&player.getMainHandItem().getCount()==1,"supports any reasonable underside, not just wood: "+support);
        }
        var wet=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(POS);ticks(wet,123);
        ((net.minecraft.world.level.block.SimpleWaterloggedBlock)ModBlocks.HANGING_SAUSAGE.get()).placeLiquid(level,POS,wet.getBlockState(),Fluids.WATER.getSource(false));ticks(wet,100);
        check(wet.dryingTicks()==123&&wet.getBlockState().getValue(HangingCantoneseSausageBlock.WATERLOGGED),"already hanging sausage can flood and preserve progress");
        ((net.minecraft.world.level.block.SimpleWaterloggedBlock)ModBlocks.HANGING_SAUSAGE.get()).pickupBlock(null,level,POS,wet.getBlockState());ticks(wet,7);check(wet.dryingTicks()==130,"draining resumes exact previous progress");
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());clean(level);
    }
    static void drying(MinecraftServer server){
        var level=server.overworld();weather(level,false,false);var be=fresh(level,POS);
        ticks(be,15999);check(be.dryingTicks()==15999&&age(be)==0,"fresh stage retains intra-stage ticks");ticks(be,1);check(age(be)==1&&be.dryingTicks()==16000,"AGE 0 to 1 exactly at 16000 ticks");
        ticks(be,15999);check(age(be)==1,"AGE 1 persists until 31999");ticks(be,1);check(age(be)==2,"AGE 1 to 2 exactly at 32000");ticks(be,15999);check(age(be)==2&&be.dryingTicks()==47999,"no early mature output at 47999");ticks(be,1);check(age(be)==3&&be.dryingTicks()==48000,"matures at exactly two days / 48000 effective ticks");
        weather(level,true,true);ticks(be,1000);check(age(be)==3&&be.dryingTicks()==48000,"mature never rots, resets or advances in bad weather");
        weather(level,false,false);be=fresh(level,POS);ticks(be,12345);
        check(level.getBlockState(POS.above()).isSolidRender(level,POS.above()),"ordinary hanging fixture has a solid roof (independent of deferred lighting updates)");weather(level,true,false);ticks(be,100);check(be.dryingTicks()==12345,"global rain pauses under roof");
        for(var direction:Direction.values())if(direction!=Direction.UP)level.setBlockAndUpdate(POS.relative(direction),Blocks.STONE.defaultBlockState());
        ticks(be,100);check(be.dryingTicks()==12345,"fully indoor rain still pauses");weather(level,false,true);ticks(be,100);check(be.dryingTicks()==12345,"global thunder flag alone also pauses");
        weather(level,false,false);ticks(be,7);check(be.dryingTicks()==12352,"clear weather resumes retained progress indoors");
        for(var direction:Direction.values())if(direction!=Direction.UP)level.setBlockAndUpdate(POS.relative(direction),Blocks.AIR.defaultBlockState());
        check(((net.minecraft.world.level.block.SimpleWaterloggedBlock)ModBlocks.HANGING_SAUSAGE.get()).placeLiquid(level,POS,be.getBlockState(),Fluids.WATER.getSource(false)),"water bucket can waterlog existing sausage");
        ticks(be,100);check(be.dryingTicks()==12352,"waterlogged interval pauses without resetting");
        ((net.minecraft.world.level.block.SimpleWaterloggedBlock)ModBlocks.HANGING_SAUSAGE.get()).pickupBlock(null,level,POS,be.getBlockState());ticks(be,8);check(be.dryingTicks()==12360,"water removal resumes exact stored progress");
        int before=be.dryingTicks();level.setDayTime(level.getDayTime()+240000);check(be.dryingTicks()==before,"time command jump alone cannot add progress");ticks(be,1);check(be.dryingTicks()==before+1,"after time jump only one actual tick is credited");
        level.setDayTime(((level.getDayTime()/24000)+1)*24000);ticks(be,1);check(be.dryingTicks()==before+2,"sleep-style jump to next morning cannot finish drying");
        level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());log("WEATHER WATER STAGES SUCCESS");
    }
    static void removal(MinecraftServer server){
        var level=server.overworld();weather(level,false,false);var p=(net.minecraft.server.level.ServerPlayer)actor(level);p.setPos(16.5,300,18.5);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        for(int progress:new int[]{0,17001,40001}){
            clean(level);var be=fresh(level,POS);ticks(be,progress);
            check(p.gameMode.destroyBlock(POS),"survival player can break unfinished sausage");
            check(drops(level,BOX,ModItems.RAW_CANTONESE_SAUSAGE.get())==1&&drops(level,BOX,ModItems.CANTONESE_SAUSAGE.get())==0,"unfinished break returns one raw, no intermediate, progress="+progress);
            var drop=level.getEntitiesOfClass(ItemEntity.class,BOX).stream().filter(e->e.getItem().is(ModItems.RAW_CANTONESE_SAUSAGE.get())).findFirst().orElseThrow().getItem().copy();
            check(!drop.has(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA),"drop carries no drying progress");clean(level);p.setItemInHand(InteractionHand.MAIN_HAND,drop);
            p.getMainHandItem().useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(16.5,301,16.5),Direction.DOWN,POS.above(),false)));
            check(p.getMainHandItem().isEmpty()&&((HangingCantoneseSausageBlockEntity)level.getBlockEntity(POS)).dryingTicks()==0,"re-hanging returned raw starts from zero");
        }
        clean(level);var be=fresh(level,POS);ticks(be,48000);check(p.gameMode.destroyBlock(POS),"survival player breaks mature sausage");check(drops(level,BOX,ModItems.CANTONESE_SAUSAGE.get())==1&&drops(level,BOX,ModItems.RAW_CANTONESE_SAUSAGE.get())==0,"mature break yields exactly one cooked, no raw");
        clean(level);be=fresh(level,POS);ticks(be,48000);fill(p);
        var state=be.getBlockState();state.useWithoutItem(level,p, new BlockHitResult(Vec3.atCenterOf(POS),Direction.NORTH,POS,false));
        state.useWithoutItem(level,p, new BlockHitResult(Vec3.atCenterOf(POS),Direction.NORTH,POS,false));
        check(!level.getBlockState(POS).is(ModBlocks.HANGING_SAUSAGE.get())&&drops(level,BOX,ModItems.CANTONESE_SAUSAGE.get())==1&&drops(level,BOX,ModItems.RAW_CANTONESE_SAUSAGE.get())==0,"full inventory right-click harvest drops one finished item; repeated stale interaction cannot duplicate");
        clean(level);be=fresh(level,POS);ticks(be,150);level.destroyBlock(POS.above(),false);check(!level.getBlockState(POS).is(ModBlocks.HANGING_SAUSAGE.get())&&drops(level,BOX,ModItems.RAW_CANTONESE_SAUSAGE.get())==1,"removing overhead support safely drops one raw");clean(level);log("REMOVAL SUCCESS");
    }
    static void persistence(MinecraftServer server){
        var level=server.overworld();var be=fresh(level,POS);ticks(be,40001);
        var tag=be.saveWithFullMetadata(level.registryAccess());var restored=(HangingCantoneseSausageBlockEntity)BlockEntity.loadStatic(POS,be.getBlockState(),tag,level.registryAccess());
        check(restored.dryingTicks()==40001,"NBT integer preserves progress above signed short range, not just AGE");
        level.removeBlockEntity(POS);level.setBlockEntity(restored);weather(level,true,false);ticks(restored,13);check(restored.dryingTicks()==40001&&age(restored)==2,"restored stage and exact intra-stage progress pause in rain");weather(level,false,false);ticks(restored,7998);check(age(restored)==2,"restored 47999 is not mature");ticks(restored,1);check(age(restored)==3,"restored exact remaining tick completes");
        // Only targeted shared-registry regression: oil press and crock can still be created/saved.
        level.setBlockAndUpdate(POS,ModBlocks.OIL_PRESS.get().defaultBlockState());check(level.getBlockEntity(POS) instanceof dev.cfood.cantonesedelight.block.entity.ManualOilPressBlockEntity,"existing oil press BE registration intact");
        level.setBlockAndUpdate(POS,ModBlocks.CROCK.get().defaultBlockState());check(level.getBlockEntity(POS) instanceof dev.cfood.cantonesedelight.block.entity.FermentationCrockBlockEntity,"existing crock BE registration intact");level.setBlockAndUpdate(POS,Blocks.AIR.defaultBlockState());
    }
    static BlockPos fixture(int i){return new BlockPos(80+3*i,300,80);}
    static void saveFixtures(MinecraftServer server){
        var level=server.overworld();weather(level,false,false);var active=fresh(level,fixture(0));ticks(active,40001);var wet=fresh(level,fixture(1));ticks(wet,17007);level.setBlockAndUpdate(fixture(1),wet.getBlockState().setValue(HangingCantoneseSausageBlock.WATERLOGGED,true));var ready=fresh(level,fixture(2));ticks(ready,48000);weather(level,true,false);
    }
    static void reload(MinecraftServer server,String platform){
        var level=server.overworld();var active=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(fixture(0));var wet=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(fixture(1));var ready=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(fixture(2));
        check(active!=null&&active.dryingTicks()==40001&&age(active)==2,"real JVM restart restores exact 40001 / AGE 2 before first tick");check(wet!=null&&wet.dryingTicks()==17007&&age(wet)==1&&wet.getBlockState().getValue(HangingCantoneseSausageBlock.WATERLOGGED),"real restart preserves water and within-stage progress");check(ready!=null&&ready.dryingTicks()==48000&&age(ready)==3,"mature persists indefinitely across server restart");
        weather(level,true,false);ticks(active,100);check(active.dryingTicks()==40001,"restart while raining adds no offline or loaded credit");weather(level,false,false);ticks(active,7998);check(active.dryingTicks()==47999&&age(active)==2,"restart preserves all remaining tick boundaries");ticks(active,1);check(age(active)==3,"restarted batch matures only after exactly 7999 effective ticks");ticks(wet,100);check(wet.dryingTicks()==17007,"water remains paused after restart");log("DISK RESTART SUCCESS platform="+platform);
    }
    static void actualUnload(MinecraftServer server,String platform){
        var level=server.overworld();weather(level,false,false);level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);var initial=fresh(level,REMOTE);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,baseline;HangingCantoneseSausageBlockEntity observed=initial;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;
                if(phase==0&&elapsed>=30&&observed.dryingTicks()>0){check(true,"actual normal BE ticking advances drying");level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);phase=1;elapsed=0;}
                else if(phase==0&&elapsed>1200)throw new IllegalStateException("drying fixture did not tick");
                else if(phase==1){if(level.getChunkSource().getChunkNow(REMOTE.getX()>>4,REMOTE.getZ()>>4)==null){baseline=observed.dryingTicks();phase=2;elapsed=0;}else if(elapsed>1200)throw new IllegalStateException("drying fixture did not unload");}
                else if(phase==2&&elapsed>=40){check(observed.dryingTicks()==baseline,"actual unloaded chunk credits no progress during forty server ticks");level.setDayTime(level.getDayTime()+2400000);level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,true);level.getChunk(REMOTE);observed=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(REMOTE);check(observed.dryingTicks()==baseline,"disk chunk reload retains exact progress without world-time catch-up");phase=3;elapsed=0;}
                else if(phase==3&&elapsed>=30){check(observed.dryingTicks()>baseline&&observed.dryingTicks()-baseline<=30,"chunk reload resumes only actual effective ticks");level.setChunkForced(REMOTE.getX()>>4,REMOTE.getZ()>>4,false);saveFixtures(server);tickets(level,false);pending=false;Gate1Audit.passed=true;log("SERVER AUDIT SUCCESS platform="+platform);server.halt(false);}
            }catch(Throwable failure){fail(server,platform,failure);}}
        });
    }
    static void clientServer(MinecraftServer server,String platform){
        var level=server.overworld();weather(level,true,false);
        for(int x=13;x<=21;x++)for(int z=13;z<=21;z++)level.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
        for(int i=0;i<4;i++){var pos=POS.offset(i*2,0,0);var be=fresh(level,pos);seed(be,i==3?48000:i*16000+1);level.setBlockAndUpdate(pos,be.getBlockState().setValue(HangingCantoneseSausageBlock.AGE,i));}
        level.setBlockAndUpdate(POS.offset(0,0,3),Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(POS.offset(0,1,3),Blocks.OAK_PLANKS.defaultBlockState());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed,phase;boolean joined,verified;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;var players=server.getPlayerList().getPlayers();
                if(!joined&&!players.isEmpty()){joined=true;var p=players.getFirst();p.teleportTo(17.5,300,21.5);p.getInventory().clearContent();p.getInventory().setItem(0,stack("raw_cantonese_sausage",2));p.inventoryMenu.broadcastChanges();log("CLIENT PLAYER READY platform="+platform);}
                if(joined&&!players.isEmpty()){
                    var p=players.getFirst();var pos=POS.offset(0,0,3);
                    if(phase==0&&level.getBlockState(pos).is(ModBlocks.HANGING_SAUSAGE.get())){var be=(HangingCantoneseSausageBlockEntity)level.getBlockEntity(pos);check(inventoryCount(p,ModItems.RAW_CANTONESE_SAUSAGE.get())==1&&be.dryingTicks()==0,"real network item placement consumes exactly one and begins at zero");seed(be,47999);weather(level,false,false);phase=1;}
                    if(phase==1&&level.getBlockState(pos).isAir()){
                        var drops=level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(3),e->e.getItem().is(ModItems.CANTONESE_SAUSAGE.get()));
                        check(drops.size()==1&&drops.getFirst().getItem().getCount()==1,"actual network harvest spawns exactly one finished item");
                        var drop=drops.getFirst();double x=drop.getX(),z=drop.getZ();
                        // Test-only positioning beside the beam. Account for vanilla randomized drop motion.
                        if(x>15.7&&x<17.3&&z>18.7&&z<20.3)x=x<16.5?15.65:17.35;
                        p.teleportTo(x,300,z);phase=2;
                    }
                    if(phase==2&&inventoryCount(p,ModItems.CANTONESE_SAUSAGE.get())==1){check(inventoryCount(p,ModItems.RAW_CANTONESE_SAUSAGE.get())==1,"actual network mature harvest returns no extra raw");verified=true;phase=3;}
                }
                if(joined&&players.isEmpty()){check(verified,"actual client placed, observed mature stage and collected exactly one sausage");tickets(level,false);pending=false;Gate1Audit.passed=true;log("NETWORK CLIENT SERVER SUCCESS platform="+platform);server.halt(false);}else if(elapsed>3600)throw new IllegalStateException("client timeout");
            }catch(Throwable failure){fail(server,platform,failure);}}
        });log("CLIENT SERVER READY platform="+platform);
    }
}
