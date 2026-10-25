package dev.cfood.cantonesedelight.client;

import dev.cfood.cantonesedelight.registry.ModBlocks;
import net.minecraft.client.renderer.RenderType;

public final class ClientSetup {
    public static void init(){dev.architectury.registry.client.rendering.RenderTypeRegistry.register(RenderType.cutout(),ModBlocks.all().toArray(net.minecraft.world.level.block.Block[]::new));}
}
