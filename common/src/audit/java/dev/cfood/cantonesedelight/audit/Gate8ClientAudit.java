package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.RoastingOvenScreen;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.phys.*;

/** Real client/server packets, screen, icons and three synchronized arrows. Audit builds only. */
public final class Gate8ClientAudit {
    static int phase,total,elapsed;static boolean seen;
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException("GATE8 CLIENT: "+message);}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate8-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    static void open(Minecraft mc,int hotbar){mc.player.getInventory().selected=hotbar;mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(16.5,300.4,17),Direction.SOUTH,Gate8Audit.POS,false));}
    public static void tick(Minecraft mc,String platform){try{
        total++;elapsed++;if(total>4400)throw new IllegalStateException("client timeout phase="+phase);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            for(var state:ModBlocks.ROASTING_OVEN.get().getStateDefinition().getPossibleStates()){var m=mc.getBlockRenderer().getBlockModel(state);check(m!=mc.getModelManager().getMissingModel()&&!m.getParticleIcon().contents().name().getPath().equals("missingno"),"all facing/lit models bake");}
            for(var item:java.util.List.of(ModItems.ROAST_GOOSE,ModItems.ROAST_CHICKEN,ModItems.CRISPY_ROAST_PORK,ModItems.CHAR_SIU,ModItems.ROASTING_OVEN)){var m=mc.getItemRenderer().getModel(new net.minecraft.world.item.ItemStack(item.get()),null,null,0);check(m!=mc.getModelManager().getMissingModel(),"new item model bakes");}
            check(net.minecraft.client.resources.language.I18n.exists("gui.cantonesedelight.roasting_oven.input"),"GUI localization loads");
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25593);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 8",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.player.getY()>299&&mc.player.getInventory().getItem(9).is(ModItems.RAW_ROAST_GOOSE.get())&&elapsed>20){
            mc.player.setYRot(180);mc.player.setXRot(25);open(mc,0);phase=20;elapsed=0;
        }else if(phase==20&&mc.screen instanceof RoastingOvenScreen&&mc.player.containerMenu instanceof RoastingOvenMenu m&&elapsed>10){
            check(mc.player.getMainHandItem().is(ModItems.RAW_ROAST_GOOSE.get())&&mc.player.getMainHandItem().getCount()==2&&m.getSlot(0).getItem().isEmpty(),"held raw blank opens GUI without direct world insertion");mc.player.closeContainer();open(mc,1);phase=21;elapsed=0;
        }else if(phase==21&&mc.screen instanceof RoastingOvenScreen&&mc.player.containerMenu instanceof RoastingOvenMenu m&&elapsed>10){
            check(mc.player.getMainHandItem().is(net.minecraft.world.item.Items.COAL)&&mc.player.getMainHandItem().getCount()==2&&m.getSlot(6).getItem().isEmpty(),"held fuel opens GUI without direct world insertion");mc.player.closeContainer();open(mc,2);phase=2;elapsed=0;
        }else if(phase==2&&mc.screen instanceof RoastingOvenScreen&&mc.player.containerMenu instanceof RoastingOvenMenu m&&elapsed>10){
            check(mc.player.getMainHandItem().isEmpty(),"empty hand also opens GUI");mc.getToasts().clear();check(m.slots.size()==43,"seven machine plus36 player slots");for(int i=0;i<6;i++)check(m.getSlot(i).getMaxStackSize()==1,"single-item slots on client");check(!m.getSlot(3).mayPlace(new net.minecraft.world.item.ItemStack(ModItems.ROAST_GOOSE.get())),"outputs extraction only");shot(mc,platform,"empty");
            mc.gameMode.handleInventoryMouseClick(m.containerId,7,0,ClickType.QUICK_MOVE,mc.player);mc.gameMode.handleInventoryMouseClick(m.containerId,8,0,ClickType.QUICK_MOVE,mc.player);phase=3;elapsed=0;
        }else if(phase==3&&mc.player.containerMenu instanceof RoastingOvenMenu m&&m.progress(0)>=200){
            check(m.getSlot(0).getItem().getCount()==1&&mc.player.getInventory().getItem(9).getCount()==4,"network shift inserted exactly one blank");mc.gameMode.handleInventoryMouseClick(m.containerId,7,0,ClickType.QUICK_MOVE,mc.player);phase=4;elapsed=0;
        }else if(phase==4&&mc.player.containerMenu instanceof RoastingOvenMenu m&&m.progress(1)>=100){mc.gameMode.handleInventoryMouseClick(m.containerId,7,0,ClickType.QUICK_MOVE,mc.player);phase=5;elapsed=0;
        }else if(phase==5&&mc.player.containerMenu instanceof RoastingOvenMenu m){
            if(!seen&&m.progress(2)>=100){check(m.progress(0)>m.progress(1)&&m.progress(1)>m.progress(2)&&m.progressPixels(2)>0&&m.fuelPixels()>0,"three independent progress arrows and shared fire sync over real network");check(mc.player.getInventory().getItem(9).getCount()==2,"three clicks moved three, not entire stack");shot(mc,platform,"three-progress");seen=true;}
            if(m.getSlot(3).hasItem()&&m.getSlot(4).hasItem()&&m.getSlot(5).hasItem()&&elapsed>20){check(seen,"partial progress observed");shot(mc,platform,"finished");for(int i=3;i<6;i++)mc.gameMode.handleInventoryMouseClick(m.containerId,i,0,ClickType.QUICK_MOVE,mc.player);phase=6;elapsed=0;}
        }else if(phase==6&&mc.player.containerMenu instanceof RoastingOvenMenu m&&elapsed>20){
            int count=0;for(var stack:mc.player.getInventory().items)if(stack.is(ModItems.ROAST_GOOSE.get()))count+=stack.getCount();check(count==3&&m.getSlot(3).getItem().isEmpty()&&m.getSlot(4).getItem().isEmpty()&&m.getSlot(5).getItem().isEmpty(),"network extraction returns three finished roasts");
            CantoneseDelight.LOGGER.info("GATE8 CLIENT NETWORK GUI SUCCESS platform={} independentArrows=true singleShift=true outputs=3",platform);mc.stop();phase=7;
        }
    }catch(Throwable f){CantoneseDelight.LOGGER.error("GATE8 CLIENT FAILED platform="+platform,f);System.exit(1);}}
}
