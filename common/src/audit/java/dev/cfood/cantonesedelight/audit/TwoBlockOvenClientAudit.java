package dev.cfood.cantonesedelight.audit;
import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
/** Bakes the real client resources on both loaders. No screenshots or UI automation. */
public final class TwoBlockOvenClientAudit {
    private static int ticks;
    private static void check(boolean ok,String message){Gate1Audit.require(ok,"TWO_BLOCK_OVEN CLIENT: "+message);}
    private static void model(Minecraft mc,BakedModel model,BlockState state,float maxY){
        check(model!=mc.getModelManager().getMissingModel(),"baked model exists");
        check(model.getParticleIcon().contents().name().toString().equals("minecraft:block/bricks"),"vanilla brick particles");
        int count=0;
        for(int i=-1;i<6;i++)for(var q:model.getQuads(state,i<0?null:Direction.values()[i],RandomSource.create(0))){
            count++;if(q.getSprite().contents().name().getPath().equals("missingno"))throw new IllegalStateException("missing quad texture");
            var v=q.getVertices();int stride=v.length/4;
            for(int k=0;k<4;k++){float y=Float.intBitsToFloat(v[k*stride+1]);if(y<-.0001f||y>maxY+.0001f)throw new IllegalStateException("model outside its vertical cell: "+y);}
        }
        check(count>0,"nonempty geometry within intended vertical bounds");
    }
    public static void tick(Minecraft mc,String platform){try{
        if(++ticks>2400)throw new IllegalStateException("client resource load timeout");
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
        var states=ModBlocks.ROASTING_OVEN.get().getStateDefinition().getPossibleStates();check(states.size()==16,"all 16 facing/half/lit states");
        for(var state:states)model(mc,mc.getBlockRenderer().getBlockModel(state),state,1);
        model(mc,mc.getItemRenderer().getModel(new ItemStack(ModBlocks.ROASTING_OVEN.get()),null,null,0),null,2);
        CantoneseDelight.LOGGER.info("TWO_BLOCK_OVEN CLIENT RESOURCES SUCCESS platform={} states=16 item=1",platform);mc.stop();
    }catch(Throwable e){CantoneseDelight.LOGGER.error("TWO_BLOCK_OVEN CLIENT FAILED platform="+platform,e);System.exit(1);}}
}
