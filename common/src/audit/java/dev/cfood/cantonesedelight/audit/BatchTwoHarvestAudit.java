package dev.cfood.cantonesedelight.audit;
import dev.cfood.cantonesedelight.block.PlantHalves;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
public final class BatchTwoHarvestAudit {
    private static Block target;
    private static BlockPos root;
    private static ServerPlayer actor;
    private static int rolls;
    public static void record(BlockState state,LootParams.Builder params){
        if(target==null||!state.is(target))return;
        rolls++;
        Gate1Audit.require(!PlantHalves.upper(state)&&Vec3.atCenterOf(root).equals(params.getParameter(LootContextParams.ORIGIN)),"owner loot position/state");
        if(actor!=null)Gate1Audit.require(params.getOptionalParameter(LootContextParams.THIS_ENTITY)==actor&&params.getParameter(LootContextParams.TOOL).is(Items.DIAMOND_PICKAXE),"original player and harvest tool");
        else Gate1Audit.require(Float.valueOf(4).equals(params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS)),"original explosion decay radius");
    }
    public static void upper(ServerLevel level,BlockPos pos,ServerPlayer player,boolean explosion){
        root=pos;target=level.getBlockState(pos).getBlock();actor=explosion?null:player;rolls=0;
        try{
            if(explosion){
                var hit=new Explosion(level,null,pos.getX(),pos.getY()+1,pos.getZ(),4,false,Explosion.BlockInteraction.DESTROY_WITH_DECAY);
                for(var cell:new BlockPos[]{pos.above(),pos})level.getBlockState(cell).onExplosionHit(level,cell,hit,(stack,at)->{});
            }else{
                actor.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND_PICKAXE));actor.gameMode.destroyBlock(pos.above());
            }
            Gate1Audit.require(rolls==1&&level.isEmptyBlock(pos)&&level.isEmptyBlock(pos.above()),"upper hit settled once and cleared both cells");
        }finally{target=null;actor=null;root=null;}
    }
}
