package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.SteamerScreen;
import dev.cfood.cantonesedelight.menu.SteamerMenu;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

/** Actual network GUI lifecycle, arbitrary item entry, paused locks and three independent recipe arrows. */
public final class Gate9ClientAudit {
    static int phase,elapsed,total,heatSamples;static boolean heatPause,drought,arrows,attemptedLock;
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException("GATE9 CLIENT: "+message);}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate9-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    static void open(Minecraft mc,int layer){var pos=Gate9Audit.POS.above(layer);mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(16.5,300.5+layer,17),Direction.SOUTH,pos,false));elapsed=0;}
    static boolean closed(Minecraft mc){return !(mc.screen instanceof SteamerScreen)&&mc.player!=null&&!(mc.player.containerMenu instanceof SteamerMenu);}
    static void size(SteamerMenu m,int count){check(m.layerCount()==count&&m.slots.size()==7*count+1+36&&m.rootPos().equals(Gate9Audit.POS),"shared root and exact dynamic topology count="+count);}
    static int count(Minecraft mc,String id){var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id));int n=0;for(var s:mc.player.getInventory().items)if(s.is(item))n+=s.getCount();return n;}
    public static void tick(Minecraft mc,String platform){try{
        total++;elapsed++;if(total>4400)throw new IllegalStateException("timeout phase="+phase);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            for(var state:ModBlocks.STEAMER.get().getStateDefinition().getPossibleStates()){var model=mc.getBlockRenderer().getBlockModel(state);check(model!=mc.getModelManager().getMissingModel()&&!model.getParticleIcon().contents().name().getPath().equals("missingno"),"steamer world models bake");}
            for(String id:new String[]{"steamer","steamed_sea_bass","stuffed_bell_pepper","steamed_garlic_vermicelli_shrimp","steamed_egg_custard"}){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id)));var model=mc.getItemRenderer().getModel(stack,null,null,0);check(model!=mc.getModelManager().getMissingModel()&&!model.getParticleIcon().contents().name().getPath().equals("missingno"),"new item model "+id);check(stack.has(DataComponents.FOOD)!=id.equals("steamer"),"Gate9.1 approved food components");}
            for(String lang:new String[]{"en_us","zh_cn","zh_hk"}){var resource=mc.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/"+lang+".json")).orElseThrow();try(var reader=resource.openAsReader()){var json=JsonParser.parseReader(reader).getAsJsonObject();check(json.has("block.cantonesedelight.steamer"),"machine translated "+lang);for(String id:Gate9Audit.RESULTS)check(json.has("item.cantonesedelight."+id),"dish translated "+lang+id);}}
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25597);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 9",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.player.getY()>299&&mc.player.getInventory().getItem(9).is(Items.DIRT)&&elapsed>20){mc.player.setYRot(180);mc.player.setXRot(20);open(mc,0);phase=2;
        }else if(phase==2&&mc.screen instanceof SteamerScreen&&mc.player.containerMenu instanceof SteamerMenu m&&elapsed>6){size(m,1);mc.getToasts().clear();int start=m.machineSlots();for(int i=0;i<3;i++)mc.gameMode.handleInventoryMouseClick(m.containerId,start+i,0,ClickType.QUICK_MOVE,mc.player);phase=3;elapsed=0;
        }else if(phase==3&&mc.player.containerMenu instanceof SteamerMenu m&&m.water()==3600&&elapsed>6){
            check(m.getSlot(0).getItem().is(Items.DIRT)&&m.getSlot(1).getItem().is(Items.DIAMOND)&&!m.locked(0)&&m.progress(0)==0,"real wrong items allowed, no progress or lock");check(mc.player.getInventory().getItem(9).getCount()==7&&mc.player.getInventory().getItem(10).getCount()==3,"each ordinary shift click moved exactly one");shot(mc,platform,"one-layer-exploration");phase=4;
        }else if(phase==4&&closed(mc)){open(mc,1);phase=5;
        }else if(phase==5&&mc.player.containerMenu instanceof SteamerMenu m&&elapsed>4){size(m,2);shot(mc,platform,"two-layers");phase=6;
        }else if(phase==6&&closed(mc)){open(mc,1);phase=7;
        }else if(phase==7&&mc.player.containerMenu instanceof SteamerMenu m&&elapsed>4){size(m,3);shot(mc,platform,"three-layers");phase=8;
        }else if(phase==8&&closed(mc)){open(mc,0);phase=9;
        }else if(phase==9&&mc.player.containerMenu instanceof SteamerMenu m&&elapsed>4){size(m,2);phase=10;
        }else if(phase==10&&closed(mc)){open(mc,2);phase=11;
        }else if(phase==11&&mc.player.containerMenu instanceof SteamerMenu m){
            size(m,3);
            if(m.locked(0)&&m.locked(1)&&m.locked(2)){
                check(!m.getSlot(0).mayPickup(mc.player)&&!m.getSlot(7).mayPlace(new ItemStack(Items.DIRT))&&m.duration(0)==600&&m.duration(1)==800&&m.duration(2)==900,"three synchronized batch locks and independent durations");
                if(m.progress(0)==40){if(++heatSamples>=12)heatPause=true;}else heatSamples=0;
                if(m.water()==0){drought=true;check(!m.getSlot(0).mayPickup(mc.player),"dry pause remains locked");}
                if(!attemptedLock&&heatPause){mc.gameMode.handleInventoryMouseClick(m.containerId,0,0,ClickType.QUICK_MOVE,mc.player);attemptedLock=true;}
                if(!arrows&&m.progress(0)>=230){check(heatPause&&drought&&m.progressPixels(0)>m.progressPixels(1)&&m.progressPixels(1)>=m.progressPixels(2),"real heat/water pause recovered and independent arrows render");shot(mc,platform,"three-progress");arrows=true;}
            }
            if(m.getSlot(6).hasItem()&&m.getSlot(13).hasItem()&&m.getSlot(20).hasItem()){
                check(arrows&&attemptedLock,"observed paused locks and visible progress before completion");int bottles=0;for(int layer=0;layer<3;layer++)for(int slot=0;slot<6;slot++)if(m.getSlot(layer*7+slot).getItem().is(Items.GLASS_BOTTLE))bottles++;
                check(bottles==4&&m.getSlot(21).getItem().is(Items.BUCKET),"recipe bottles returned to original slots; shared bucket retained");shot(mc,platform,"three-finished");for(int i:new int[]{6,13,20})mc.gameMode.handleInventoryMouseClick(m.containerId,i,0,ClickType.QUICK_MOVE,mc.player);phase=12;elapsed=0;
            }
        }else if(phase==12&&elapsed>15){check(count(mc,"steamed_egg_custard")==1&&count(mc,"steamed_sea_bass")==1&&count(mc,"steamed_garlic_vermicelli_shrimp")==1,"three actual outputs extracted safely");CantoneseDelight.LOGGER.info("GATE9 CLIENT SUCCESS platform={} layers=1/2/3 structureClose=true arbitraryInputs=true locks=true pauses=true remainders=4 outputs=3",platform);mc.stop();phase=13;}
    }catch(Throwable f){CantoneseDelight.LOGGER.error("GATE9 CLIENT FAILED platform="+platform,f);System.exit(1);}}
}
