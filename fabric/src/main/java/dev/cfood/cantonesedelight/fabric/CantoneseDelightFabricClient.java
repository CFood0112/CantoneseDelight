package dev.cfood.cantonesedelight.fabric;

import net.fabricmc.api.ClientModInitializer;
import dev.cfood.cantonesedelight.client.ClientSetup;

public final class CantoneseDelightFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient(){net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(ctx -> ctx.addModels(dev.cfood.cantonesedelight.client.ManualOilPressRenderer.HANDLE,dev.cfood.cantonesedelight.client.ManualOilPressRenderer.SHAFT));dev.cfood.cantonesedelight.client.ManualOilPressRenderer.models=id -> ((net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager)net.minecraft.client.Minecraft.getInstance().getModelManager()).getModel(id);ClientSetup.init();ClientSetup.registerScreens();
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(dev.cfood.cantonesedelight.registry.ModBlockEntities.OIL_PRESS.get(),dev.cfood.cantonesedelight.client.ManualOilPressRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(dev.cfood.cantonesedelight.registry.ModBlockEntities.ROASTING_OVEN.get(),dev.cfood.cantonesedelight.client.RoastingOvenRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(dev.cfood.cantonesedelight.registry.ModBlockEntities.WOK.get(),dev.cfood.cantonesedelight.client.WokRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(dev.cfood.cantonesedelight.registry.ModEntities.GOOSE.get(),dev.cfood.cantonesedelight.client.GooseRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(dev.cfood.cantonesedelight.registry.ModEntities.THROWN_GOOSE_EGG.get(),net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
    }
}
