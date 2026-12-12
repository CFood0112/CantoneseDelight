package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.block.*;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import java.util.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

final class SingleBlockRecoveryAudit {
    private static final BlockPos POS=Gate5Audit.POS;
    private static void check(boolean ok,String message){Gate1Audit.require(ok,"single-block recovery: "+message);}
    private static BlockEntity restore(BlockEntity original,CompoundTag broken){
        var level=original.getLevel();var lookup=level.registryAccess();
        original.loadCustomOnly(broken,lookup);
        var saved=original.saveWithFullMetadata(lookup);
        var restored=BlockEntity.loadStatic(POS,original.getBlockState(),saved,lookup);
        level.removeBlockEntity(POS);level.setBlockEntity(restored);
        return restored;
    }
    private static Map<Item,Integer> dismantle(ServerLevel level){
        var box=new AABB(POS).inflate(4);
        level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
        level.destroyBlock(POS,true);
        var drops=new HashMap<Item,Integer>();
        for(var e:level.getEntitiesOfClass(ItemEntity.class,box))drops.merge(e.getItem().getItem(),e.getItem().getCount(),Integer::sum);
        return drops;
    }
    static void run(MinecraftServer server){
        var l=server.overworld();var lookup=l.registryAccess();var player=actor(l);
        var remote=actor(server.getLevel(Level.NETHER));remote.setPos(player.getX(),player.getY(),player.getZ());
        var wok=Gate112Audit.done(l,POS,0);var broken=wok.saveCustomOnly(lookup);broken.remove("BatchParameters");
        restore(wok,broken);
        check(dismantle(l).equals(Map.of(ModItems.WOK.get(),1,item(Gate112Audit.IDS[0]),1)),"DONE without timings drops its cooked dish exactly once");

        var pot=Gate10Audit.fresh(l,POS,true);Gate10Audit.put(pot,0);Gate10Audit.water(pot,3);Gate10Audit.ticks(pot,1);
        var dict=new HashMap<Item,Integer>();dict.put(ModItems.CLAY_POT.get(),1);
        for(var st:pot.ingredients())dict.merge(st.getItem(),st.getCount(),Integer::sum);
        broken=pot.saveCustomOnly(lookup);broken.putString("Duration","400");restore(pot,broken);
        check(dismantle(l).equals(dict),"wrong duration preserves every physical clay-pot input and emits no dish or predicted bottles");

        var crock=Gate4Audit.crock(l,POS);Gate4Audit.soy(crock,player);broken=crock.saveCustomOnly(lookup);
        broken.remove("RemainingTicks");broken.remove("Result");crock=(FermentationCrockBlockEntity)restore(crock,broken);
        check(crock.stage()==FermentationCrockBlock.Stage.OPEN&&crock.waterCharge()==1,"broken seal retains poured water");
        check(dismantle(l).equals(Map.of(ModBlocks.CROCK.get().asItem(),1,ModItems.SOY_SAUCE_MASH.get(),1)),"broken seal retains mash after save/reload/break");

        for(boolean tick:new boolean[]{false,true}){
            var press=Gate5Audit.fresh(l);Gate5Audit.fillPress(press,"soybean",28,8);check(press.tryStart(player),"escrow started");
            check(!press.createMenu(1,player.getInventory(),player).stillValid(remote),"press menu rejects identical coordinates in another level");
            broken=press.saveCustomOnly(lookup);broken.remove("Processing");broken.putInt("Progress",-42);
            press=(ManualOilPressBlockEntity)restore(press,broken);
            if(tick)Gate5Audit.ticks(press,5);
            check(dismantle(l).equals(Map.of(ModBlocks.OIL_PRESS.get().asItem(),1,ModItems.SOYBEAN.get(),28,Items.GLASS_BOTTLE,8)),"escrow returns exactly once before or after recovery tick="+tick);
        }
        var tray=Gate9Audit.fresh(l,POS,3,true).getFirst();
        check(!tray.owner().createMenu(1,player.getInventory(),player).stillValid(remote),"steamer menu rejects foreign level");
        Gate9Audit.put(tray,0);Gate9Audit.charge(tray,5);Gate9Audit.ticks(tray,1);
        broken=tray.owner().saveCustomOnly(lookup);broken.getList("Layers",10).getCompound(0).remove("Reserved");restore(tray.owner(),broken);
        check(dismantle(l).equals(Map.of(ModItems.STEAMER.get(),3,Items.EGG,1,Items.POTION,1,ModItems.SALT.get(),1)),"three bodies and all actual steamer inputs survive invalid lock");

        l.setBlockAndUpdate(POS,ModBlocks.ROASTING_OVEN.get().defaultBlockState());
        var oven=(RoastingOvenBlockEntity)l.getBlockEntity(POS);
        check(!oven.createMenu(1,player.getInventory(),player).stillValid(remote),"oven menu rejects foreign level");
        oven.setItem(0,stack("raw_roast_goose",1));oven.setItem(6,new ItemStack(Items.COAL));
        for(int i=0;i<9;i++)RoastingOvenBlockEntity.tick(l,POS,oven.getBlockState(),oven);
        broken=oven.saveCustomOnly(lookup);broken.putString("Recipe0","cantonesedelight:other_roast");oven=(RoastingOvenBlockEntity)restore(oven,broken);
        RoastingOvenBlockEntity.tick(l,POS,oven.getBlockState(),oven);
        check(oven.progress(0)==1,"same duration with another recipe ID resets lane");
        check(dismantle(l).equals(Map.of(ModBlocks.ROASTING_OVEN.get().asItem(),1,item("raw_roast_goose"),1)),"unverified lane retains only raw input");
        l.setBlockAndUpdate(POS.above(),Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(POS,ModBlocks.HANGING_SAUSAGE.get().defaultBlockState().setValue(HangingCantoneseSausageBlock.AGE,2));
        var sausage=(HangingCantoneseSausageBlockEntity)l.getBlockEntity(POS);broken=sausage.saveCustomOnly(lookup);broken.remove("DryingTicks");
        sausage=(HangingCantoneseSausageBlockEntity)restore(sausage,broken);
        check(sausage.dryingTicks()==32000&&dismantle(l).equals(Map.of(ModItems.RAW_CANTONESE_SAUSAGE.get(),1)),"AGE 2 recovers its lower bound and drops one raw sausage");
        l.setBlockAndUpdate(POS.above(),Blocks.AIR.defaultBlockState());
    }
}
