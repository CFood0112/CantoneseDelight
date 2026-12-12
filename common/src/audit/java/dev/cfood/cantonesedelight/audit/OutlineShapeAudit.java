package dev.cfood.cantonesedelight.audit;

import dev.architectury.event.events.common.TickEvent;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.block.ManualOilPressBlock;
import dev.cfood.cantonesedelight.block.WokBlock;
import dev.cfood.cantonesedelight.block.ClayPotBlock;
import dev.cfood.cantonesedelight.block.SteamerBlock;
import net.minecraft.world.level.block.Blocks;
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
                if(block==ModBlocks.STEAMER.get() || block==ModBlocks.CLAY_POT.get()){
                    var height = block==ModBlocks.STEAMER.get()
                            ? (4+4*s.getValue(SteamerBlock.LAYERS))/16.0
                            : switch(s.getValue(ClayPotBlock.STAGE)){
                                case IDLE, CRISPY_RICE_READY -> 6/16.0;
                                case COOKING, PAUSED, READY -> 9/16.0;
                            };
                    var bounds = s.getShape(l,pos).bounds();
                    Gate1Audit.require(bounds.equals(s.getCollisionShape(l,pos).bounds())
                            && bounds.maxY==height && bounds.minY==0
                            && bounds.getXsize()==(block==ModBlocks.CLAY_POT.get()?1:.75)
                            && bounds.getZsize()==.75,"OUTLINE: matches kitchen model "+s);
                    var hit=s.getShape(l,pos).clip(new Vec3(pos.getX()+.5,pos.getY()+1.25,pos.getZ()+.5),Vec3.atBottomCenterOf(pos),pos);
                    Gate1Audit.require(hit!=null&&Math.abs(hit.getLocation().y-pos.getY()-height)<.00001,"top hit reaches model surface");
                }
                if(block==ModBlocks.HANGING_SAUSAGE.get())Gate1Audit.require(s.getCollisionShape(l,pos).isEmpty(),"OUTLINE: sausage stays non-colliding");
            }
        for(var state : ModBlocks.WOK.get().getStateDefinition().getPossibleStates()){
            var facing = state.getValue(dev.cfood.cantonesedelight.block.WokBlock.FACING);
            boolean eastWest = facing.getAxis() == net.minecraft.core.Direction.Axis.X;
            var expected = (eastWest ? Block.box(1,0,0,15,5,16) : Block.box(0,0,1,16,5,15)).bounds();
            Gate1Audit.require(state.getShape(l,pos).bounds().equals(expected)
                    && state.getCollisionShape(l,pos).bounds().equals(expected), "OUTLINE: wok rim and handles " + facing);
        }
        var wok = ModBlocks.WOK.get().defaultBlockState();
        var center = pos.offset(5,0,5);
        for(var facing : net.minecraft.core.Direction.Plane.HORIZONTAL){
            var left = center.relative(facing.getCounterClockWise());
            var right = center.relative(facing.getClockWise());
            var oriented = wok.setValue(WokBlock.FACING, facing);
            l.setBlockAndUpdate(left, Blocks.STONE.defaultBlockState());
            l.setBlockAndUpdate(center, WokBlock.withHandles(oriented,l,center));
            var entity = l.getBlockEntity(center);
            Gate1Audit.require(entity != null && l.getBlockState(center).getValue(WokBlock.LEFT_FOLDED)
                    && !l.getBlockState(center).getValue(WokBlock.RIGHT_FOLDED), "wok beside wall " + facing);
            l.setBlockAndUpdate(right, WokBlock.withHandles(oriented,l,right));
            Gate1Audit.require(l.getBlockState(center).getValue(WokBlock.RIGHT_FOLDED)
                    && l.getBlockState(right).getValue(WokBlock.LEFT_FOLDED), "adjacent wok handles " + facing);
            l.removeBlock(right,false);
            l.removeBlock(left,false);
            Gate1Audit.require(l.getBlockState(center)==oriented && l.getBlockEntity(center)==entity,
                    "handles reopen without replacing wok " + facing);
            l.removeBlock(center,false);
        }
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
