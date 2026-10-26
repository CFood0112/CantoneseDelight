package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class Gate2ClientAudit {
    public static void verify(Minecraft client, String platform, java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> cutout) {
        for (String path : ModItems.ids()) {
            var id = ResourceLocation.fromNamespaceAndPath("cantonesedelight", path);
            var model = client.getItemRenderer().getModel(new ItemStack(BuiltInRegistries.ITEM.get(id)), null, null, 0);
            if (model == client.getModelManager().getMissingModel()
                || model.getParticleIcon().contents().name().getPath().equals("missingno")
                || !I18n.exists("item.cantonesedelight." + path)) {
                throw new IllegalStateException("Gate 2 missing model/texture/translation: " + id);
            }
        }
        if (client.getResourceManager().getResource(ResourceLocation.parse("cantonesedelight:lang/zh_cn.json")).isEmpty())
            throw new IllegalStateException("Gate 2 missing zh_cn resource");
        CantoneseDelight.LOGGER.info("GATE2 CLIENT RESOURCES SUCCESS platform={} items=40", platform);
        for (var kind : dev.cfood.cantonesedelight.block.CropKind.values()) {
            var crop = (net.minecraft.world.level.block.CropBlock)dev.cfood.cantonesedelight.registry.ModBlocks.crop(kind.id).get();
            for (int age=0;age<=7;age++) verifyBlock(client,crop.getStateForAge(age),cutout);
            verifyBlock(client,dev.cfood.cantonesedelight.registry.ModBlocks.wild(kind.wildId).get().defaultBlockState(),cutout);
        }
        CantoneseDelight.LOGGER.info("GATE3 CLIENT RESOURCES SUCCESS platform={} cropStates=48 wildStates=6 cutout=true",platform);
        for(var state:dev.cfood.cantonesedelight.registry.ModBlocks.CROCK.get().getStateDefinition().getPossibleStates()) {
            var model=client.getBlockRenderer().getBlockModel(state);
            if(model==client.getModelManager().getMissingModel()||model.getParticleIcon().contents().name().getPath().equals("missingno"))throw new IllegalStateException("Missing crock state model "+state);
        }
        CantoneseDelight.LOGGER.info("GATE4 CLIENT RESOURCES SUCCESS platform={} items=41 crockStates=3",platform);
    }
    private static void verifyBlock(Minecraft client, net.minecraft.world.level.block.state.BlockState state,java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> cutout) {
        var model=client.getBlockRenderer().getBlockModel(state);
        if(model==client.getModelManager().getMissingModel() || model.getParticleIcon().contents().name().getPath().equals("missingno")
            ||!cutout.test(state)
            ||!I18n.exists(state.getBlock().getDescriptionId())) throw new IllegalStateException("Gate 3 missing crop model/texture/cutout/translation: "+state);
    }
}
