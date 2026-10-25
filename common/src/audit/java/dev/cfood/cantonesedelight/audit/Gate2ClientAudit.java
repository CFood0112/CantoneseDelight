package dev.cfood.cantonesedelight.audit;

import dev.cfood.cantonesedelight.CantoneseDelight;
import dev.cfood.cantonesedelight.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class Gate2ClientAudit {
    public static void verify(Minecraft client, String platform) {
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
    }
}
