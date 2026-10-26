package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ClayPotBlock;
import dev.cfood.cantonesedelight.block.ClayPotBlock.Stage;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;

/** Actual right-click packets and world state; no synthetic menu or client-side settlement. */
public final class Gate10ClientAudit {
    static int phase,elapsed,total,taken;static boolean paused;
    static void check(boolean ok,String m){if(!ok)throw new IllegalStateException("GATE10 CLIENT "+m);}
    static void use(Minecraft mc,int slot,int pot){mc.player.getInventory().selected=slot;var pos=Gate10Audit.POS.offset(pot*3,0,0);mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(pos.getX()+.5,pos.getY()+.5,pos.getZ()+1),Direction.SOUTH,pos,false));elapsed=0;}
    static Stage stage(Minecraft mc,int pot){return mc.level.getBlockState(Gate10Audit.POS.offset(pot*3,0,0)).getValue(ClayPotBlock.STAGE);}
    static int count(Minecraft mc,String id){var item=BuiltInRegistries.ITEM.get(ResourceLocation.parse(id.contains(":")?id:"cantonesedelight:"+id));int n=0;for(var s:mc.player.getInventory().items)if(s.is(item))n+=s.getCount();return n;}
    static void sneak(Minecraft mc,boolean value){mc.player.setShiftKeyDown(value);mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player,value?ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY:ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate10-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    public static void tick(Minecraft mc,String platform){try{mc.options.pauseOnLostFocus=false;if(mc.level!=null&&mc.screen instanceof PauseScreen)mc.setScreen(null);elapsed++;if(++total>4200)throw new IllegalStateException("timeout phase="+phase);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            for(var state:ModBlocks.CLAY_POT.get().getStateDefinition().getPossibleStates()){var m=mc.getBlockRenderer().getBlockModel(state);check(m!=mc.getModelManager().getMissingModel()&&!m.getParticleIcon().contents().name().getPath().equals("missingno"),"five pot state models");}
            for(String id:Gate10Audit.RESULTS){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id)));check(!stack.has(DataComponents.FOOD),"Owner TBD no invented foods");var m=mc.getItemRenderer().getModel(stack,null,null,0);check(m!=mc.getModelManager().getMissingModel(),"dish model exists");}
            for(String lang:new String[]{"en_us","zh_cn","zh_hk"}){var r=mc.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/"+lang+".json")).orElseThrow();try(var reader=r.openAsReader()){var json=JsonParser.parseReader(reader).getAsJsonObject();check(json.has("block.cantonesedelight.clay_pot"),"block translation");for(String id:Gate10Audit.RESULTS)check(json.has("item.cantonesedelight."+id),"dish translated");}}
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25603);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate10",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.player.getY()>299&&count(mc,"minecraft:carrot")==2&&elapsed>20){mc.player.setYRot(180);mc.player.setXRot(20);use(mc,0,0);phase=2;
        }else if(phase==2&&elapsed>10){check(count(mc,"minecraft:carrot")==1&&!(mc.screen instanceof AbstractContainerScreen),"non-recipe carrot enters through actual world click, no GUI");use(mc,1,0);phase=3;
        }else if(phase==3&&elapsed>10){check(count(mc,"minecraft:diamond")==1,"diamond rejects without loss");sneak(mc,true);use(mc,8,0);phase=4;
        }else if(phase==4&&count(mc,"minecraft:carrot")==2&&elapsed>5){sneak(mc,false);use(mc,2,0);phase=5;
        }else if(phase==5&&count(mc,"minecraft:bucket")==1&&elapsed>5){use(mc,3,0);phase=6;
        }else if(phase==6&&stage(mc,0)==Stage.PAUSED){paused=true;shot(mc,platform,"paused");use(mc,0,0);phase=7;
        }else if(phase==7&&elapsed>10){check(count(mc,"minecraft:carrot")==2,"paused batch rejects further input");phase=8;
        }else if(phase==8&&stage(mc,0)==Stage.READY){check(paused,"observed server pause");mc.getToasts().clear();shot(mc,platform,"congee-ready");use(mc,8,0);taken=1;phase=9;
        }else if(phase==9&&count(mc,"shrimp_congee")==taken&&elapsed>10){if(taken<3){use(mc,8,0);taken++;}else{check(stage(mc,0)==Stage.IDLE,"exactly third serving empties pot");use(mc,8,0);phase=10;}}
        else if(phase==10&&elapsed>15){check(count(mc,"shrimp_congee")==3,"fourth click cannot mint congee");phase=11;}
        else if(phase==11&&stage(mc,1)==Stage.READY){use(mc,8,1);phase=12;}
        else if(phase==12&&count(mc,"cantonese_sausage_claypot_rice")==1&&stage(mc,1)==Stage.CRISPY_RICE_READY&&elapsed>10){shot(mc,platform,"crispy-ready");use(mc,8,1);phase=13;}
        else if(phase==13&&count(mc,"crispy_rice")==1&&stage(mc,1)==Stage.IDLE&&elapsed>15){use(mc,8,1);phase=14;}
        else if(phase==14&&elapsed>20){check(count(mc,"crispy_rice")==1&&count(mc,"cantonese_sausage_claypot_rice")==1&&count(mc,"shrimp_congee")==3&&!(mc.screen instanceof AbstractContainerScreen),"actual manual results3/1/1, no GUI or duplicates");CantoneseDelight.LOGGER.info("GATE10 CLIENT SUCCESS platform={} worldInputs=true LIFO=true water=true pause=true congee=3 rice=1 crispy=1",platform);mc.stop();phase=15;}
    }catch(Throwable f){CantoneseDelight.LOGGER.error("GATE10 CLIENT FAILED platform="+platform,f);System.exit(1);}}
}
