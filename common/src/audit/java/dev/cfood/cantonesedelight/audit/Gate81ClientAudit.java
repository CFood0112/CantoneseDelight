package dev.cfood.cantonesedelight.audit;

import com.google.gson.JsonParser;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.RoastingOvenScreen;
import dev.cfood.cantonesedelight.menu.RoastingOvenMenu;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;

/** Eight resources, unchanged oven GUI/output, then one real network eating action. */
public final class Gate81ClientAudit {
    static int phase,elapsed,total;static boolean arrowSeen;
    static void check(boolean ok,String m){if(!ok)throw new IllegalStateException("GATE81 CLIENT: "+m);}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate81-"+platform+"-"+label+".png",mc.getMainRenderTarget(),c->{});}
    public static void tick(Minecraft mc,String platform){try{
        elapsed++;if(++total>2400)throw new IllegalStateException("timeout phase="+phase);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            for(String id:Gate81Audit.WHOLE)for(String suffix:new String[]{"","_portion"}){var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("cantonesedelight:"+id+suffix)));var model=mc.getItemRenderer().getModel(stack,null,null,0);check(model!=mc.getModelManager().getMissingModel()&&!model.getParticleIcon().contents().name().getPath().equals("missingno"),"item model/icon "+id+suffix);check(stack.has(DataComponents.FOOD)==!suffix.isEmpty(),"client food component only on portion");}
            for(String lang:new String[]{"en_us","zh_cn","zh_hk"}){var r=mc.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/"+lang+".json")).orElseThrow();try(var reader=r.openAsReader()){var json=JsonParser.parseReader(reader).getAsJsonObject();for(String id:Gate81Audit.WHOLE){check(json.has("item.cantonesedelight."+id)&&json.has("item.cantonesedelight."+id+"_portion"),"eight names localized "+lang);}}}
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25595);ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 8.1",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.player!=null&&mc.level!=null&&mc.player.getY()>299&&elapsed>20){mc.player.getInventory().selected=1;mc.player.setYRot(180);mc.player.setXRot(25);mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(16.5,300.4,17),Direction.SOUTH,Gate81Audit.POS,false));phase=2;elapsed=0;
        }else if(phase==2&&mc.screen instanceof RoastingOvenScreen&&mc.player.containerMenu instanceof RoastingOvenMenu m){
            if(m.progressPixels(0)>0&&m.getSlot(0).hasItem())arrowSeen=true;
            if(m.getSlot(3).hasItem()){check(arrowSeen&&m.getSlot(3).getItem().is(ModItems.ROAST_GOOSE.get())&&!m.getSlot(3).getItem().has(DataComponents.FOOD),"unchanged GUI progresses and outputs whole non-food");mc.getToasts().clear();shot(mc,platform,"whole-output");mc.gameMode.handleInventoryMouseClick(m.containerId,3,0,ClickType.QUICK_MOVE,mc.player);phase=3;elapsed=0;}
        }else if(phase==3&&mc.player.containerMenu instanceof RoastingOvenMenu m&&elapsed>10&&m.getSlot(3).getItem().isEmpty()){
            mc.player.closeContainer();mc.player.getInventory().selected=0;mc.player.setXRot(-70);check(mc.player.getMainHandItem().is(ModItems.ROAST_GOOSE_PORTION.get()),"network food fixture ready");mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);mc.options.keyUse.setDown(true);phase=4;elapsed=0;
        }else if(phase==4){var n=BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("farmersdelight:nourishment")).orElseThrow();if(mc.player.hasEffect(n)){
            mc.options.keyUse.setDown(false);var a=mc.player.getEffect(n);var b=mc.player.getEffect(MobEffects.DAMAGE_RESISTANCE);check(a.getAmplifier()==0&&a.getDuration()>5900&&a.getDuration()<=6000&&b!=null&&b.getAmplifier()==0&&b.getDuration()>500&&b.getDuration()<=600,"actual held-use completed and both correct server effects synchronized");check(mc.player.getActiveEffects().size()==2&&!mc.player.getMainHandItem().is(ModItems.ROAST_GOOSE_PORTION.get()),"one portion consumed, exactly two effects");mc.setScreen(new InventoryScreen(mc.player));phase=5;elapsed=0;
        }}else if(phase==5&&elapsed>10){shot(mc,platform,"nourishment-resistance");CantoneseDelight.LOGGER.info("GATE81 CLIENT SUCCESS platform={} resources=8 languages=3 GUI=true wholeOutput=true actualEating=true nourishment=true",platform);mc.stop();phase=6;}
    }catch(Throwable f){CantoneseDelight.LOGGER.error("GATE81 CLIENT FAILED platform="+platform,f);System.exit(1);}}
}
