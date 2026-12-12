package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import dev.cfood.cantonesedelight.entity.GooseEntity.Behavior;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.world.GooseSpawning;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Goose-only tests. All fixtures, direct tick acceleration and tickets are audit-source-only. */
public final class Gate7Audit {
    public static boolean pending;
    public static final BlockPos POS=new BlockPos(16,300,16);
    static final AABB BOX=new AABB(POS).inflate(32);
    static void check(boolean ok,String text){Gate1Audit.require(ok,"Gate 7: "+text);}
    static void log(String text){CantoneseDelight.LOGGER.info("GATE7 {}",text);}
    static GooseEntity goose(ServerLevel level,double x,double y,double z){var g=ModEntities.GOOSE.get().create(level);g.setPos(x,y,z);level.addFreshEntity(g);return g;}
    static void clear(ServerLevel level){level.getEntitiesOfClass(GooseEntity.class,BOX).forEach(GooseEntity::discard);level.getEntitiesOfClass(ItemEntity.class,BOX).forEach(ItemEntity::discard);}
    static void tickets(ServerLevel level,boolean forced){for(int x=0;x<=3;x++)for(int z=0;z<=3;z++)level.setChunkForced(x,z,forced);}
    static void plane(ServerLevel level,int y,int max){for(int x=10;x<=max;x++)for(int z=10;z<=max;z++){level.setBlockAndUpdate(new BlockPos(x,y-1,z),Blocks.STONE.defaultBlockState());for(int dy=0;dy<4;dy++)level.setBlockAndUpdate(new BlockPos(x,y+dy,z),Blocks.AIR.defaultBlockState());}}
    public static void run(MinecraftServer server,String platform){
        var level=server.overworld();level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,server);level.setWeatherParameters(999999,0,false,false);level.setDayTime(6000);tickets(level,true);pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int warmup;boolean started;
            public void tick(MinecraftServer current){if(current!=server||started||++warmup<30)return;started=true;try{
                if(Boolean.getBoolean("cantonesedelight.gate7Reload")){reload(server,platform);finish(server,platform,"DISK RESTART SUCCESS");return;}
                clear(level);plane(level,300,48);
                if(Boolean.getBoolean("cantonesedelight.gate7FoodAudit")){foodFollowing(server,platform);return;}
                if(Boolean.getBoolean("cantonesedelight.gate7ClientServer")){clientServer(server,platform);return;}
                registry(server);states(server);breeding(server);deathLoot(server);spawning(server);water(server,platform);
            }catch(Throwable failure){fail(server,platform,failure);}}
        });
    }
    static void finish(MinecraftServer server,String platform,String result){tickets(server.overworld(),false);pending=false;Gate1Audit.passed=true;log(result+" platform="+platform);server.halt(false);}
    static void fail(MinecraftServer server,String platform,Throwable failure){tickets(server.overworld(),false);pending=false;Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("GATE7 FAILED platform="+platform,failure);server.halt(false);}
    static void registry(MinecraftServer server){
        check(BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==1,"only Goose entity registered");
        check(!Chicken.class.isAssignableFrom(GooseEntity.class)&&!TamableAnimal.class.isAssignableFrom(GooseEntity.class),"Animal implementation has no Chicken or pet inheritance");
        check(BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==76&&!BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse("cantonesedelight:goose_egg")),"76 V1 items, no edible goose egg");
        var egg = BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:goose_spawn_egg"));
        check(egg instanceof net.minecraft.world.item.SpawnEggItem spawn
            && spawn.getType(new ItemStack(egg)) == ModEntities.GOOSE.get()
            && net.minecraft.world.item.SpawnEggItem.byId(ModEntities.GOOSE.get()) == egg, "goose spawn egg resolves both ways");
        check(server.getRecipeManager().getRecipes().stream().filter(h->h.id().getNamespace().equals("cantonesedelight")).count()==58,"58 V1 recipes including goose meat");
        var g=ModEntities.GOOSE.get().create(server.overworld());check(g.getMaxHealth()==10&&g.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)==2,"ten health, two HP attack defaults");check(g.getNavigation() instanceof AmphibiousPathNavigation,"single vanilla amphibious navigator");
        for(String food:new String[]{"soybean","soybean_meal","minecraft:wheat_seeds","minecraft:pumpkin_seeds","minecraft:melon_seeds","minecraft:beetroot_seeds"})check(g.isFood(stack(food,1)),"tag accepts "+food);
        check(!g.isFood(new ItemStack(Items.DIAMOND)),"non-food rejected");
    }
    static ServerPlayer player(ServerLevel level,double x,double z){var p=(ServerPlayer)actor(level);p.setPos(x,300,z);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);level.addNewPlayer(p);return p;}
    static void remove(ServerLevel level,ServerPlayer player){level.removePlayerImmediately(player,Entity.RemovalReason.DISCARDED);}
    static void brain(GooseEntity g,int ticks){for(int i=0;i<ticks;i++){g.getSensing().tick();g.tickTerritory();}}
    static void states(MinecraftServer server){
        var level=server.overworld();clear(level);var p=player(level,18.5,16.5);var g=goose(level,16.5,300,16.5);g.tickCount=20;brain(g,1);check(g.behavior()==Behavior.WARNING,"calm adult warns about player inside three blocks before attacking");brain(g,39);check(g.behavior()==Behavior.WARNING,"no attack before warning time or closer intrusion");p.setPos(17.5,300,16.5);brain(g,1);check(g.behavior()==Behavior.ATTACK&&g.getTarget()==p,"continued close approach after forty ticks attacks");
        var unarmored=EntityType.COW.create(level);unarmored.setPos(17.5,300,16.5);level.addFreshEntity(unarmored);float health=unarmored.getHealth();check(g.doHurtTarget(unarmored)&&Math.abs(unarmored.getHealth()-(health-2))<.01,"actual attack deals two HP to unarmored target (avoids vanilla player spawn protection)");unarmored.discard();
        var gooseAdv=server.getAdvancements().get(ResourceLocation.parse("cantonesedelight:dont_provoke_goose"));check(gooseAdv!=null,"dont_provoke_goose advancement loaded");
        for(int t=0;t<65;t++)p.tick();
        check(g.doHurtTarget(p)&&p.getAdvancements().getOrStartProgress(gooseAdv).isDone(),"goose attack triggers dont_provoke_goose advancement");
        p.setPos(40,300,16.5);brain(g,1);check(g.behavior()==Behavior.CALM&&g.getTarget()==null,"distant escaping player immediately ends pursuit");
        clear(level);p.setPos(18.5,300,16.5);g=goose(level,16.5,300,16.5);g.tickCount=20;brain(g,1);p.setPos(21,300,16.5);brain(g,1);check(g.behavior()==Behavior.CALM,"backing away during warning de-escalates");
        clear(level);p.setPos(17.5,300,16.5);g=goose(level,16.5,300,16.5);var ally=goose(level,25.5,300,16.5);var far=goose(level,35.5,300,16.5);var baby=goose(level,17.5,300,18.5);baby.setAge(-24000);
        check(g.hurt(level.damageSources().playerAttack(p),1),"provocation damages adult");check(g.behavior()==Behavior.ATTACK&&ally.behavior()==Behavior.ATTACK&&far.behavior()==Behavior.CALM&&baby.behavior()==Behavior.CALM,"ten-block adult response is bounded and non-recursive; babies do not join");
        g.invulnerableTime=0;g.hurt(level.damageSources().playerAttack(p),.1F);check(g.remainingChaseTicks()==200,"repeated hits do not extend existing pursuit");brain(g,199);check(g.behavior()==Behavior.ATTACK,"pursuit lasts at most fixed two hundred ticks");brain(g,1);check(g.behavior()==Behavior.CALM&&g.getTarget()==null,"chase timeout clears target even if player stayed nearby");
        baby.tickCount=20;brain(baby,100);check(baby.behavior()==Behavior.CALM&&!baby.doHurtTarget(p),"baby never attacks nearby player");
        clear(level);p.setPos(20.5,300,16.5);g=goose(level,16.5,300,16.5);baby=goose(level,17.5,300,17.5);baby.setAge(-24000);g.tickCount=20;brain(g,1);check(g.protectingYoung()&&g.behavior()==Behavior.WARNING&&g.warningDuration()==20,"nearby baby expands warning radius and halves warning delay");p.setPos(18.5,300,16.5);brain(g,20);check(g.behavior()==Behavior.ATTACK,"protective adult attacks continued closer intruder");
        clear(level);p.setPos(19,300,16.5);var parent=ModEntities.GOOSE.get().create(level);g=parent.getBreedOffspring(level,parent);g.setPos(16.5,300,16.5);level.addFreshEntity(g);g.tickCount=20;brain(g,1);check(g.isDomestic()&&g.behavior()==Behavior.CALM&&g.warningRadius()==2&&g.warningDuration()==60,"bred adult is calmer for all players without owner binding");g.hurt(level.damageSources().playerAttack(p),1);check(g.behavior()==Behavior.ATTACK,"domestic still retaliates");
        p.setGameMode(GameType.CREATIVE);brain(g,1);check(g.behavior()==Behavior.CALM&&g.getTarget()==null,"creative player is never retained as target");p.setGameMode(GameType.SPECTATOR);g.hurt(level.damageSources().playerAttack(p),.1F);check(g.behavior()==Behavior.CALM,"spectator cannot become an attack target");p.setGameMode(GameType.SURVIVAL);
        clear(level);g=goose(level,16.5,300,16.5);p.setPos(17.5,300,16.5);p.setItemInHand(InteractionHand.MAIN_HAND,stack("soybean",1));g.tickCount=20;brain(g,50);check(g.behavior()==Behavior.CALM,"food-holder can approach an unprovoked adult for feeding");
        remove(level,p);clear(level);log("BEHAVIOR SUCCESS");
    }
    static void breeding(MinecraftServer server){
        var level=server.overworld();var p=(ServerPlayer)actor(level);clear(level);
        for(String food:new String[]{"soybean","soybean_meal","minecraft:wheat_seeds","minecraft:pumpkin_seeds","minecraft:melon_seeds","minecraft:beetroot_seeds"}){
            var a=goose(level,16.5,300,16.5);var b=goose(level,17.5,300,16.5);p.setItemInHand(InteractionHand.MAIN_HAND,stack(food,2));
            a.mobInteract(p,InteractionHand.MAIN_HAND);b.mobInteract(p,InteractionHand.MAIN_HAND);check(a.isInLove()&&b.isInLove()&&p.getMainHandItem().isEmpty()&&a.canMate(b),"vanilla love mode consumes two legal food: "+food);
            a.spawnChildFromBreeding(level,b);
            var babies=level.getEntitiesOfClass(GooseEntity.class,BOX,GooseEntity::isBaby);check(babies.size()==1&&babies.getFirst().isDomestic()&&babies.getFirst().getAge()==-24000,"vanilla breeding creates one domestic baby: "+food);
            check(a.getAge()==6000&&b.getAge()==6000&&!a.isInLove()&&!b.isInLove(),"five-minute parental cooldown and love reset");p.setItemInHand(InteractionHand.MAIN_HAND,stack(food,1));a.mobInteract(p,InteractionHand.MAIN_HAND);check(!a.isInLove()&&p.getMainHandItem().getCount()==1,"cooldown prevents immediate repeat breeding");
            var baby=babies.getFirst();baby.setAge(-1);baby.aiStep();check(!baby.isBaby()&&baby.getAge()==0&&baby.isDomestic(),"normal age tick grows baby into adult and retains domestic");
            var tag=new CompoundTag();baby.save(tag);check(tag.getBoolean("Domestic")&&!tag.contains("Owner")&&!tag.contains("OwnerUUID"),"one domestic flag, no owner data");var restored=ModEntities.GOOSE.get().create(level);restored.load(tag);check(restored.isDomestic()&&restored.getAge()==0&&restored.behavior()==Behavior.CALM,"normal NBT load retains breed state and clears transient aggression");clear(level);
        }
        log("BREEDING SUCCESS");
    }
    static void deathLoot(MinecraftServer server){
        var level=server.overworld();var p=(ServerPlayer)actor(level);
        for(boolean baby:new boolean[]{false,true})for(int i=0;i<12;i++){
            clear(level);var g=goose(level,16.5,300,16.5);if(baby)g.setAge(-24000);g.hurt(level.damageSources().playerAttack(p),100);
            int meat=drops(level,BOX,ModItems.RAW_GOOSE.get()),feathers=drops(level,BOX,Items.FEATHER);
            check(meat==(baby?0:1)&&feathers>=0&&feathers<=(baby?0:2)&&drops(level,BOX,Items.EGG)==0,"actual death loot raw="+meat+" feather="+feathers+" baby="+baby);
        }clear(level);log("DROPS SUCCESS");
    }
    static void spawning(MinecraftServer server){
        var level=server.overworld();var biomes=server.registryAccess().registryOrThrow(Registries.BIOME);int eligible=0;
        for(var holder:biomes.holders().toList()){
            var entries=holder.value().getMobSettings().getMobs(MobCategory.CREATURE).unwrap();var goose=entries.stream().filter(e->e.type==ModEntities.GOOSE.get()).toList();
            if(holder.is(GooseSpawning.BIOMES)){eligible++;check(goose.size()==1&&goose.getFirst().minCount==2&&goose.getFirst().maxCount==4&&goose.getFirst().getWeight().asInt()==6,"one append-only weight-six 2–4 spawn entry: "+holder.key().location());}
            else check(goose.isEmpty(),"no Goose spawn entry outside selected tag: "+holder.key().location());
        }
        check(eligible==8,"eight selected freshwater/shore biome types");var plains=biomes.getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS).value().getMobSettings().getMobs(MobCategory.CREATURE).unwrap();check(plains.stream().anyMatch(e->e.type==EntityType.COW)&&plains.stream().anyMatch(e->e.type==EntityType.PIG)&&plains.stream().anyMatch(e->e.type==EntityType.SHEEP)&&plains.stream().anyMatch(e->e.type==EntityType.CHICKEN),"vanilla spawn entries retained beside Goose");
        BlockPos center=null;
        outer:for(int x=256;x<=768;x+=32)for(int z=256;z<=768;z+=32){var pos=new BlockPos(x,300,z);level.getChunk(pos);if(level.getBiome(pos).is(GooseSpawning.BIOMES)&&!level.getBiome(pos).is(BiomeTags.IS_OCEAN)){center=pos;break outer;}}
        check(center!=null,"found real eligible natural biome for spawn fixture");var chunkPos=new ChunkPos(center);var start=new BlockPos(chunkPos.getMinBlockX(),300,chunkPos.getMinBlockZ());
        for(int x=-6;x<=21;x++)for(int z=-6;z<=21;z++){var p=start.offset(x,0,z);level.setBlockAndUpdate(p.below(),Blocks.GRASS_BLOCK.defaultBlockState());level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());level.setBlockAndUpdate(p.above(),Blocks.AIR.defaultBlockState());}
        check(!GooseSpawning.canSpawn(ModEntities.GOOSE.get(),level,MobSpawnType.NATURAL,start,RandomSource.create(1)),"dry land without water rejected");
        for(int x=-4;x<=19;x+=3)for(int z=-4;z<=19;z+=3)level.setBlockAndUpdate(start.offset(x,-1,z),Blocks.WATER.defaultBlockState());
        check(GooseSpawning.canSpawn(ModEntities.GOOSE.get(),level,MobSpawnType.NATURAL,start,RandomSource.create(1)),"eligible bright land beside freshwater passes registered rule");
        check(!GooseSpawning.canSpawn(ModEntities.GOOSE.get(),server.getLevel(Level.NETHER),MobSpawnType.NATURAL,start,RandomSource.create(1))&&!GooseSpawning.canSpawn(ModEntities.GOOSE.get(),server.getLevel(Level.END),MobSpawnType.NATURAL,start,RandomSource.create(1)),"Nether and End always rejected");
        var box=new AABB(start).inflate(30);int spawned=0,largest=0,rolls=0;var random=RandomSource.create(8675309);
        for(;rolls<2000&&spawned<4;rolls++){
            NaturalSpawner.spawnMobsForChunkGeneration(level,level.getBiome(start),chunkPos,random);
            var group=level.getEntitiesOfClass(GooseEntity.class,box);spawned+=group.size();largest=Math.max(largest,group.size());
            level.getEntitiesOfClass(Mob.class,box).forEach(Mob::discard);
        }
        check(spawned>=2&&largest<=4,"actual vanilla chunk-generation spawning creates small Goose groups without summon: count="+spawned+" largest="+largest+" rolls="+rolls);
        log("NATURAL SPAWN SUCCESS biome="+level.getBiome(start).unwrapKey().orElseThrow().location()+" count="+spawned+" largest="+largest+" rolls="+rolls);
    }
    static void water(MinecraftServer server,String platform){
        var level=server.overworld();clear(level);plane(level,302,30);
        for(int x=16;x<=22;x++)for(int z=14;z<=20;z++){level.setBlockAndUpdate(new BlockPos(x,298,z),Blocks.STONE.defaultBlockState());for(int y=299;y<=301;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.WATER.defaultBlockState());}
        var g=goose(level,14.5,302,16.5);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed;double minY=999;float health=g.getHealth();
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;
                if(phase==0){if(elapsed%10==1)g.getNavigation().moveTo(19.5,301.6,16.5,1.2);if(g.isInWater()){phase=1;elapsed=0;g.getNavigation().stop();log("WATER ENTERED pos="+g.position());}else if(elapsed>300)throw new IllegalStateException("did not enter water: "+g.position());}
                else if(phase==1){g.getNavigation().stop();minY=Math.min(minY,g.getY());if(elapsed>=60){check(g.isInWater()&&minY>300.5&&g.getHealth()==health&&g.getAirSupply()>200,"actual water physics floats above bottom and preserves health/air");phase=2;elapsed=0;}}
                else if(phase==2){if(elapsed%10==1)g.getNavigation().moveTo(25.5,302,16.5,1.2);if(!g.isInWater()&&g.getX()>23.3&&g.onGround()){check(true,"same amphibious navigator exits water onto shore");log("WATER NAVIGATION SUCCESS pos="+g.position());clear(level);saveFixtures(server);finish(server,platform,"SERVER AUDIT SUCCESS");}else if(elapsed>400)throw new IllegalStateException("did not leave water: "+g.position()+" path="+g.getNavigation().getPath());}
            }catch(Throwable failure){fail(server,platform,failure);}}
        });
    }
    static void foodFollowing(MinecraftServer server,String platform){
        var level=server.overworld();var p=player(level,20.5,16.5);var g=goose(level,14.5,300,16.5);
        String[] foods={"soybean","soybean_meal","minecraft:wheat_seeds","minecraft:pumpkin_seeds","minecraft:melon_seeds","minecraft:beetroot_seeds"};p.setItemInHand(InteractionHand.MAIN_HAND,stack(foods[0],1));
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int food,elapsed;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{if(++elapsed<40)return;
                check(g.behavior()==Behavior.CALM&&g.distanceToSqr(p)<25,"actual vanilla TemptGoal follows "+foods[food]);
                if(++food==foods.length){remove(level,p);clear(level);finish(server,platform,"FOOD FOLLOW SUCCESS");return;}
                g.setPos(14.5,300,16.5);g.setDeltaMovement(Vec3.ZERO);g.getNavigation().stop();p.setItemInHand(InteractionHand.MAIN_HAND,stack(foods[food],1));elapsed=0;
            }catch(Throwable failure){fail(server,platform,failure);}}
        });
    }
    static void saveFixtures(MinecraftServer server){
        var level=server.overworld();var parent=ModEntities.GOOSE.get().create(level);var domestic=parent.getBreedOffspring(level,parent);domestic.setPos(40.5,300,40.5);domestic.setAge(6000);domestic.setNoAi(true);domestic.setCustomName(Component.literal("Gate7Domestic"));level.addFreshEntity(domestic);
        var baby=parent.getBreedOffspring(level,parent);baby.setPos(43.5,300,40.5);baby.setAge(-12345);baby.setHealth(7);baby.setNoAi(true);baby.setCustomName(Component.literal("Gate7Baby"));level.addFreshEntity(baby);
        var wild=goose(level,46.5,300,40.5);wild.setNoAi(true);wild.setCustomName(Component.literal("Gate7Wild"));
        var p=(ServerPlayer)actor(level);p.setPos(41,300,40);domestic.hurt(level.damageSources().playerAttack(p),1);check(domestic.behavior()==Behavior.ATTACK,"saved domestic fixture has a transient attack target before shutdown");
    }
    static void reload(MinecraftServer server,String platform){
        var level=server.overworld();var fixtures=level.getEntitiesOfClass(GooseEntity.class,new AABB(36,296,36,50,306,46));
        check(fixtures.size()==3,"three Goose fixtures loaded from entity-region storage in new JVM");
        for(var g:fixtures){String name=g.getName().getString();check(g.behavior()==Behavior.CALM&&g.getTarget()==null,"transient warning/attack target intentionally not restored: "+name);
            if(name.equals("Gate7Domestic"))check(g.isDomestic()&&g.getAge()==6000-g.tickCount,"adult domestic flag and breeding cooldown persist, crediting only loaded age ticks");
            else if(name.equals("Gate7Baby"))check(g.isDomestic()&&g.isBaby()&&g.getAge()==-12345+g.tickCount&&g.getHealth()==7,"baby age, health and domestic persist with normal post-load growth ticks");
            else check(name.equals("Gate7Wild")&&!g.isDomestic()&&g.getAge()==0,"wild Goose remains non-domestic after restart");
        }
    }
    static void clientServer(MinecraftServer server,String platform){
        var level=server.overworld();var adult=goose(level,17.5,300,17.5);adult.setNoAi(true);adult.setCustomName(Component.literal("Gate7RenderAdult"));
        var baby=goose(level,27.5,300,17.5);baby.setAge(-24000);baby.setNoAi(true);baby.setCustomName(Component.literal("Gate7RenderBaby"));
        var domestic=adult.getBreedOffspring(level,adult);domestic.setPos(23.5,300,17.5);domestic.setNoAi(true);domestic.setCustomName(Component.literal("Gate7RenderDomestic"));level.addFreshEntity(domestic);
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int elapsed;boolean joined,warning,attack,calmed;
            public void tick(MinecraftServer current){if(current!=server||!pending)return;try{elapsed++;var players=server.getPlayerList().getPlayers();
                if(!joined&&!players.isEmpty()){joined=true;var p=players.getFirst();p.teleportTo(20.5,300,25.5);p.getInventory().clearContent();p.inventoryMenu.broadcastChanges();adult.setNoAi(false);log("CLIENT PLAYER READY platform="+platform);}
                if(joined){warning|=adult.behavior()==Behavior.WARNING;attack|=adult.behavior()==Behavior.ATTACK;calmed|=attack&&adult.behavior()==Behavior.CALM;}
                if(joined&&players.isEmpty()){check(warning&&attack&&calmed,"actual network client observed warning, attack and chase de-escalation");finish(server,platform,"NETWORK CLIENT SERVER SUCCESS");}else if(elapsed>3600)throw new IllegalStateException("Goose client timed out");
            }catch(Throwable failure){fail(server,platform,failure);}}
        });log("CLIENT SERVER READY platform="+platform);
    }
}
