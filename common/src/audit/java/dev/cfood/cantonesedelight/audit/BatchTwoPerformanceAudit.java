package dev.cfood.cantonesedelight.audit;
import dev.cfood.cantonesedelight.block.entity.*;
import dev.cfood.cantonesedelight.registry.*;
import dev.cfood.cantonesedelight.entity.GooseEntity;
import net.minecraft.core.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.item.*;
public final class BatchTwoPerformanceAudit {
    public static int clay,steam,sync;
    public static boolean measuring;
    private static void reset(){clay=steam=sync=0;}
    public static void run(MinecraftServer server) throws Exception {
        measuring=true;try{
        var l=server.overworld();var pos=Gate5Audit.POS;
        var pot=Gate10Audit.fresh(l,pos,true);
        BatchTwoPerformanceAudit.reset();Gate10Audit.ticks(pot,100);int clayCalls=BatchTwoPerformanceAudit.clay;
        var steamer=Gate9Audit.fresh(l,pos,3,true).getFirst();
        Gate9Audit.charge(steamer,7200);BatchTwoPerformanceAudit.reset();Gate9Audit.ticks(steamer,100);int steam=BatchTwoPerformanceAudit.steam;
        var press=Gate5Audit.fresh(l);Gate5Audit.fillPress(press,"soybean",4,1);
        BatchTwoPerformanceAudit.reset();press.tryStart(Gate2ContentAudit.actor(l));
        Gate5Audit.seedOutput(press,2,new ItemStack(ModItems.COOKING_OIL.get(),16));
        Gate5Audit.ticks(press,140);int updates=BatchTwoPerformanceAudit.sync;
        var goose=ModEntities.GOOSE.get().create(l);goose.setPos(48.5,300,48.5);
        for(int x=42;x<=54;x++)for(int z=42;z<=54;z++)l.setBlock(new BlockPos(x,300,z),Blocks.WATER.defaultBlockState(),2);
        var nav=Mob.class.getDeclaredField("navigation");nav.setAccessible(true);int[] paths={0};
        nav.set(goose,new AmphibiousPathNavigation(goose,l){
            @Override public Path createPath(BlockPos p,int reach){paths[0]++;super.createPath(p,reach);return null;}
        });
        var cls=Class.forName(GooseEntity.class.getName()+"$WaterAndShoreGoal");
        var init=cls.getDeclaredConstructor(GooseEntity.class);init.setAccessible(true);var goal=(Goal)init.newInstance(goose);
        goose.getRandom().setSeed(1234);int max=0;for(int i=0;i<1200;i++){int old=paths[0];goal.canUse();max=Math.max(max,paths[0]-old);}
        dev.cfood.cantonesedelight.CantoneseDelight.LOGGER.info("BATCH2 MEASURE clay={} steam={} sync={} pathTotal={} pathMax={}",clayCalls,steam,updates,paths[0],max);
        if(clayCalls!=0||steam!=0||updates>5||max>2||paths[0]==0)throw new AssertionError("batch 2 call budget");
        }finally{measuring=false;}
    }
}