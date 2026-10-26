package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.block.ClayPotBlock.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import static dev.cfood.cantonesedelight.audit.Gate10Audit.*;
import static dev.cfood.cantonesedelight.audit.Gate2ContentAudit.*;

final class Gate10ClientFixture {
    static void start(MinecraftServer s,String platform){
        var l=s.overworld();var pot=fresh(l,POS,true);var rice=fresh(l,POS.offset(3,0,0),false);put(rice,2);water(rice,1);clean(l);
        for(int x=12;x<=23;x++)for(int z=12;z<=22;z++)if(!new BlockPos(x,299,z).equals(POS.below())&&!new BlockPos(x,299,z).equals(POS.offset(3,-1,0)))l.setBlockAndUpdate(new BlockPos(x,299,z),Blocks.STONE.defaultBlockState());
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int phase,elapsed,total;boolean joined,verified;public void tick(MinecraftServer current){if(current!=s||!pending)return;try{elapsed++;total++;var ps=s.getPlayerList().getPlayers();
            if(!joined&&!ps.isEmpty()){joined=true;var p=ps.getFirst();p.getInventory().clearContent();p.teleportTo(17.5,300,19);p.getInventory().setItem(0,new ItemStack(Items.CARROT,2));p.getInventory().setItem(1,new ItemStack(Items.DIAMOND));p.getInventory().setItem(2,new ItemStack(Items.WATER_BUCKET));p.getInventory().setItem(3,stack("salt",1));p.inventoryMenu.broadcastChanges();}
            if(joined&&!ps.isEmpty()){var p=ps.getFirst();if(phase==0&&pot.ingredients().size()==1&&pot.ingredients().getFirst().is(Items.CARROT)){phase=1;}
                else if(phase==1&&pot.ingredients().isEmpty()&&inventoryCount(p,Items.CARROT)==2){var fake=actor(l);for(int i=0;i<4;i++)click(pot,fake,stack(INPUTS[4][i],1));phase=2;}
                else if(phase==2&&pot.progress()>=40){l.setBlockAndUpdate(POS.below(),Blocks.STONE.defaultBlockState());phase=3;elapsed=0;}
                else if(phase==3&&elapsed>60){check(pot.stage()==Stage.PAUSED&&pot.progress()==40,"actual world-interaction heat pause");l.setBlockAndUpdate(POS.below(),Blocks.CAMPFIRE.defaultBlockState());phase=4;}
                else if(phase==4&&pot.stage()==Stage.IDLE&&inventoryCount(p,item(RESULTS[4]))==3){l.setBlockAndUpdate(rice.getBlockPos().below(),Blocks.CAMPFIRE.defaultBlockState());phase=5;}
                else if(phase==5&&rice.stage()==Stage.IDLE&&inventoryCount(p,item(RESULTS[2]))==1&&inventoryCount(p,item("crispy_rice"))==1){verified=true;}
            }
            if(joined&&ps.isEmpty()){check(verified,"actual client LIFO/water/recipe/three congee/rice then crispy complete");finish(s,platform,"CLIENT SERVER SUCCESS",null);}if(total>4200)throw new IllegalStateException("client timeout phase="+phase);
        }catch(Throwable f){finish(s,platform,"",f);}}});log("CLIENT SERVER READY platform="+platform);
    }
}
