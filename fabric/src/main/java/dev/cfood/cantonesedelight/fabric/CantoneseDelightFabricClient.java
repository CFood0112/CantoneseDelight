package dev.cfood.cantonesedelight.fabric;

import net.fabricmc.api.ClientModInitializer;
import dev.cfood.cantonesedelight.client.ClientSetup;

public final class CantoneseDelightFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient(){ClientSetup.init();ClientSetup.registerScreens();
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(dev.cfood.cantonesedelight.registry.ModBlockEntities.OIL_PRESS.get(),dev.cfood.cantonesedelight.client.ManualOilPressRenderer::new);
    }
}
