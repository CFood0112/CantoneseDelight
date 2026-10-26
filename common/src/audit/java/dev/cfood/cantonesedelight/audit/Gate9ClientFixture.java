package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import static dev.cfood.cantonesedelight.audit.Gate9Audit.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

/** Disposable network fixture: topology changes, paused locks, then three real independently timed meals. */
final class Gate9ClientFixture {
    static void start(MinecraftServer s,String platform){
        var l=s.overworld();var root=fresh(l,POS,1,false).getFirst();clean(l);
        for(int x=12;x<=22;x++)for(int z=12;z<=22;z++)l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,total,menuAge;boolean joined;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;total++;var players=s.getPlayerList().getPlayers();
            if(!joined&&!players.isEmpty()){joined=true;var p=players.getFirst();p.getInventory().clearContent();p.teleportTo(16.5,300,20.5);p.getInventory().setItem(9,new ItemStack(Items.DIRT,8));p.getInventory().setItem(10,new ItemStack(Items.DIAMOND,4));p.getInventory().setItem(11,new ItemStack(Items.WATER_BUCKET));p.inventoryMenu.broadcastChanges();}
            if(joined&&!players.isEmpty()){
                var p=players.getFirst();var menu=p.containerMenu instanceof SteamerMenu m?m:null;
                if(menu==null)menuAge=0;else menuAge++;
                if(phase==0&&root.getItem(0).is(Items.DIRT)&&root.getItem(1).is(Items.DIAMOND)&&root.water()==3600){phase=1;elapsed=0;}
                else if(phase==1&&elapsed>40){check(!root.locked()&&root.progress()==0&&root.water()==3600,"real arbitrary wrong ingredients remain inert");l.setBlockAndUpdate(POS.above(),ModBlocks.STEAMER.get().defaultBlockState());check(!(p.containerMenu instanceof SteamerMenu),"adding second layer directly closes actual GUI");phase=2;}
                else if(phase==2&&menu!=null&&menu.layerCount()==2&&menuAge>=20){l.setBlockAndUpdate(POS.above(2),ModBlocks.STEAMER.get().defaultBlockState());check(!(p.containerMenu instanceof SteamerMenu),"adding third layer closes GUI");phase=3;menuAge=0;}
                else if(phase==3&&menu!=null&&menu.layerCount()==3&&menuAge>=20){l.destroyBlock(POS.above(2),true);check(!(p.containerMenu instanceof SteamerMenu),"removing top closes actual GUI");phase=4;menuAge=0;}
                else if(phase==4&&menu!=null&&menu.layerCount()==2&&menuAge>=20){l.setBlockAndUpdate(POS.above(2),ModBlocks.STEAMER.get().defaultBlockState());check(!(p.containerMenu instanceof SteamerMenu),"readding top closes old topology");phase=5;menuAge=0;}
                else if(phase==5&&menu!=null&&menu.layerCount()==3&&menuAge>=20){
                    var layers=SteamerBlockEntity.tower(l,POS);for(var layer:layers)for(int slot=0;slot<6;slot++){var previous=layer.removeItem(slot,1);if(!previous.isEmpty())p.getInventory().add(previous);}for(int i=0;i<3;i++)put(layers.get(i),new int[]{0,2,3}[i]);l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());phase=6;
                }else if(phase==6&&root.progress()>=40){l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());phase=7;elapsed=0;}
                else if(phase==7&&elapsed>=60){check(root.progress()==40&&root.locked(),"real GUI fixture heat pause preserves locked batch");l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());phase=8;}
                else if(phase==8&&root.progress()>=110){charge(root,0);phase=9;elapsed=0;}
                else if(phase==9&&elapsed>=60){check(root.progress()==110&&root.locked(),"real drought pause retains progress and lock");var empty=root.removeItem(7,1);if(!empty.isEmpty())p.getInventory().add(empty);root.setItem(7,new ItemStack(Items.WATER_BUCKET));phase=10;}
                else if(phase==10&&SteamerBlockEntity.tower(l,POS).stream().allMatch(b->!b.getItem(6).isEmpty())){check(root.water()>0,"three real network recipes complete with water conserved");phase=11;}
                else if(phase==11&&inventoryCount(p,item(RESULTS[0]))==1&&inventoryCount(p,item(RESULTS[2]))==1&&inventoryCount(p,item(RESULTS[3]))==1){check(root.getItem(7).is(Items.BUCKET),"shared water bucket remainder retained after real processing");phase=12;}
            }
            if(joined&&players.isEmpty()){check(phase==12,"network client completed topology, pause, triple progress and safe extraction");finish(s,platform,"NETWORK CLIENT SERVER SUCCESS",null);}if(total>4400)throw new IllegalStateException("network fixture timeout phase="+phase);
        }catch(Throwable f){finish(s,platform,"",f);}}});log("CLIENT SERVER READY platform="+platform);
    }
}
