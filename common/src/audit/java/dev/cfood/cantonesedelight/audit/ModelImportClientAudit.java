package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Production model/texture baking, without a world, screenshots or UI automation. */
public final class ModelImportClientAudit {
    private static int ticks;
    private static int quads;
    private static void verify(Minecraft mc,BakedModel model,BlockState state,String name){
        if(model==mc.getModelManager().getMissingModel()||model.getParticleIcon().contents().name().getPath().equals("missingno"))
            throw new IllegalStateException("Missing model/particle: "+name);
        int count=0;
        for(int side=-1;side<6;side++)for(var quad:model.getQuads(state,side<0?null:Direction.values()[side],RandomSource.create(0))){
            if(quad.getSprite().contents().name().getPath().equals("missingno"))throw new IllegalStateException("Missing face texture: "+name);
            var data=quad.getVertices();int stride=data.length/4;
            for(int vertex=0;vertex<4;vertex++)for(int axis=0;axis<3;axis++){
                float value=Float.intBitsToFloat(data[vertex*stride+axis]);
                if(!Float.isFinite(value))throw new IllegalStateException("Nonfinite vertex: "+name);
                if(axis==1&&state!=null&&state.is(dev.cfood.cantonesedelight.registry.ModBlocks.ROASTING_OVEN.get())&&(value<-.0001f||value>1.0001f))
                    throw new IllegalStateException("Oven half draws outside its cell: "+name+" y="+value);
            }
            count++;
        }
        if(state!=null&&(state.getBlock() instanceof dev.cfood.cantonesedelight.block.DelightCropBlock||state.getBlock() instanceof dev.cfood.cantonesedelight.block.WildCropBlock)&&dev.cfood.cantonesedelight.block.PlantHalves.upper(state)){
            if(count!=0)throw new IllegalStateException("Upper proxy must not duplicate geometry: "+name);
            return;
        }
        if(count==0)throw new IllegalStateException("Empty baked geometry: "+name);
        quads+=count;
    }
    public static void tick(Minecraft mc,String platform,java.util.function.Predicate<BlockState> solidLayer){try{
        if(++ticks>2400)throw new IllegalStateException("Model import client timeout");
        if(mc.screen instanceof AccessibilityOnboardingScreen&&mc.getOverlay()==null){mc.options.onboardAccessibility=false;mc.setScreen(new TitleScreen());}
        if(!(mc.screen instanceof TitleScreen)||mc.getOverlay()!=null)return;
        int blocks=0,states=0,items=0;
        for(var block:BuiltInRegistries.BLOCK){
            if(!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("cantonesedelight"))continue;
            blocks++;
            for(var state:block.getStateDefinition().getPossibleStates()){
                if(state.is(dev.cfood.cantonesedelight.registry.ModBlocks.ROASTING_OVEN.get())&&!solidLayer.test(state))
                    throw new IllegalStateException("Oven is not on the opaque solid layer: "+state);
                verify(mc,mc.getBlockRenderer().getBlockModel(state),state,state.toString());states++;
            }
        }
        for(String path:ModItems.ids()){
            var item=BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cantonesedelight",path));
            verify(mc,mc.getItemRenderer().getModel(new ItemStack(item),null,null,0),null,path);items++;
        }
        for(var id:java.util.List.of(dev.cfood.cantonesedelight.client.ManualOilPressRenderer.HANDLE,dev.cfood.cantonesedelight.client.ManualOilPressRenderer.SHAFT)){
            var moving=dev.cfood.cantonesedelight.client.ManualOilPressRenderer.models.apply(id);
            verify(mc,moving,null,id.toString());
        }
        var tab=dev.cfood.cantonesedelight.registry.ModCreativeTabs.MAIN.get();
        tab.buildContents(new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS,false,net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)));
        if(!tab.shouldDisplay()||tab.getDisplayItems().size()!=75)throw new IllegalStateException("Creative tab missing entries: "+tab.getDisplayItems().size());
        for(String id:ModItems.ids())if(!tab.contains(new ItemStack(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cantonesedelight",id)))))throw new IllegalStateException("Missing creative entry: "+id);
        CantoneseDelight.LOGGER.info("CREATIVE TAB SUCCESS platform={} count=75",platform);
        if(blocks!=20||items!=75)throw new IllegalStateException("Unexpected registry baseline "+blocks+"/"+items);
        CantoneseDelight.LOGGER.info("MODEL IMPORT CLIENT SUCCESS platform={} blocks={} states={} items={} quads={}",platform,blocks,states,items,quads);
        mc.stop();
    }catch(Throwable e){CantoneseDelight.LOGGER.error("MODEL IMPORT CLIENT FAILED platform="+platform,e);System.exit(1);}}
}
