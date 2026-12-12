package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class OutlineShapeAudit {
    private static int edges(VoxelShape s){int[] n={0};s.forAllEdges((a,b,c,d,e,f)->n[0]++);return n[0];}
    private static void verify(MinecraftServer server){
        var l=server.overworld();var pos=Gate5Audit.POS;l.getChunk(pos);
        for(Block block:new Block[]{ModBlocks.WOK.get(),ModBlocks.CLAY_POT.get(),ModBlocks.CROCK.get(),ModBlocks.STEAMER.get(),ModBlocks.OIL_PRESS.get(),ModBlocks.GROCERY_SHELF.get(),ModBlocks.HANGING_SAUSAGE.get()})
            for(var s:block.getStateDefinition().getPossibleStates()){
                Gate1Audit.require(edges(s.getShape(l,pos))==12,"OUTLINE: single 12-edge outline "+s);
                if(block==ModBlocks.STEAMER.get()){
                    var height=(5.65+3.84*(s.getValue(dev.cfood.cantonesedelight.block.SteamerBlock.LAYERS)-1))/16;
                    var hit=s.getShape(l,pos).clip(new Vec3(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5),Vec3.atBottomCenterOf(pos),pos);
                    Gate1Audit.require(hit!=null&&Math.abs(hit.getLocation().y-pos.getY()-height)<.00001,"top hit reaches installed lid");
                }
                if(block==ModBlocks.HANGING_SAUSAGE.get())Gate1Audit.require(s.getCollisionShape(l,pos).isEmpty(),"OUTLINE: sausage stays non-colliding");
            }
        var wokNorth=ModBlocks.WOK.get().defaultBlockState().setValue(dev.cfood.cantonesedelight.block.WokBlock.FACING,net.minecraft.core.Direction.NORTH).getShape(l,pos).bounds();
        var wokEast=ModBlocks.WOK.get().defaultBlockState().setValue(dev.cfood.cantonesedelight.block.WokBlock.FACING,net.minecraft.core.Direction.EAST).getShape(l,pos).bounds();
        Gate1Audit.require(Math.abs(wokNorth.getXsize()-wokEast.getZsize())<.0001&&Math.abs(wokNorth.getZsize()-wokEast.getXsize())<.0001,"OUTLINE: wok shape rotates with facing");
        var press=Gate5Audit.fresh(l);var s=press.getBlockState();var outline=s.getShape(l,pos);var collision=s.getCollisionShape(l,pos);
        Gate1Audit.require(outline.bounds().equals(net.minecraft.world.phys.shapes.Shapes.block().bounds())&&collision.bounds().equals(net.minecraft.world.phys.shapes.Shapes.block().bounds()),"OUTLINE: press uses clean 1x1x1 cube outline and collision");
        var upperHit=outline.clip(new Vec3(pos.getX()+8/16.0,pos.getY()+14/16.0,pos.getZ()-1),new Vec3(pos.getX()+8/16.0,pos.getY()+14/16.0,pos.getZ()+1),pos);
        var lowerHit=outline.clip(new Vec3(pos.getX()+8/16.0,pos.getY()+5/16.0,pos.getZ()-1),new Vec3(pos.getX()+8/16.0,pos.getY()+5/16.0,pos.getZ()+1),pos);
        Gate1Audit.require(upperHit!=null&&ManualOilPressBlock.isHandle(l,pos,upperHit),"OUTLINE: upper band selects handle");
        Gate1Audit.require(lowerHit!=null&&!ManualOilPressBlock.isHandle(l,pos,lowerHit),"OUTLINE: lower band opens press menu");
    }
    public static void run(MinecraftServer server,String platform){Gate131Audit.pending=true;
        TickEvent.SERVER_POST.register(new TickEvent.Server(){int age;boolean done;public void tick(MinecraftServer s){if(s!=server||done||++age<10)return;done=true;
            try{verify(s);Gate1Audit.passed=true;CantoneseDelight.LOGGER.info("OUTLINE SUCCESS platform={}",platform);}catch(Throwable e){Gate1Audit.passed=false;CantoneseDelight.LOGGER.error("OUTLINE FAILED "+platform,e);}finally{Gate131Audit.pending=false;s.halt(false);}
        }});
    }
}
