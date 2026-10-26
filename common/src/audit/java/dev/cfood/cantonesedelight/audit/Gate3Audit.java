package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.*;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.world.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2Audit.*;

/** Disposable normal-world tests. No production content or test loot is registered here. */
public final class Gate3Audit {
    static DelightCropBlock crop(CropKind kind){return (DelightCropBlock)ModBlocks.crop(kind.id).get();}
    static int countDrops(ServerLevel level,BlockPos pos,Item item){return Gate2ContentAudit.drops(level,new AABB(pos).inflate(3),item);}
    static void cleanDrops(ServerLevel level,BlockPos pos){level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(3)).forEach(ItemEntity::discard);}
    static Item item(String path){return BuiltInRegistries.ITEM.get(NaturalAcquisition.id(path));}
    static void log(String message){CantoneseDelight.LOGGER.info("GATE3 {}",message);}
    static BlockPos savedPos(int index){return new BlockPos(32+index*3,300,32);}
    public static void run(MinecraftServer server,String platform)throws Exception{
        var level=server.overworld();level.setDayTime(1000);level.setWeatherParameters(6000,0,false,false);
        // NeoForge's vanilla crop hook refuses growth when neighboring chunks are not loaded.
        for(int x=0;x<=2;x++)for(int z=0;z<=2;z++)level.getChunk(x,z);
        for(CropKind kind:CropKind.values()){
            var tag=TagKey.create(Registries.BIOME,NaturalAcquisition.id("has_"+kind.wildId));
            var key=ResourceKey.create(Registries.PLACED_FEATURE,NaturalAcquisition.id(kind.wildId));
            int checked=0;
            for(var biome:level.registryAccess().registryOrThrow(Registries.BIOME).holders().toList()){
                boolean present=biome.value().getGenerationSettings().features().stream().flatMap(HolderSet::stream).anyMatch(h->h.is(key));
                if(present!=biome.is(tag))throw new IllegalStateException("GATE3 biome injection mismatch: "+kind.wildId+" / "+biome.key().location());
                checked++;
            }
            check(checked>0,"biome feature injection matches opt-in tag across "+checked+" biomes: "+kind.wildId);
        }
        if(Boolean.getBoolean("cantonesedelight.gate3Reload")){
            for(int i=0;i<CropKind.values().length;i++){
                CropKind kind=CropKind.values()[i];BlockState state=level.getBlockState(savedPos(i));
                check(state.is(crop(kind))&&crop(kind).getAge(state)==i+1,"disk reload preserved "+kind.id+" AGE "+(i+1));
            }
            log("DISK RELOAD SUCCESS platform="+platform);return;
        }
        check(BuiltInRegistries.BLOCK.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==14,"six crop, six wild blocks and two approved machines registered");
        check(BuiltInRegistries.ITEM.keySet().stream().filter(k->k.getNamespace().equals("cantonesedelight")).count()==44,"42 independent items plus two machines; no seeds, pineapple crop or fish entities");
        for(CropKind kind:CropKind.values())testCrop(level,kind);
        waterPause(level);
        testTrades(level);
        testFishing(server);
        // Gate 2 remains valid after produce becomes plantable.
        Gate2Audit.run(server,platform);
        naturalWorldgen(level);
        villageWorldgen(level);
        for(int i=0;i<CropKind.values().length;i++){
            var pos=savedPos(i);level.setBlockAndUpdate(pos.below(),Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7));
            level.setBlockAndUpdate(pos,crop(CropKind.values()[i]).getStateForAge(i+1));
        }
        log("CONTENT AUDIT SUCCESS platform="+platform+"; saved six reload fixtures");
    }
    static void testCrop(ServerLevel level,CropKind kind){
        var pos=new BlockPos(16,300,16);var block=crop(kind);var player=Gate2ContentAudit.actor(level);
        var box=new AABB(pos).inflate(3);var old=level.getBlockState(pos);var soil=level.getBlockState(pos.below());
        try{
            level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(),Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,7));
            player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item(kind.id),3));
            var hit=new BlockHitResult(Vec3.atCenterOf(pos.below()),Direction.UP,pos.below(),false);
            var planted=item(kind.id).useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
            if(!level.getBlockState(pos).is(block))log("PLANT FIXTURE diagnostic result="+planted+" state="+level.getBlockState(pos)+" below="+level.getBlockState(pos.below())+" above="+level.getBlockState(pos.above())+" sky="+level.canSeeSky(pos)+" light="+level.getRawBrightness(pos,0));
            check(level.getBlockState(pos).is(block)&&block.getAge(level.getBlockState(pos))==0&&player.getMainHandItem().getCount()==2,"real produce planting consumes one, no separate seeds: "+kind.id);
            var random=RandomSource.create(42);
            for(int i=0;i<3000&&!block.isMaxAge(level.getBlockState(pos));i++)block.randomTick(level.getBlockState(pos),level,pos,random);
            check(block.isMaxAge(level.getBlockState(pos)),"natural random ticks reach maturity: "+kind.id);
            level.destroyBlock(pos,true);check(level.getBlockState(pos).isAir()&&countDrops(level,pos,item(kind.id))>=2,"mature whole-plant break returns replantable produce: "+kind.id);cleanDrops(level,pos);
            level.setBlockAndUpdate(pos,block.getStateForAge(0));var bone=new ItemStack(Items.BONE_MEAL,8);
            for(int i=0;i<8&&!block.isMaxAge(level.getBlockState(pos));i++)check(BoneMealItem.growCrop(bone,level,pos),"bone meal accepted: "+kind.id);
            check(block.isMaxAge(level.getBlockState(pos))&&bone.getCount()<8,"bone meal reaches maturity: "+kind.id);
            var encoded=NbtUtils.writeBlockState(block.getStateForAge(5));
            check(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(),encoded).equals(block.getStateForAge(5)),"AGE blockstate NBT round trip: "+kind.id);
            if(kind==CropKind.SOYBEAN){
                for(int age:List.of(3,4)){
                    level.setBlockAndUpdate(pos,block.getStateForAge(age));level.destroyBlock(pos,true);
                    check(level.getBlockState(pos).isAir()&&countDrops(level,pos,item("bean_sprouts"))==1&&countDrops(level,pos,item("soybean"))==0,"soybean AGE "+age+" yields sprouts and removes plant");cleanDrops(level,pos);
                }
            }
            ItemStack knife=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("farmersdelight:iron_knife")));
            player.setItemInHand(InteractionHand.MAIN_HAND,knife);
            hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
            level.setBlockAndUpdate(pos,block.getStateForAge(7));
            if(kind==CropKind.SCALLION||kind==CropKind.WATER_SPINACH){
                player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
                level.getBlockState(pos).useItemOn(player.getMainHandItem(),level,player,InteractionHand.MAIN_HAND,hit);
                level.getBlockState(pos).useWithoutItem(level,player,hit);
                check(block.getAge(level.getBlockState(pos))==7&&countDrops(level,pos,item(kind.id))==0,"non-knife and bare-hand action cannot cut "+kind.id);
                player.setItemInHand(InteractionHand.MAIN_HAND,knife);
            }
            var result=level.getBlockState(pos).useItemOn(knife,level,player,InteractionHand.MAIN_HAND,hit);
            if(kind==CropKind.BELL_PEPPER){
                check(!result.consumesAction()&&block.getAge(level.getBlockState(pos))==7&&countDrops(level,pos,item(kind.id))==0,"knife does not pick pepper");
                for(Item held:List.of(Items.STICK,knife.getItem(),Items.BONE_MEAL)){
                    player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(held,2));
                    level.getBlockState(pos).useItemOn(player.getMainHandItem(),level,player,InteractionHand.MAIN_HAND,hit);
                    // Also exercise the default handler directly: a held main-hand item must still reject it.
                    level.getBlockState(pos).useWithoutItem(level,player,hit);
                    check(block.getAge(level.getBlockState(pos))==7&&countDrops(level,pos,item(kind.id))==0&&player.getMainHandItem().getCount()==2,
                        "held item cannot pick pepper: "+BuiltInRegistries.ITEM.getKey(held));
                }
                for(int cycle=0;cycle<2;cycle++){
                    while(!block.isMaxAge(level.getBlockState(pos)))block.performBonemeal(level,random,pos,level.getBlockState(pos));
                    player.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                    level.getBlockState(pos).useItemOn(ItemStack.EMPTY,level,player,InteractionHand.MAIN_HAND,hit);
                    level.getBlockState(pos).useWithoutItem(level,player,hit);
                    check(countDrops(level,pos,item(kind.id))==2&&level.getBlockState(pos).is(block)&&block.getAge(level.getBlockState(pos))==4,"empty-hand pepper picks two and retains AGE 4, cycle="+cycle);
                    level.getBlockState(pos).useWithoutItem(level,player,hit);
                    check(countDrops(level,pos,item(kind.id))==2,"repeat empty click cannot duplicate pepper");cleanDrops(level,pos);
                }
            }else if(kind==CropKind.SCALLION||kind==CropKind.WATER_SPINACH){
                check(level.getBlockState(pos).is(block)&&block.getAge(level.getBlockState(pos))==3&&countDrops(level,pos,item(kind.id))==2,"knife harvest retains "+kind.id+" at AGE 3");
                check(knife.getCount()==1&&knife.getDamageValue()==1,"knife consumes exactly one durability for "+kind.id);
                level.getBlockState(pos).useItemOn(knife,level,player,InteractionHand.MAIN_HAND,hit);
                check(countDrops(level,pos,item(kind.id))==2,"repeat click cannot harvest immature crop: "+kind.id);cleanDrops(level,pos);
                while(!block.isMaxAge(level.getBlockState(pos)))block.performBonemeal(level,random,pos,level.getBlockState(pos));
                level.getBlockState(pos).useItemOn(knife,level,player,InteractionHand.MAIN_HAND,hit);
                check(countDrops(level,pos,item(kind.id))==2&&knife.getDamageValue()==2,"second knife harvest after regrowth: "+kind.id);
            }else check(!result.consumesAction()&&block.getAge(level.getBlockState(pos))==7&&countDrops(level,pos,item(kind.id))==0,"no knife root-preserving harvest for "+kind.id);
        }finally{level.setBlockAndUpdate(pos,old);level.setBlockAndUpdate(pos.below(),soil);cleanDrops(level,pos);}
    }
    static void waterPause(ServerLevel level){
        var pos=new BlockPos(16,300,16);var water=pos.offset(4,-1,0);var block=crop(CropKind.WATER_SPINACH);
        var old=level.getBlockState(pos);var soil=level.getBlockState(pos.below());var oldWater=level.getBlockState(water);
        try{
            level.setBlockAndUpdate(pos.below(),Blocks.FARMLAND.defaultBlockState());level.setBlockAndUpdate(pos,block.getStateForAge(2));
            check(!DelightCropBlock.hasWater(level,pos),"dry spinach setup has no water");
            for(int i=0;i<1000;i++)block.randomTick(level.getBlockState(pos),level,pos,RandomSource.create(i));
            var bone=new ItemStack(Items.BONE_MEAL,3);
            check(!BoneMealItem.growCrop(bone,level,pos)&&bone.getCount()==3&&block.getAge(level.getBlockState(pos))==2,"dry spinach pauses natural growth and rejects bone meal without consuming it");
            level.setBlockAndUpdate(pos.below(),Blocks.DIRT.defaultBlockState());
            check(level.getBlockState(pos).is(block)&&level.getBlockState(pos).canSurvive(level,pos),"dry farmland becoming dirt does not pop spinach");
            level.setBlockAndUpdate(water,Blocks.WATER.defaultBlockState());
            check(DelightCropBlock.hasWater(level,pos)&&BoneMealItem.growCrop(bone,level,pos)&&block.getAge(level.getBlockState(pos))>2,"water at radius four resumes existing spinach");
            for(int i=0;i<3000&&!block.isMaxAge(level.getBlockState(pos));i++)block.randomTick(level.getBlockState(pos),level,pos,RandomSource.create(i));
            check(block.isMaxAge(level.getBlockState(pos)),"restored water resumes natural growth even after farmland became dirt");
            level.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());var player=Gate2ContentAudit.actor(level);player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item("water_spinach"),2));
            item("water_spinach").useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos.below()),Direction.UP,pos.below(),false)));
            check(level.getBlockState(pos).isAir()&&player.getMainHandItem().getCount()==2,"new spinach planting still requires farmland");
        }finally{level.setBlockAndUpdate(water,oldWater);level.setBlockAndUpdate(pos,old);level.setBlockAndUpdate(pos.below(),soil);cleanDrops(level,pos);}
    }
    static void testTrades(ServerLevel level)throws Exception{
        var promote=Villager.class.getDeclaredMethod("increaseMerchantCareer");promote.setAccessible(true);
        boolean fdObserved=false;
        for(var profession:List.of(VillagerProfession.FARMER,VillagerProfession.FISHERMAN)){
            Villager villager=new Villager(EntityType.VILLAGER,level);villager.setVillagerData(villager.getVillagerData().setProfession(profession));
            for(int rank=1;rank<=5;rank++){
                var offers=villager.getOffers();int expectedLevel=rank;
                for(var entry:AcquisitionTrades.unlocked(villager.getUUID(),profession,rank))
                    check(offers.stream().filter(o->o.getResult().is(item(entry.item()))).count()==1,"guaranteed unique trade rank "+rank+": "+entry.item());
                check(offers.stream().anyMatch(o->!BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).getNamespace().equals("cantonesedelight")),"vanilla/FD offer list retained at rank "+rank);
                var own=offers.stream().filter(o->BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).getNamespace().equals("cantonesedelight")).findFirst().orElse(offers.getFirst());
                for(int n=0;n<own.getMaxUses();n++)own.increaseUses();check(own.isOutOfStock(),"trade stock exhausted normally");
                int size=offers.size();villager.restock();check(!own.isOutOfStock()&&villager.getOffers().size()==size,"real villager restock restores stock without duplicate offers");
                CompoundTag tag=villager.saveWithoutId(new CompoundTag());var reloaded=new Villager(EntityType.VILLAGER,level);reloaded.load(tag);
                check(reloaded.getOffers().size()==size,"villager save/load preserves appended offers");
                var legacy=new net.minecraft.world.item.trading.MerchantOffers();
                reloaded.getOffers().stream().filter(o->!BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).getNamespace().equals("cantonesedelight")).forEach(legacy::add);
                if(profession==VillagerProfession.FARMER)for(var entry:AcquisitionTrades.ENTRIES)
                    if(entry.profession()==profession&&entry.level()<=rank&&!entry.item().equals("pineapple"))legacy.add(AcquisitionTrades.create(entry));
                reloaded.setOffers(legacy);
                check(reloaded.getOffers().size()==size,"legacy all-guaranteed crop offers migrate to stable limited selection without losing vanilla ones");
                check(reloaded.getOffers().stream().filter(o->BuiltInRegistries.ITEM.getKey(o.getResult().getItem()).getNamespace().equals("cantonesedelight")&&!o.getResult().is(item("pineapple"))).count()<=2,"at most two convenience crops per farmer/fisherman");
                if(rank<5){promote.invoke(villager);check(villager.getVillagerData().getLevel()==expectedLevel+1,"actual merchant promotion succeeds");}
            }
            for(int trial=0;trial<80;trial++){
                var sample=new Villager(EntityType.VILLAGER,level);sample.setVillagerData(sample.getVillagerData().setProfession(profession).setLevel(1+trial%5));
                for(var offer:sample.getOffers())if(BuiltInRegistries.ITEM.getKey(offer.getResult().getItem()).getNamespace().equals("farmersdelight")||BuiltInRegistries.ITEM.getKey(offer.getBaseCostA().getItem()).getNamespace().equals("farmersdelight"))fdObserved=true;
            }
        }
        check(fdObserved,"original FD villager offers still observed in actual random selection");Gate3CorrectionsAudit.tradeDistribution(level);log("TRADES SUCCESS");
    }
    static void testFishing(MinecraftServer server){Gate3CorrectionsAudit.fishing(server);}
    static Map<Block,List<BlockPos>> scan(LevelChunk chunk,Set<Block> targets){
        var found=new HashMap<Block,List<BlockPos>>();var sections=chunk.getSections();
        for(int index=0;index<sections.length;index++){
            var section=sections[index];if(section.hasOnlyAir()||!section.getStates().maybeHas(s->targets.contains(s.getBlock())))continue;
            int baseY=chunk.getSectionYFromSectionIndex(index)*16;
            for(int y=0;y<16;y++)for(int x=0;x<16;x++)for(int z=0;z<16;z++){
                var block=section.getBlockState(x,y,z).getBlock();if(targets.contains(block))found.computeIfAbsent(block,k->new ArrayList<>()).add(new BlockPos(chunk.getPos().getMinBlockX()+x,baseY+y,chunk.getPos().getMinBlockZ()+z));
            }
        }return found;
    }
    static void naturalWorldgen(ServerLevel level){
        for(CropKind kind:CropKind.values()){
            var tag=TagKey.create(Registries.BIOME,NaturalAcquisition.id("has_"+kind.wildId));
            var nearest=level.findClosestBiome3d(h->h.is(tag),new BlockPos(0,64,0),10000,64,64);
            check(nearest!=null,"eligible natural biome found for "+kind.wildId);
            var center=new ChunkPos(nearest.getFirst());Block target=ModBlocks.wild(kind.wildId).get();BlockPos sample=null;int generated=0;
            for(int radius=0;radius<=6&&sample==null;radius++)for(int dx=-radius;dx<=radius&&sample==null;dx++)for(int dz=-radius;dz<=radius&&sample==null;dz++){
                if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
                var chunk=level.getChunk(center.x+dx,center.z+dz);generated++;
                var positions=scan(chunk,Set.of(target)).getOrDefault(target,List.of());if(!positions.isEmpty())sample=positions.getFirst();
            }
            check(sample!=null,"wild crop placed by actual new-chunk world generation: "+kind.wildId);
            log("WILD FOUND "+kind.wildId+" pos="+sample+" biome="+level.getBiome(sample).unwrapKey().orElseThrow().location()+" generatedChunks="+generated);
            if(kind==CropKind.WATER_SPINACH)check(DelightCropBlock.hasWater(level,sample),"wild spinach generated next to actual water");
            var natural=level.getBlockState(sample);
            check(Block.getDrops(natural,level,sample,null).stream().anyMatch(s->s.is(item(kind.id))),"natural wild block resolves its own planting-produce loot: "+kind.wildId);
            // Newly generated distant chunks may not yet expose item entities in the server's tracking index.
            // Exercise the same real block's break/drop behavior in the loaded crop fixture as well.
            var fixture=new BlockPos(16,300,16);var support=fixture.below();var water=fixture.offset(1,-1,0);
            var old=level.getBlockState(fixture);var oldSoil=level.getBlockState(support);var oldWater=level.getBlockState(water);
            try{
                level.setBlockAndUpdate(support,Blocks.GRASS_BLOCK.defaultBlockState());
                if(kind==CropKind.WATER_SPINACH)level.setBlockAndUpdate(water,Blocks.WATER.defaultBlockState());
                level.setBlockAndUpdate(fixture,natural);level.destroyBlock(fixture,true);
                check(level.getBlockState(fixture).isAir()&&countDrops(level,fixture,item(kind.id))>=1,"real wild break supplies planting produce: "+kind.wildId);
            }finally{level.setBlockAndUpdate(fixture,old);level.setBlockAndUpdate(support,oldSoil);level.setBlockAndUpdate(water,oldWater);cleanDrops(level,fixture);}
        }
    }
    static void villageWorldgen(ServerLevel level){
        Set<Block> targets=new HashSet<>(List.of(ModBlocks.crop("soybean").get(),ModBlocks.crop("scallion").get(),ModBlocks.crop("garlic").get()));
        Set<Block> observed=new HashSet<>();int vanilla=0;
        for(var origin:List.of(new BlockPos(0,64,0),new BlockPos(4000,64,0),new BlockPos(0,64,4000),new BlockPos(-4000,64,0))){
            BlockPos location=level.findNearestMapStructure(StructureTags.VILLAGE,origin,64,false);check(location!=null,"naturally located village");
            level.getChunkAt(location);var structures=level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            var starts=level.structureManager().startsForStructure(new ChunkPos(location),s->structures.wrapAsHolder(s).is(StructureTags.VILLAGE));
            if(starts.isEmpty())continue;
            var bounds=starts.getFirst().getBoundingBox();var all=new HashSet<Block>(targets);all.addAll(List.of(Blocks.WHEAT,Blocks.CARROTS,Blocks.POTATOES,Blocks.BEETROOTS));
            int changed=0;
            for(int x=bounds.minX()>>4;x<=bounds.maxX()>>4;x++)for(int z=bounds.minZ()>>4;z<=bounds.maxZ()>>4;z++){
                var found=scan(level.getChunk(x,z),all);
                for(var entry:found.entrySet())if(targets.contains(entry.getKey())){observed.add(entry.getKey());changed+=entry.getValue().size();}else vanilla+=entry.getValue().size();
            }
            log("VILLAGE FOUND pos="+location+" ownCropCount="+changed+" observedKinds="+observed.size()+" remainingVanilla="+vanilla);
            if(observed.containsAll(targets))break;
        }
        check(observed.containsAll(targets)&&vanilla>0,"all three approved crops occur in natural village farmland; vanilla crops retained");
    }
}
