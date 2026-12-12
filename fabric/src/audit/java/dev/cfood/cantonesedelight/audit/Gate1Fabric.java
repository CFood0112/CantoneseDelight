package dev.cfood.cantonesedelight.audit;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.item.*;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class Gate1Fabric implements ModInitializer {
    public void onInitialize() {
        MachineStorageAudit.closed=(be,stack)->{
            var before=be.saveCustomOnly(be.getLevel().registryAccess());
            for(var side:MachineStorageAudit.SIDES){
                var view=ItemStorage.SIDED.find(be.getLevel(),be.getBlockPos(),side);
                if(view==null)continue;
                try(var tx=Transaction.openOuter()){
                    var item=ItemVariant.of(stack);
                    Gate1Audit.require(view.extract(item,1,tx)==0&&view.insert(item,1,tx)==0,"closed machine storage "+side);
                    tx.commit();
                }
            }
            Gate1Audit.require(before.equals(be.saveCustomOnly(be.getLevel().registryAccess())),"closed views conserve slots and progress");
        };
        MachineStorageAudit.press=press->{
            var before=press.saveCustomOnly(press.getLevel().registryAccess());
            var oil=ItemVariant.of(ModItems.COOKING_OIL.get());var beans=ItemVariant.of(ModItems.SOYBEAN.get());
            if(!press.isProcessing()){
                var view=ItemStorage.SIDED.find(press.getLevel(),press.getBlockPos(),null);
                try(var tx=Transaction.openOuter()){
                    int room=press.getItem(0).getMaxStackSize()-press.getItem(0).getCount();
                    Gate1Audit.require(view.insert(beans,99,tx)==room&&view.insert(oil,1,tx)==0,"idle insert honors source capacity and output filters");
                }
                Gate1Audit.require(before.equals(press.saveCustomOnly(press.getLevel().registryAccess())),"idle insertion rollback includes full inventory");
                return;
            }
            for(var side:MachineStorageAudit.SIDES){
                var view=ItemStorage.SIDED.find(press.getLevel(),press.getBlockPos(),side);
                Gate1Audit.require(view!=null,"press storage available "+side);
                try(var outer=Transaction.openOuter()){
                    try(var inner=outer.openNested()){
                        Gate1Audit.require(view.extract(beans,1,inner)==0&&view.insert(beans,1,inner)==0,"working inputs locked");
                        Gate1Audit.require(view.extract(oil,2,inner)==2,"nested extraction sees two oils");inner.commit();
                    }
                }
                Gate1Audit.require(before.equals(press.saveCustomOnly(press.getLevel().registryAccess())),"outer rollback restores exact press state "+side);
            }
            try(var tx=Transaction.openOuter()){
                var view=ItemStorage.SIDED.find(press.getLevel(),press.getBlockPos(),null);
                Gate1Audit.require(view.extract(oil,1,tx)==1,"committed extraction");tx.commit();
            }
        };
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate113Quick"))Gate113QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate101Quick"))Gate101QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTING.register(server->{if(Boolean.getBoolean("cantonesedelight.gate91Quick"))Gate91QuickAudit.run(server,"fabric");});
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Gate1Audit.run(server, "fabric"));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (Boolean.getBoolean("cantonesedelight.auditStop")) Gate1Audit.exitAfterServerThread();
        });
    }
}
