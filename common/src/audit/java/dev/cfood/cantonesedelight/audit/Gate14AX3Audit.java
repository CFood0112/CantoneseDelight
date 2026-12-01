package dev.cfood.cantonesedelight.audit;
import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.world.FishingCandidates;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import static dev.cfood.cantonesedelight.audit.Gate111Audit.*;

public final class Gate14AX3Audit {
 static final BlockPos P=new BlockPos(16,300,16);
 static void check(boolean b,String m){Gate1Audit.require(b,"14AX3 "+m);}
 static void verify(MinecraftServer s,String platform){
  var l=s.overworld();l.getChunkAt(P);var p=new Gate1401Audit.Actor(l);
  var w=(WokBlockEntity)RedTeamAudit.fresh(l,ModBlocks.WOK.get());
  for(int i=0;i<17;i++){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);check(p.getMainHandItem().getCount()==(i<16?0:1),"wok admission "+i);}
  check(w.ingredients().size()==16,"wok16");p.setShiftKeyDown(true);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);w.interact(p,InteractionHand.MAIN_HAND);p.setShiftKeyDown(false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);check(w.ingredients().size()==16&&p.getMainHandItem().isEmpty(),"wok withdraw then insert");
  var t=w.saveWithFullMetadata(l.registryAccess());t.getList("Ingredients",Tag.TAG_COMPOUND).add(new ItemStack(Items.DIAMOND).save(l.registryAccess()));w=(WokBlockEntity)RedTeamAudit.load(l,t);check(w.ingredients().size()==17,"legacy wok intact");p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);check(w.ingredients().size()==17&&p.getMainHandItem().getCount()==1,"legacy refuses");p.setShiftKeyDown(true);p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);w.interact(p,InteractionHand.MAIN_HAND);check(w.ingredients().size()==16,"legacy withdraw");p.setShiftKeyDown(false);
  var c=(FermentationCrockBlockEntity)RedTeamAudit.fresh(l,ModBlocks.CROCK.get());
  for(int i=0;i<9;i++){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));c.interact(p,InteractionHand.MAIN_HAND);check(p.getMainHandItem().getCount()==(i<8?0:1),"crock admission "+i);}
  p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.WATER_BUCKET));c.interact(p,InteractionHand.MAIN_HAND);check(c.waterCharge()==1&&c.ingredients().size()==8,"water independent");t=c.saveWithFullMetadata(l.registryAccess());t.getList("Inputs",Tag.TAG_COMPOUND).add(new ItemStack(Items.POTATO).save(l.registryAccess()));c=(FermentationCrockBlockEntity)RedTeamAudit.load(l,t);check(c.ingredients().size()==9,"legacy crock intact");p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));c.interact(p,InteractionHand.MAIN_HAND);check(c.ingredients().size()==9&&p.getMainHandItem().getCount()==1,"legacy crock refuses");p.setShiftKeyDown(true);for(int i=0;i<2;i++){p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);c.interact(p,InteractionHand.MAIN_HAND);}p.setShiftKeyDown(false);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));c.interact(p,InteractionHand.MAIN_HAND);check(c.ingredients().size()==8&&p.getMainHandItem().isEmpty(),"crock recover below cap");
  Gate1401Audit.verify(s,platform); // Both unchanged full-duration formal fermentation recipes.
  Gate112Audit.eightDishes(s); // All eight production recipes, stages/timing/remainders, both orders.
  for(var d:Direction.Plane.HORIZONTAL){l.setBlockAndUpdate(P.relative(d),Blocks.AIR.defaultBlockState());l.setBlockAndUpdate(P.relative(d).below(),Blocks.STONE.defaultBlockState());}
  var first=Direction.Plane.HORIZONTAL.iterator().next();l.setBlockAndUpdate(P.relative(first).below(),Blocks.LAVA.defaultBlockState());
  for(int mode=0;mode<3;mode++){
   w=mode==0?(WokBlockEntity)RedTeamAudit.fresh(l,ModBlocks.WOK.get()):Gate112Audit.done(l,P,2);
   l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(8)).forEach(ItemEntity::discard);
   if(mode==0){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);l.destroyBlock(P,true);}
   else if(mode==1){w=Gate112Audit.cookingTwo(l,P,2);Gate2ContentAudit.fill(p);Gate111Audit.ticks(w,160);check(Gate112Audit.drops(w,Items.GLASS_BOTTLE)==Gate112Audit.GLASS[2]&&Gate112Audit.drops(w,Items.BOWL)==1,"full inventory completion remainders");}
   else{w.releaseOnRemoval();w.releaseOnRemoval();}
   var entities=l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(3));check(!entities.isEmpty(),"drop present");for(var e:entities){if(e.getItem().is(ModBlocks.WOK.get().asItem()))continue;check(e.getZ()!=P.getZ()-.5,"avoids first lava candidate");for(int i=0;i<160&&!e.isRemoved();i++)e.tick();check(!e.isRemoved(),"drop survives");}
  }
  w=Gate112Audit.prep(l,P,2);p.getInventory().clearContent();p.setShiftKeyDown(false);for(int i=0;i<14;i++){p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);}check(w.ingredients().size()==16&&p.getMainHandItem().getCount()==1,"stage1 plus stage2 total cap");
  w=(WokBlockEntity)RedTeamAudit.fresh(l,ModBlocks.WOK.get());l.getEntitiesOfClass(ItemEntity.class,new AABB(P).inflate(8)).forEach(ItemEntity::discard);for(var d:Direction.Plane.HORIZONTAL)l.setBlockAndUpdate(P.relative(d),Blocks.STONE.defaultBlockState());p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.CARROT));w.interact(p,InteractionHand.MAIN_HAND);w.releaseOnRemoval();w.releaseOnRemoval();check(Gate112Audit.drops(w,Items.CARROT)==1,"no safe candidate fallback emits once");
  var table=s.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH);var pools=((dev.cfood.cantonesedelight.mixin.LootTableAccess)table).cantonesedelight$pools();var found=FishingCandidates.findPool(table);
  if(found.isPresent()){check(FishingCandidates.contains(found.get(),ModItems.SHRIMP.get())&&FishingCandidates.contains(found.get(),ModItems.SEA_BASS.get()),"fish added");}else{check(pools.stream().anyMatch(q->FishingCandidates.contains(q,Items.STICK)),"B preserved stick");check(pools.stream().noneMatch(q->FishingCandidates.contains(q,ModItems.SHRIMP.get())||FishingCandidates.contains(q,ModItems.SEA_BASS.get())),"B no additions");}
  for(var pool:pools)CantoneseDelight.LOGGER.info("14AX3 POOL {}",FishingCandidates.entries(pool).stream().map(e->e instanceof net.minecraft.world.level.storage.loot.entries.LootItem?((dev.cfood.cantonesedelight.mixin.LootItemAccess)e).cantonesedelight$item().value().toString():e.toString()).toList());
  CantoneseDelight.LOGGER.info("14AX3 SUCCESS {}",platform);
 }
 public static void run(MinecraftServer s,String platform){Gate131Audit.pending=true;TickEvent.SERVER_POST.register(new TickEvent.Server(){int age;boolean done;public void tick(MinecraftServer current){if(current!=s||done||++age<10)return;done=true;s.reloadResources(s.getPackRepository().getSelectedIds()).whenCompleteAsync((v,error)->{try{if(error!=null)throw new RuntimeException(error);verify(s,platform);Gate1Audit.passed=true;}catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("14AX3 FAILED",e);}finally{Gate131Audit.pending=false;s.halt(false);}},s);}});}
}


