package dev.cfood.cantonesedelight.audit.neoforge;

import dev.cfood.cantonesedelight.audit.Gate1Audit;
import dev.cfood.cantonesedelight.audit.MachineStorageAudit;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = "cantonesedelight")
public final class Gate1NeoForge {
    @SubscribeEvent public static void gate113(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate113Quick"))dev.cfood.cantonesedelight.audit.Gate113QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent public static void gate101(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate101Quick"))dev.cfood.cantonesedelight.audit.Gate101QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent public static void beforeWorlds(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){if(Boolean.getBoolean("cantonesedelight.gate91Quick"))dev.cfood.cantonesedelight.audit.Gate91QuickAudit.run(event.getServer(),"neoforge");}
    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        MachineStorageAudit.closed=(be,stack)->{
            var level=be.getLevel();var before=be.saveCustomOnly(level.registryAccess());
            for(var side:MachineStorageAudit.SIDES){
                var view=level.getCapability(Capabilities.ItemHandler.BLOCK,be.getBlockPos(),side);
                if(view==null)continue;
                for(int i=0;i<view.getSlots();i++){
                    Gate1Audit.require(view.extractItem(i,1,true).isEmpty()&&ItemStack.matches(stack,view.insertItem(i,stack.copy(),true)),"closed machine "+side);
                }
            }
            Gate1Audit.require(before.equals(be.saveCustomOnly(level.registryAccess())),"closed views conserve slots and progress");
        };
        MachineStorageAudit.press=press->{
            var level=press.getLevel();var before=press.saveCustomOnly(level.registryAccess());
            if(!press.isProcessing()){
                var view=level.getCapability(Capabilities.ItemHandler.BLOCK,press.getBlockPos(),null);
                var beans=new ItemStack(ModItems.SOYBEAN.get(),64);
                Gate1Audit.require(view.insertItem(0,beans,true).getCount()==press.getItem(0).getCount()
                    &&view.insertItem(2,new ItemStack(ModItems.COOKING_OIL.get()),true).getCount()==1,"idle insertion capacity and output filter");
                Gate1Audit.require(before.equals(press.saveCustomOnly(level.registryAccess())),"simulation preserves input");
                return;
            }
            for(var side:MachineStorageAudit.SIDES){
                var view=level.getCapability(Capabilities.ItemHandler.BLOCK,press.getBlockPos(),side);
                Gate1Audit.require(view!=null&&view.getSlots()==4,"press slots "+side);
                Gate1Audit.require(view.extractItem(0,1,true).isEmpty()&&!view.insertItem(0,new ItemStack(ModItems.SOYBEAN.get()),true).isEmpty(),"locked press input");
                Gate1Audit.require(view.extractItem(2,2,true).getCount()==2&&before.equals(press.saveCustomOnly(level.registryAccess())),"simulation preserves exact press state");
            }
            var view=level.getCapability(Capabilities.ItemHandler.BLOCK,press.getBlockPos(),null);
            Gate1Audit.require(view.extractItem(2,1,false).getCount()==1,"committed extraction");
        };
        if(Boolean.getBoolean("cantonesedelight.gate140Audit")){
            var pool=net.minecraft.world.level.storage.loot.LootPool.lootPool()
                .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(net.minecraft.world.item.Items.COD))
                .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(net.minecraft.world.item.Items.SALMON)).build();
            var table=net.minecraft.world.level.storage.loot.LootTable.lootTable().build();table.addPool(pool);pool.freeze();
            var original=dev.cfood.cantonesedelight.world.FishingCandidates.entries(pool);
            var load=new net.neoforged.neoforge.event.LootTableLoadEvent(event.getServer().registryAccess(),net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH.location(),table);
            for(int i=0;i<2;i++)dev.cfood.cantonesedelight.neoforge.FishingLootEvents.load(load);
            Gate1Audit.require(load.getTable()==table&&dev.cfood.cantonesedelight.world.FishingCandidates.entries(pool)==original,"frozen fish pool retained across repeated callbacks");
        }
        Gate1Audit.run(event.getServer(), "neoforge");
    }
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        if (Boolean.getBoolean("cantonesedelight.auditStop")) Gate1Audit.exitAfterServerThread();
    }
}
