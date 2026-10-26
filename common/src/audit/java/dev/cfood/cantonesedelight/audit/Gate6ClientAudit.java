package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.HangingCantoneseSausageBlock;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.*;
import java.util.HashSet;

/** Real local network placement, four baked visuals and mature collection; audit build only. */
public final class Gate6ClientAudit {
    private static int phase,elapsed,total;
    static void check(boolean ok,String message){if(!ok)throw new IllegalStateException("GATE6 CLIENT: "+message);}
    static int count(Minecraft mc,Item item){int n=0;for(int i=0;i<mc.player.getInventory().getContainerSize();i++){var s=mc.player.getInventory().getItem(i);if(s.is(item))n+=s.getCount();}return n;}
    public static void tick(Minecraft mc,String platform){try{total++;elapsed++;
        if(total>3600)throw new IllegalStateException("client timeout phase="+phase+" screen="+mc.screen);
        if(phase>=2&&phase<6&&mc.player==null)throw new IllegalStateException("disconnected during network phase="+phase+" screen="+mc.screen);
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(phase==0&&mc.screen instanceof TitleScreen&&mc.getOverlay()==null){
            var textures=new HashSet<String>();
            for(int age=0;age<4;age++)for(boolean water:new boolean[]{false,true}){
                var state=ModBlocks.HANGING_SAUSAGE.get().defaultBlockState().setValue(HangingCantoneseSausageBlock.AGE,age).setValue(HangingCantoneseSausageBlock.WATERLOGGED,water);
                var model=mc.getBlockRenderer().getBlockModel(state);check(model!=mc.getModelManager().getMissingModel(),"all AGE and waterlogged variants baked");
                check(state.getBlock().getCloneItemStack(null,net.minecraft.core.BlockPos.ZERO,state).is(age==3?ModItems.CANTONESE_SAUSAGE.get():ModItems.RAW_CANTONESE_SAUSAGE.get()),"pick-block returns raw before maturity and finished after maturity");
                var quads=model.getQuads(state,null,RandomSource.create(0));check(!quads.isEmpty(),"sausage model has visible faces");
                quads.forEach(q->{var name=q.getSprite().contents().name().toString();check(!name.contains("missingno"),"no missing sausage texture");if(!name.contains("brown_wool"))textures.add(name);});
            }
            check(textures.size()==4,"four distinct development-stage textures");
            check(new net.minecraft.world.item.ItemStack(ModItems.RAW_CANTONESE_SAUSAGE.get()).getDescriptionId().equals("item.cantonesedelight.raw_cantonese_sausage"),"existing raw item translation retained");
            String address="127.0.0.1:"+Integer.getInteger("cantonesedelight.auditServerPort",25587);
            ConnectScreen.startConnecting(mc.screen,mc,ServerAddress.parseString(address),new ServerData("Gate 6",address,ServerData.Type.OTHER),false,null);phase=1;elapsed=0;
        }else if(phase==1&&mc.screen==null&&mc.getOverlay()==null&&mc.level!=null&&mc.player!=null&&mc.gameMode!=null&&mc.player.blockPosition().closerThan(Gate6Audit.POS,9)&&count(mc,ModItems.RAW_CANTONESE_SAUSAGE.get())==2&&elapsed>30){
            for(int age=0;age<4;age++)check(mc.level.getBlockState(Gate6Audit.POS.offset(age*2,0,0)).getValue(HangingCantoneseSausageBlock.AGE)==age,"four world stages synchronized");
            mc.getToasts().clear();mc.player.setYRot(-150);mc.player.setXRot(14);phase=2;elapsed=0;
        }else if(phase==2&&elapsed>=20){
            Screenshot.grab(mc.gameDirectory,"gate6-"+platform+"-four-stages.png",mc.getMainRenderTarget(),x->{});
            var pos=Gate6Audit.POS.offset(0,0,3);mc.player.getInventory().selected=0;
            mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(16.5,301,19.5),Direction.DOWN,pos.above(),false));
            mc.player.setYRot(180);mc.player.setXRot(24);phase=3;elapsed=0;
        }else if(phase==3&&elapsed>8&&mc.level.getBlockState(Gate6Audit.POS.offset(0,0,3)).is(ModBlocks.HANGING_SAUSAGE.get())&&mc.level.getBlockState(Gate6Audit.POS.offset(0,0,3)).getValue(HangingCantoneseSausageBlock.AGE)==3){
            check(count(mc,ModItems.RAW_CANTONESE_SAUSAGE.get())==1,"actual item placement consumes one");
            Screenshot.grab(mc.gameDirectory,"gate6-"+platform+"-mature.png",mc.getMainRenderTarget(),x->{});
            mc.player.getInventory().selected=1;var pos=Gate6Audit.POS.offset(0,0,3);
            mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false));phase=4;elapsed=0;
        }else if(phase==4&&elapsed>8&&mc.level.getBlockState(Gate6Audit.POS.offset(0,0,3)).isAir()){
            phase=5;elapsed=0;
        }else if(phase==5&&elapsed>30&&count(mc,ModItems.CANTONESE_SAUSAGE.get())==1){
            check(count(mc,ModItems.RAW_CANTONESE_SAUSAGE.get())==1,"mature harvest adds no raw or duplicate");
            CantoneseDelight.LOGGER.info("GATE6 CLIENT NETWORK SUCCESS platform={} bakedVariants=8 stageTextures=4 rawRemaining=1 cooked=1",platform);mc.stop();phase=6;
        }
    }catch(Throwable failure){CantoneseDelight.LOGGER.error("GATE6 CLIENT FAILED platform="+platform,failure);System.exit(1);}}
}
