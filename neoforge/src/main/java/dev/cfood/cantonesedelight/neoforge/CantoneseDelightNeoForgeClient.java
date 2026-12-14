package dev.cfood.cantonesedelight.neoforge;

import dev.cfood.cantonesedelight.client.ClientSetup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid="cantonesedelight",value=Dist.CLIENT)
public final class CantoneseDelightNeoForgeClient {
    @SubscribeEvent public static void models(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event){
        event.register(net.minecraft.client.resources.model.ModelResourceLocation.standalone(dev.cfood.cantonesedelight.client.ManualOilPressRenderer.HANDLE));
        event.register(net.minecraft.client.resources.model.ModelResourceLocation.standalone(dev.cfood.cantonesedelight.client.ManualOilPressRenderer.SHAFT));
    }
    @SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(dev.cfood.cantonesedelight.registry.ModBlockEntities.OIL_PRESS.get(),dev.cfood.cantonesedelight.client.ManualOilPressRenderer::new);
        event.registerBlockEntityRenderer(dev.cfood.cantonesedelight.registry.ModBlockEntities.ROASTING_OVEN.get(),dev.cfood.cantonesedelight.client.RoastingOvenRenderer::new);
        event.registerBlockEntityRenderer(dev.cfood.cantonesedelight.registry.ModBlockEntities.WOK.get(),dev.cfood.cantonesedelight.client.WokRenderer::new);
        event.registerEntityRenderer(dev.cfood.cantonesedelight.registry.ModEntities.GOOSE.get(),dev.cfood.cantonesedelight.client.GooseRenderer::new);
        event.registerEntityRenderer(dev.cfood.cantonesedelight.registry.ModEntities.THROWN_GOOSE_EGG.get(),net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
    }
    @SubscribeEvent public static void setup(FMLClientSetupEvent event){event.enqueueWork(()->{ClientSetup.init();dev.cfood.cantonesedelight.client.ManualOilPressRenderer.models=id -> net.minecraft.client.Minecraft.getInstance().getModelManager().getModel(net.minecraft.client.resources.model.ModelResourceLocation.standalone(id));});}
    @SubscribeEvent public static void screens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){
        event.register(dev.cfood.cantonesedelight.registry.ModMenus.STEAMER.get(),dev.cfood.cantonesedelight.client.SteamerScreen::new);
        event.register(dev.cfood.cantonesedelight.registry.ModMenus.ROASTING_OVEN.get(),dev.cfood.cantonesedelight.client.RoastingOvenScreen::new);
        event.register(dev.cfood.cantonesedelight.registry.ModMenus.OIL_PRESS.get(),dev.cfood.cantonesedelight.client.ManualOilPressScreen::new);
    }
}
