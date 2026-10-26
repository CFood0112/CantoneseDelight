package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.client.ManualOilPressScreen;
import dev.cfood.cantonesedelight.menu.ManualOilPressMenu;
import dev.cfood.cantonesedelight.registry.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.*;

/** Actual local client -> dedicated server menu packets, slots and progress; never a production entrypoint. */
public final class Gate5ClientAudit {
    private static int phase,elapsed,total;private static boolean progressSeen;
    static void require(boolean condition,String message){if(!condition)throw new IllegalStateException("GATE5 CLIENT FAIL: "+message);}
    static int count(Minecraft mc,Item item){int n=0;for(int i=0;i<mc.player.getInventory().getContainerSize();i++){var s=mc.player.getInventory().getItem(i);if(s.is(item))n+=s.getCount();}return n;}
    static void use(Minecraft mc,boolean handle){var pos=Gate5Audit.POS;var hit=new BlockHitResult(new Vec3(16.5,handle?301:300.4,handle?16.5:16.25),handle?Direction.UP:Direction.NORTH,pos,false);mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit);}
    public static void tick(Minecraft mc,String platform){
        try{total++;elapsed++;
            if(total>3600)throw new IllegalStateException("GUI network test timeout phase="+phase+" screen="+mc.screen);
            if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
            if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
                for(var state:ModBlocks.OIL_PRESS.get().getStateDefinition().getPossibleStates()){
                    var model=mc.getBlockRenderer().getBlockModel(state);require(model!=mc.getModelManager().getMissingModel()&&!model.getParticleIcon().contents().name().getPath().equals("missingno"),"oil press state models baked");
                }
                require(net.minecraft.client.resources.language.I18n.exists("block.cantonesedelight.manual_oil_press"),"machine translation present");
                String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25585);
                ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 5 UI",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
            }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.gameMode!=null&&mc.player.blockPosition().closerThan(Gate5Audit.POS,6)&&count(mc,ModItems.SOYBEAN.get())==4&&elapsed>20){
                use(mc,false);phase=2;elapsed=0;
            }else if(phase==2&&mc.screen instanceof ManualOilPressScreen&&mc.player.containerMenu instanceof ManualOilPressMenu menu&&elapsed>5){
                mc.getToasts().clear(); // Only audit screenshots: remove first-join vanilla notifications.
                require(menu.slots.size()==40,"four machine slots plus player inventory");
                mc.gameMode.handleInventoryMouseClick(menu.containerId,4,0,ClickType.QUICK_MOVE,mc.player);
                mc.gameMode.handleInventoryMouseClick(menu.containerId,5,0,ClickType.QUICK_MOVE,mc.player);phase=3;elapsed=0;
            }else if(phase==3&&mc.player.containerMenu instanceof ManualOilPressMenu menu&&menu.getSlot(0).getItem().getCount()==4&&menu.getSlot(1).getItem().getCount()==1&&elapsed>=8){
                Screenshot.grab(mc.gameDirectory,"gate5-"+platform+"-loaded.png",mc.getMainRenderTarget(),c->{});
                mc.player.closeContainer();use(mc,true);phase=4;elapsed=0;
            }else if(phase==4&&elapsed>=6&&mc.level.getBlockState(Gate5Audit.POS).is(ModBlocks.OIL_PRESS.get())&&mc.level.getBlockState(Gate5Audit.POS).getValue(ManualOilPressBlock.PROCESSING)){
                use(mc,false);phase=5;elapsed=0;
            }else if(phase==5&&mc.screen instanceof ManualOilPressScreen&&mc.player.containerMenu instanceof ManualOilPressMenu menu){
                if(menu.isProcessing()&&menu.progressPixels()>0&&menu.progressPixels()<24){
                    require(!menu.getSlot(0).mayPickup(mc.player)&&!menu.getSlot(1).mayPlace(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE)),"synchronized processing locks client inputs");
                    if(!progressSeen&&elapsed>4){Screenshot.grab(mc.gameDirectory,"gate5-"+platform+"-progress.png",mc.getMainRenderTarget(),c->{});progressSeen=true;}
                }
                if(!menu.isProcessing()&&menu.getSlot(2).getItem().getCount()==1&&menu.getSlot(3).getItem().getCount()==2&&elapsed>8){
                    require(progressSeen,"actual screen showed partial progress while processing");
                    require(!mc.level.getBlockState(Gate5Audit.POS).getValue(ManualOilPressBlock.PROCESSING),"handle state rebounded on client");
                    Screenshot.grab(mc.gameDirectory,"gate5-"+platform+"-finished.png",mc.getMainRenderTarget(),c->{});
                    mc.gameMode.handleInventoryMouseClick(menu.containerId,2,0,ClickType.QUICK_MOVE,mc.player);mc.gameMode.handleInventoryMouseClick(menu.containerId,3,0,ClickType.QUICK_MOVE,mc.player);phase=6;elapsed=0;
                }
            }else if(phase==6&&elapsed>20&&count(mc,ModItems.COOKING_OIL.get())==1&&count(mc,ModItems.SOYBEAN_MEAL.get())==2){
                require(count(mc,net.minecraft.world.item.Items.GLASS_BOTTLE)==0&&count(mc,ModItems.SOYBEAN.get())==0,"network results consumed one bottle and exactly four soybeans");
                CantoneseDelight.LOGGER.info("GATE5 CLIENT NETWORK GUI SUCCESS platform={} progress=true outputOil=1 outputMeal=2",platform);mc.stop();phase=7;
            }
        }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE5 CLIENT NETWORK GUI FAILED platform="+platform,failure);System.exit(1);}
    }
}
