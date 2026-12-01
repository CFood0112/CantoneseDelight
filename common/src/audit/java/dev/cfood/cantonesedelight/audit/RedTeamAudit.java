package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/** Isolated, audit-only fault injection. Never included without gate1Audit. */
public final class RedTeamAudit {
 static final BlockPos P=new BlockPos(16,300,16);
 static void log(String s){CantoneseDelight.LOGGER.info("REDTEAM "+s);}
 static BlockEntity fresh(ServerLevel l,Block b){l.setBlockAndUpdate(P,Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(P,b.defaultBlockState());return l.getBlockEntity(P);}
 static BlockEntity load(ServerLevel l,CompoundTag t){var b=BlockEntity.loadStatic(P,l.getBlockState(P),t,l.registryAccess());l.removeBlockEntity(P);l.setBlockEntity(b);return b;}
 static void verify(MinecraftServer s,String platform){
  var l=s.overworld();l.getChunkAt(P);var p=new Gate1401Audit.Actor(l);
  var b=fresh(l,ModBlocks.CLAY_POT.get());var t=b.saveWithFullMetadata(l.registryAccess());t.putString("Stage","ready");t.putInt("Servings",0);t.put("Result",new ItemStack(Items.CARROT).save(l.registryAccess()));
  var pot=(ClayPotBlockEntity)load(l,t);
  for(int i=0;i<3;i++){p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);pot.interact(p,InteractionHand.MAIN_HAND);}
  ClayPotBlockEntity.tick(l,P,pot.getBlockState(),pot);var saved=pot.saveWithFullMetadata(l.registryAccess());
  log(platform+" clay after3 stage="+pot.stage()+" servings="+pot.servings()+" saved="+saved.getInt("Servings"));
  pot=(ClayPotBlockEntity)load(l,saved);log("clay reload servings="+pot.servings());l.destroyBlock(P,true);
  b=fresh(l,ModBlocks.CROCK.get());t=b.saveWithFullMetadata(l.registryAccess());t.putString("Stage","sealed");t.putInt("RemainingTicks",1);var in=new ListTag();in.add(new ItemStack(Items.CARROT).save(l.registryAccess()));t.put("Inputs",in);
  var c=(FermentationCrockBlockEntity)load(l,t);FermentationCrockBlockEntity.tick(l,P,c.getBlockState(),c);log("crock missing result completed="+c.stage()+" inputs="+c.ingredients().size()+" result="+c.pendingResult());p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);c.interact(p,InteractionHand.MAIN_HAND);c.saveWithFullMetadata(l.registryAccess());l.destroyBlock(P,true);
  for(int variant=0;variant<3;variant++){
   b=fresh(l,ModBlocks.OIL_PRESS.get());t=b.saveWithFullMetadata(l.registryAccess());t.putBoolean("Processing",true);t.putInt("Duration",1);
   if(variant!=0){t.put("BatchSource",new ItemStack(ModItems.SOYBEAN.get(),4).save(l.registryAccess()));t.put("BatchBottle",new ItemStack(Items.GLASS_BOTTLE).save(l.registryAccess()));}
   if(variant!=1)t.put("Oil",new ItemStack(ModItems.COOKING_OIL.get()).save(l.registryAccess()));
   if(variant==2)t.putBoolean("Processing",false);
   var press=(ManualOilPressBlockEntity)load(l,t);ManualOilPressBlockEntity.tick(l,P,press.getBlockState(),press);log("oil variant="+variant+" output="+press.getItem(2)+" escrow="+press.lockedSource()+" processing="+press.isProcessing());press.saveWithFullMetadata(l.registryAccess());l.destroyBlock(P,true);
  }
  l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(8)).forEach(ItemEntity::discard);
  for(var d:Direction.Plane.HORIZONTAL){l.setBlockAndUpdate(P.relative(d),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(P.relative(d).below(),Blocks.STONE.defaultBlockState());}
  for(var hazard:new Block[]{Blocks.STONE,Blocks.CAMPFIRE,Blocks.FIRE,Blocks.LAVA}){ l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(8)).forEach(ItemEntity::discard); var first=Direction.Plane.HORIZONTAL.iterator().next();l.setBlockAndUpdate(P.relative(first).below(),hazard.defaultBlockState());
  var wok=(WokBlockEntity)fresh(l,ModBlocks.WOK.get());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));wok.interact(p,InteractionHand.MAIN_HAND);wok.releaseOnRemoval();
  for(var e:l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(4))){log("drop hazard="+hazard+" selected="+first+" pos="+e.position()+" safe other sides available");for(int i=0;i<160&&!e.isRemoved();i++)e.tick();log("drop after160 removed="+e.isRemoved()+" pos="+e.position());}
  } var table=s.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH);
  for(var pool:((dev.cfood.cantonesedelight.mixin.LootTableAccess)table).cantonesedelight$pools()){log(platform+" pool entries="+dev.cfood.cantonesedelight.world.FishingCandidates.entries(pool).stream().map(e->e instanceof net.minecraft.world.level.storage.loot.entries.LootItem?((dev.cfood.cantonesedelight.mixin.LootItemAccess)e).cantonesedelight$item().value().toString():e.toString()).toList());} try{var pool=dev.cfood.cantonesedelight.world.FishingCandidates.primaryPool(table);log(platform+" fish shrimp="+dev.cfood.cantonesedelight.world.FishingCandidates.contains(pool,ModItems.SHRIMP.get())+" bass="+dev.cfood.cantonesedelight.world.FishingCandidates.contains(pool,ModItems.SEA_BASS.get()));}catch(Exception e){log(platform+" fish no recognizable pool "+e.getMessage());}
  log(platform+" COMPLETE");
 }
 static void prepareReload(){try{var marker=java.nio.file.Path.of("redteam-reload-fish.json");if(java.nio.file.Files.exists(marker)){java.nio.file.Files.copy(marker,java.nio.file.Path.of("redteam-isolated/datapacks/redteam-fishing/data/minecraft/loot_table/gameplay/fishing/fish.json"),java.nio.file.StandardCopyOption.REPLACE_EXISTING);log("injected runtime fish fixture");}}catch(Exception e){throw new RuntimeException(e);}}
 public static void run(MinecraftServer s,String platform){Gate131Audit.pending=true;TickEvent.SERVER_POST.register(new TickEvent.Server(){int ticks;boolean done;public void tick(MinecraftServer current){if(current!=s||done||++ticks<10)return;done=true;prepareReload();s.reloadResources(s.getPackRepository().getSelectedIds()).whenCompleteAsync((unused,error)->{try{if(error!=null)throw new RuntimeException(error);log(platform+" RELOAD SUCCESS");verify(s,platform);Gate1Audit.passed=true;}catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("REDTEAM FAILED",e);}finally{Gate131Audit.pending=false;s.halt(false);}},s);}});}
}



