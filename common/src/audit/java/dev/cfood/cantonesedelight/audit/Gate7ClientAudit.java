package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.client.GooseRenderer;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import dev.cfood.cantonesedelight.entity.GooseEntity.Behavior;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.*;

/** Actual server-tracked Goose rendering and player approach/escape; no client gameplay settlement. */
public final class Gate7ClientAudit {
    private static int phase,elapsed,total,adultId,babyId;
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException("GATE7 CLIENT: "+message);}
    static GooseEntity adult(Minecraft mc){return (GooseEntity)mc.level.getEntity(adultId);}
    static void look(Minecraft mc,GooseEntity goose){mc.player.lookAt(Anchor.EYES,goose.position().add(0,goose.getBbHeight()*.65,0));}
    static void shot(Minecraft mc,String platform,String label){Screenshot.grab(mc.gameDirectory,"gate7-"+platform+"-"+label+".png",mc.getMainRenderTarget(),x->{});}
    public static void tick(Minecraft mc,String platform){try{elapsed++;total++;
        if(total>3600)throw new IllegalStateException("Goose client timeout phase="+phase+" screen="+mc.screen);
        if(phase>1&&phase<8&&(mc.level==null||mc.player==null))throw new IllegalStateException("disconnected phase="+phase+" screen="+mc.screen);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            check(mc.getResourceManager().getResource(ResourceLocation.withDefaultNamespace("textures/block/white_wool.png")).isPresent(),"development Goose texture exists");
            check(net.minecraft.client.resources.language.I18n.exists("entity.cantonesedelight.goose"),"entity name translated");
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25589);
            ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 7",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.screen==null&&mc.getOverlay()==null&&mc.player!=null&&mc.level!=null&&elapsed>20){
            var geese=mc.level.getEntitiesOfClass(GooseEntity.class,new AABB(Gate7Audit.POS).inflate(40));
            var adult=geese.stream().filter(g->g.getName().getString().equals("Gate7RenderAdult")).findFirst().orElse(null);
            var baby=geese.stream().filter(g->g.getName().getString().equals("Gate7RenderBaby")).findFirst().orElse(null);
            var domestic=geese.stream().filter(g->g.getName().getString().equals("Gate7RenderDomestic")).findFirst().orElse(null);
            if(adult!=null&&baby!=null&&domestic!=null){
                check(mc.getEntityRenderDispatcher().getRenderer(adult) instanceof GooseRenderer&&mc.getEntityRenderDispatcher().getRenderer(baby) instanceof GooseRenderer,"native entity renderer registered for adult and baby");
                check(!adult.isBaby()&&baby.isBaby()&&domestic.isDomestic()&&!adult.isDomestic()&&baby.getBbHeight()<adult.getBbHeight(),"age, size and domestic flags synchronized");
                adultId=adult.getId();babyId=baby.getId();mc.getToasts().clear();look(mc,adult);phase=2;elapsed=0;
            }
        }else if(phase==2&&elapsed>10){
            var g=adult(mc);check(g.behavior()==Behavior.CALM,"initial state calm");shot(mc,platform,"calm");
            mc.player.setPos(g.getX(),300,g.getZ()+2.8);look(mc,g);phase=3;elapsed=0;
        }else if(phase==3&&adult(mc).behavior()==Behavior.WARNING&&elapsed>5){
            var g=adult(mc);look(mc,g);shot(mc,platform,"warning");mc.player.setPos(g.getX(),300,g.getZ()+1.2);phase=4;elapsed=0;
        }else if(phase==4&&adult(mc).behavior()==Behavior.ATTACK&&elapsed>5){look(mc,adult(mc));shot(mc,platform,"attack");phase=5;elapsed=0;
        }else if(phase==5){
            if(elapsed<=18)mc.player.setPos(mc.player.getX()+1,mc.player.getY(),mc.player.getZ());
            if(elapsed>20&&adult(mc).behavior()==Behavior.CALM){
                check(mc.player.isAlive(),"low-damage chase does not kill escaping player");shot(mc,platform,"escaped");
                var baby=(GooseEntity)mc.level.getEntity(babyId);mc.player.setPos(baby.getX(),300,baby.getZ()+3);look(mc,baby);phase=6;elapsed=0;
            }
        }else if(phase==6&&elapsed>10){
            var baby=(GooseEntity)mc.level.getEntity(babyId);check(baby.behavior()==Behavior.CALM&&baby.isBaby(),"baby stays calm while player approaches");shot(mc,platform,"baby");
            CantoneseDelight.LOGGER.info("GATE7 CLIENT NETWORK SUCCESS platform={} renderer=true adultBaby=true domesticSync=true CALM_WARNING_ATTACK_CALM=true",platform);mc.stop();phase=8;
        }
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE7 CLIENT FAILED platform="+platform,failure);System.exit(1);}}
}
